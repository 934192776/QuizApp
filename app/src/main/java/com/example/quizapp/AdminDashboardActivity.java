package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Button btnCreate = findViewById(R.id.btnCreateTournament);
        Button btnView = findViewById(R.id.btnViewTournaments);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnCreate.setOnClickListener(v ->
                startActivity(new Intent(this, CreateTournamentActivity.class)));

        btnView.setOnClickListener(v ->
                startActivity(new Intent(this, TournamentListActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}