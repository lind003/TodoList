package com.example.todolist.activity;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;

public class FocusTimerActivity extends AppCompatActivity {

    private TextView tvTimer;
    private TextView tvStatus;
    private Button btnStart;
    private Button btnPause;
    private Button btnReset;

    private CountDownTimer countDownTimer;
    private boolean isRunning = false;
    private boolean isPaused = false;
    private long timeLeftInMillis = 25 * 60 * 1000; // 默认25分钟

    // 番茄钟配置
    private long focusDuration = 25 * 60 * 1000; // 专注时长
    private long shortBreak = 5 * 60 * 1000;     // 短休息
    private long longBreak = 15 * 60 * 1000;     // 长休息
    private int focusCount = 0;                   // 已完成专注次数
    private boolean isBreakTime = false;           // 是否在休息时间

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus_timer);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("番茄钟");
        }

        initViews();
        updateTimerDisplay();
    }

    private void initViews() {
        tvTimer = findViewById(R.id.tv_timer);
        tvStatus = findViewById(R.id.tv_status);
        btnStart = findViewById(R.id.btn_start);
        btnPause = findViewById(R.id.btn_pause);
        btnReset = findViewById(R.id.btn_reset);

        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnReset.setOnClickListener(v -> resetTimer());
    }

    private void startTimer() {
        if (isRunning) return;

        isRunning = true;
        isPaused = false;
        tvStatus.setText(isBreakTime ? "休息中..." : "专注中...");
        btnStart.setEnabled(false);
        btnPause.setEnabled(true);

        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerDisplay();
            }

            @Override
            public void onFinish() {
                isRunning = false;
                onTimerComplete();
            }
        }.start();
    }

    private void onTimerComplete() {
        if (isBreakTime) {
            // 休息结束，开始下一次专注
            isBreakTime = false;
            timeLeftInMillis = focusDuration;
            tvStatus.setText("休息结束！准备专注");
            btnStart.setText("开始专注");
        } else {
            // 专注结束
            focusCount++;
            if (focusCount % 4 == 0) {
                // 每4个番茄钟后长休息
                isBreakTime = true;
                timeLeftInMillis = longBreak;
                tvStatus.setText("专注完成！长休息");
                Toast.makeText(this, "完成" + focusCount + "个番茄钟！进入长休息", Toast.LENGTH_LONG).show();
            } else {
                // 短休息
                isBreakTime = true;
                timeLeftInMillis = shortBreak;
                tvStatus.setText("专注完成！休息5分钟");
                Toast.makeText(this, "专注完成！休息5分钟", Toast.LENGTH_LONG).show();
            }
            btnStart.setText("开始休息");
        }

        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        updateTimerDisplay();
    }

    private void pauseTimer() {
        if (!isRunning) return;

        countDownTimer.cancel();
        isRunning = false;
        isPaused = true;
        tvStatus.setText(isBreakTime ? "休息已暂停" : "专注已暂停");
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        btnStart.setText("继续");
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isRunning = false;
        isPaused = false;
        isBreakTime = false;
        timeLeftInMillis = focusDuration;
        focusCount = 0;
        tvStatus.setText("准备开始");
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        btnStart.setText("开始专注");
        updateTimerDisplay();
    }

    private void updateTimerDisplay() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format("%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}