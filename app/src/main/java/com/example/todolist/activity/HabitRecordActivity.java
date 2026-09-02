package com.example.todolist.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;

public class HabitRecordActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TextView tvRecordInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_record);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("打卡记录");
        }

        calendarView = findViewById(R.id.calendar_view);
        tvRecordInfo = findViewById(R.id.tv_record_info);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            tvRecordInfo.setText(String.format("%d年%d月%d日\n今日打卡状态：未打卡", year, month + 1, dayOfMonth));
        });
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