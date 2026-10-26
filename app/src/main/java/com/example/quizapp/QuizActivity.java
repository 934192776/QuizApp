package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView tvProgress, tvQuestion, tvFeedback;
    private Button btnOption1, btnOption2, btnOption3, btnOption4, btnNext;

    private Tournament tournament;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private String correctAnswer = "";
    private boolean isAnswered = false;

    private DatabaseReference participationRef;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // 绑定视图
        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvFeedback = findViewById(R.id.tvFeedback);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        btnOption4 = findViewById(R.id.btnOption4);
        btnNext = findViewById(R.id.btnNext);

        // 接收传来的 Tournament 数据
        String tournamentJson = getIntent().getStringExtra("tournament");
        tournament = new Gson().fromJson(tournamentJson, Tournament.class);

        if (tournament != null && tournament.getQuestions() != null) {
            questions = tournament.getQuestions();
        } else {
            Toast.makeText(this, "Error loading questions", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        participationRef = FirebaseDatabase.getInstance().getReference("participations");

        // 选项按钮点击事件
        View.OnClickListener optionClickListener = v -> {
            if (isAnswered) return; // 已经答过就不让点了
            Button clickedBtn = (Button) v;
            String selectedAnswer = clickedBtn.getText().toString();
            checkAnswer(selectedAnswer);
        };

        btnOption1.setOnClickListener(optionClickListener);
        btnOption2.setOnClickListener(optionClickListener);
        btnOption3.setOnClickListener(optionClickListener);
        btnOption4.setOnClickListener(optionClickListener);

        // 下一题按钮点击事件
        btnNext.setOnClickListener(v -> {
            currentQuestionIndex++;
            if (currentQuestionIndex < questions.size()) {
                loadQuestion();
            } else {
                finishQuiz();
            }
        });

        // 加载第一题
        loadQuestion();
    }

    private void loadQuestion() {
        isAnswered = false;
        tvFeedback.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);

        Question q = questions.get(currentQuestionIndex);
        correctAnswer = q.getCorrect_answer();

        tvProgress.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
        tvQuestion.setText(q.getQuestion());

        // 合并选项并打乱顺序
        List<String> allOptions = new ArrayList<>(q.getIncorrect_answers());
        allOptions.add(correctAnswer);
        Collections.shuffle(allOptions);

        // 确保有4个选项，不足的隐藏
        Button[] buttons = {btnOption1, btnOption2, btnOption3, btnOption4};
        for (int i = 0; i < buttons.length; i++) {
            if (i < allOptions.size()) {
                buttons[i].setText(allOptions.get(i));
                buttons[i].setVisibility(View.VISIBLE);
                buttons[i].setEnabled(true);
                buttons[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#FFFFFF"))); // 重置为白色
            } else {
                buttons[i].setVisibility(View.GONE);
            }
        }
    }

    private void checkAnswer(String selectedAnswer) {
        isAnswered = true;

        // 禁用所有选项按钮
        btnOption1.setEnabled(false);
        btnOption2.setEnabled(false);
        btnOption3.setEnabled(false);
        btnOption4.setEnabled(false);

        tvFeedback.setVisibility(View.VISIBLE);

        if (selectedAnswer.equals(correctAnswer)) {
            score++;
            tvFeedback.setText("✅ Correct!");
            tvFeedback.setTextColor(android.graphics.Color.parseColor("#4CAF50")); // 绿色
        } else {
            tvFeedback.setText("❌ Incorrect. The correct answer is: " + correctAnswer);
            tvFeedback.setTextColor(android.graphics.Color.parseColor("#F44336")); // 红色
        }

        // 显示下一题按钮
        btnNext.setVisibility(View.VISIBLE);
        if (currentQuestionIndex == questions.size() - 1) {
            btnNext.setText("Finish Quiz");
        } else {
            btnNext.setText("Next Question");
        }
    }

    private void finishQuiz() {
        // 把分数存到 Firebase: participations/{userId}/{tournamentId}
        participationRef.child(currentUserId).child(tournament.getId()).setValue(score)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // 弹窗显示最终得分
                        new androidx.appcompat.app.AlertDialog.Builder(QuizActivity.this)
                                .setTitle("Quiz Completed!")
                                .setMessage("Your score: " + score + " / " + questions.size())
                                .setCancelable(false)
                                .setPositiveButton("Back to Dashboard", (dialog, which) -> {
                                    finish(); // 关闭答题页，回到 Player Dashboard
                                })
                                .show();
                    } else {
                        Toast.makeText(QuizActivity.this, "Failed to save score", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }
}