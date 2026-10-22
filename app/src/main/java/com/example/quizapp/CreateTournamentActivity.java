package com.example.quizapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateTournamentActivity extends AppCompatActivity {

    private EditText etName, etCategory, etDifficulty, etStartDate, etEndDate, etRating;
    private Button btnFetchQuestions, btnSave;
    private TextView tvStatus;

    private List<Question> fetchedQuestions;
    private DatabaseReference tournamentRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_tournament);

        etName = findViewById(R.id.etName);
        etCategory = findViewById(R.id.etCategory);
        etDifficulty = findViewById(R.id.etDifficulty);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etRating = findViewById(R.id.etRating);
        btnFetchQuestions = findViewById(R.id.btnFetchQuestions);
        btnSave = findViewById(R.id.btnSave);
        tvStatus = findViewById(R.id.tvStatus);

        mAuth = FirebaseAuth.getInstance();
        tournamentRef = FirebaseDatabase.getInstance().getReference("tournaments");

        btnFetchQuestions.setOnClickListener(v -> fetchQuestionsFromOpenTDB());
        btnSave.setOnClickListener(v -> saveTournament());
    }

    private void fetchQuestionsFromOpenTDB() {
        String categoryStr = etCategory.getText().toString().trim();
        String difficulty = etDifficulty.getText().toString().trim();

        if (categoryStr.isEmpty() || difficulty.isEmpty()) {
            Toast.makeText(this, "Enter category and difficulty first", Toast.LENGTH_SHORT).show();
            return;
        }

        int category = Integer.parseInt(categoryStr);

        OpenTdbService service = RetrofitClient.getClient().create(OpenTdbService.class);
        Call<OpenTdbResponse> call = service.getQuestions(10, category, difficulty, "multiple");

        tvStatus.setText("Fetching questions...");

        call.enqueue(new Callback<OpenTdbResponse>() {
            @Override
            public void onResponse(@NonNull Call<OpenTdbResponse> call, @NonNull Response<OpenTdbResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getResponse_code() == 0) {
                    fetchedQuestions = response.body().getResults();
                    tvStatus.setText("✅ Loaded " + fetchedQuestions.size() + " questions");
                    Toast.makeText(CreateTournamentActivity.this,
                            "Questions loaded", Toast.LENGTH_SHORT).show();
                } else {
                    tvStatus.setText("❌ Failed to load questions");
                    Toast.makeText(CreateTournamentActivity.this,
                            "Failed to load questions", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<OpenTdbResponse> call, @NonNull Throwable t) {
                tvStatus.setText("❌ Network error: " + t.getMessage());
                Toast.makeText(CreateTournamentActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveTournament() {
        String name = etName.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String difficulty = etDifficulty.getText().toString().trim();
        String startDate = etStartDate.getText().toString().trim();
        String endDate = etEndDate.getText().toString().trim();
        String ratingStr = etRating.getText().toString().trim();

        if (name.isEmpty() || category.isEmpty() || difficulty.isEmpty()
                || startDate.isEmpty() || endDate.isEmpty() || ratingStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fetchedQuestions == null || fetchedQuestions.isEmpty()) {
            Toast.makeText(this, "Please fetch questions first", Toast.LENGTH_SHORT).show();
            return;
        }

        int rating = Integer.parseInt(ratingStr);
        if (rating < 1 || rating > 5) {
            Toast.makeText(this, "Rating must be 1-5", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = tournamentRef.push().getKey();
        String createdBy = mAuth.getCurrentUser().getUid();

        Tournament tournament = new Tournament(id, name, category, difficulty,
                startDate, endDate, rating, createdBy, fetchedQuestions);

        tournamentRef.child(id).setValue(tournament)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Tournament saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}