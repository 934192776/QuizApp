package com.example.quizapp;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TournamentListActivity extends AppCompatActivity {

    private RecyclerView rvTournaments;
    private TournamentAdapter adapter;
    private List<Tournament> tournamentList = new ArrayList<>();
    private DatabaseReference tournamentRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tournament_list);

        rvTournaments = findViewById(R.id.rvTournaments);
        adapter = new TournamentAdapter(tournamentList, this::showOptionsDialog);
        rvTournaments.setLayoutManager(new LinearLayoutManager(this));
        rvTournaments.setAdapter(adapter);

        tournamentRef = FirebaseDatabase.getInstance().getReference("tournaments");
        loadTournaments();
    }

    private void loadTournaments() {
        tournamentRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Tournament> temp = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Tournament t = child.getValue(Tournament.class);
                    if (t != null) {
                        if (t.getId() == null || t.getId().isEmpty()) {
                            t.setId(child.getKey());
                        }
                        temp.add(t);
                    }
                }
                adapter.updateList(temp);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(TournamentListActivity.this,
                        "Failed to load: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // 点击列表项后弹出选择：Update / Delete / Cancel
    private void showOptionsDialog(Tournament tournament) {
        String[] options = {"Update", "Delete", "Cancel"};
        new AlertDialog.Builder(this)
                .setTitle(tournament.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showUpdateDialog(tournament);
                    } else if (which == 1) {
                        showDeleteConfirmDialog(tournament);
                    }
                    // which == 2 是 Cancel，什么都不做
                })
                .show();
    }

    // 更新对话框
    private void showUpdateDialog(Tournament tournament) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 0);

        final EditText etName = new EditText(this);
        etName.setHint("Tournament Name");
        etName.setText(tournament.getName());
        layout.addView(etName);

        final EditText etStart = new EditText(this);
        etStart.setHint("Start Date (yyyy-MM-dd)");
        etStart.setText(tournament.getStartDate());
        layout.addView(etStart);

        final EditText etEnd = new EditText(this);
        etEnd.setHint("End Date (yyyy-MM-dd)");
        etEnd.setText(tournament.getEndDate());
        layout.addView(etEnd);

        new AlertDialog.Builder(this)
                .setTitle("Update Tournament")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newStart = etStart.getText().toString().trim();
                    String newEnd = etEnd.getText().toString().trim();

                    if (newName.isEmpty() || newStart.isEmpty() || newEnd.isEmpty()) {
                        Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 只更新 name、startDate、endDate
                    tournamentRef.child(tournament.getId()).child("name").setValue(newName);
                    tournamentRef.child(tournament.getId()).child("startDate").setValue(newStart);
                    tournamentRef.child(tournament.getId()).child("endDate").setValue(newEnd)
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this, "Tournament updated", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Update failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // 删除确认对话框
    private void showDeleteConfirmDialog(Tournament tournament) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Tournament")
                .setMessage("Are you sure you want to delete \"" + tournament.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    tournamentRef.child(tournament.getId()).removeValue()
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this, "Tournament deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Delete failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}