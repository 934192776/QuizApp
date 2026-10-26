package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PlayerDashboardActivity extends AppCompatActivity {

    private RecyclerView rvTournaments;
    private PlayerTournamentAdapter adapter;
    private List<Tournament> allTournaments = new ArrayList<>();
    private List<String> allStatuses = new ArrayList<>();
    private List<Tournament> displayTournaments = new ArrayList<>();
    private List<String> displayStatuses = new ArrayList<>();

    private DatabaseReference tournamentRef;
    private DatabaseReference participationRef;
    private String currentUserId;
    private String currentFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player_dashboard);

        rvTournaments = findViewById(R.id.rvTournaments);
        Button btnLogout = findViewById(R.id.btnLogout);

        adapter = new PlayerTournamentAdapter(displayTournaments, displayStatuses,
                (tournament, status) -> onTournamentClicked(tournament, status));
        rvTournaments.setLayoutManager(new LinearLayoutManager(this));
        rvTournaments.setAdapter(adapter);

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        tournamentRef = FirebaseDatabase.getInstance().getReference("tournaments");
        participationRef = FirebaseDatabase.getInstance().getReference("participations");

        // 筛选按钮
        findViewById(R.id.btnAll).setOnClickListener(v -> setFilter("All"));
        findViewById(R.id.btnOngoing).setOnClickListener(v -> setFilter("ONGOING"));
        findViewById(R.id.btnUpcoming).setOnClickListener(v -> setFilter("UPCOMING"));
        findViewById(R.id.btnPast).setOnClickListener(v -> setFilter("PAST"));
        findViewById(R.id.btnParticipated).setOnClickListener(v -> setFilter("PARTICIPATED"));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        loadTournaments();
    }

    private void setFilter(String filter) {
        currentFilter = filter;
        applyFilter();
    }

    private void loadTournaments() {
        tournamentRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allTournaments.clear();
                allStatuses.clear();

                // 加载当前用户的参与记录
                participationRef.child(currentUserId)
                        .addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot partSnapshot) {
                                for (DataSnapshot child : snapshot.getChildren()) {
                                    Tournament t = child.getValue(Tournament.class);
                                    if (t == null) continue;
                                    if (t.getId() == null || t.getId().isEmpty()) {
                                        t.setId(child.getKey());
                                    }
                                    String status = computeStatus(t, partSnapshot);
                                    allTournaments.add(t);
                                    allStatuses.add(status);
                                }
                                applyFilter();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Toast.makeText(PlayerDashboardActivity.this,
                                        "Failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PlayerDashboardActivity.this,
                        "Failed: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // 计算每个锦标赛的状态
    private String computeStatus(Tournament t, DataSnapshot participationSnapshot) {
        // 先检查是否已参加
        if (participationSnapshot.hasChild(t.getId())) {
            return "PARTICIPATED";
        }

        // 根据日期判断
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String start = t.getStartDate();
        String end = t.getEndDate();

        if (start == null || end == null) return "UPCOMING";

        if (today.compareTo(start) < 0) {
            return "UPCOMING";  // 还没开始
        } else if (today.compareTo(end) > 0) {
            return "PAST";      // 已结束
        } else {
            return "ONGOING";   // 进行中
        }
    }

    private void applyFilter() {
        // 用临时列表，避免和 adapter 内部的 List 冲突
        List<Tournament> filteredTournaments = new ArrayList<>();
        List<String> filteredStatuses = new ArrayList<>();

        for (int i = 0; i < allTournaments.size(); i++) {
            String status = allStatuses.get(i);
            if (currentFilter.equals("All") || status.equals(currentFilter)) {
                filteredTournaments.add(allTournaments.get(i));
                filteredStatuses.add(status);
            }
        }

        // 同步更新 displayTournaments（保持和 adapter 引用一致）
        displayTournaments.clear();
        displayTournaments.addAll(filteredTournaments);
        displayStatuses.clear();
        displayStatuses.addAll(filteredStatuses);

        adapter.notifyDataSetChanged();

        if (filteredTournaments.isEmpty()) {
            Toast.makeText(this, "No tournaments in this category", Toast.LENGTH_SHORT).show();
        }
    }




    private void onTournamentClicked(Tournament tournament, String status) {
        if (!"ONGOING".equals(status)) {
            Toast.makeText(this,
                    "You can only participate in ONGOING tournaments",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        // 跳转到答题页面，用 Gson 把对象转成 String 传过去
        Intent intent = new Intent(PlayerDashboardActivity.this, QuizActivity.class);
        com.google.gson.Gson gson = new com.google.gson.Gson();
        intent.putExtra("tournament", gson.toJson(tournament));
        startActivity(intent);
    }
}