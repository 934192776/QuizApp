package com.example.quizapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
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
        adapter = new TournamentAdapter(tournamentList, tournament -> {
            // 点击列表项，暂时只弹提示（下一步再实现更新/删除）
            Toast.makeText(this, "Clicked: " + tournament.getName(), Toast.LENGTH_SHORT).show();
        });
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
                        // Firebase 的 key 就是 id，确保 id 不为空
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
}