package com.example.todolist.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;

public class ReminderManageActivity extends AppCompatActivity {

    private LinearLayout llReminderList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_manage);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("提醒时间管理");
        }

        llReminderList = findViewById(R.id.ll_reminder_list);
        ImageButton btnAdd = findViewById(R.id.btn_add_reminder);

        btnAdd.setOnClickListener(v -> showTimePicker());

        // 加载默认提醒
        loadDefaultReminders();
    }

    private void loadDefaultReminders() {
        addReminderItem("每天", "09:00");
    }

    private void showTimePicker() {
        // 简化版，实际应使用TimePickerDialog
        addReminderItem("每天", "08:00");
        Toast.makeText(this, "提醒时间添加成功", Toast.LENGTH_SHORT).show();
    }

    private void addReminderItem(String repeat, String time) {
        View itemView = getLayoutInflater().inflate(R.layout.item_reminder, llReminderList, false);

        TextView tvRepeat = itemView.findViewById(R.id.tv_reminder_repeat);
        TextView tvTime = itemView.findViewById(R.id.tv_reminder_time);
        ImageButton btnMore = itemView.findViewById(R.id.btn_more);

        tvRepeat.setText(repeat);
        tvTime.setText(time);

        btnMore.setOnClickListener(v -> {
            Toast.makeText(this, "更多选项", Toast.LENGTH_SHORT).show();
        });

        llReminderList.addView(itemView);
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