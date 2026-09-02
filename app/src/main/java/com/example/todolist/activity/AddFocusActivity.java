package com.example.todolist.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.todolist.adapter.ColorAdapter;

import com.example.todolist.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

public class AddFocusActivity extends AppCompatActivity {

    private TextView tvFocusDuration;
    private TextView tvShortBreak;
    private TextView tvLongBreak;
    private TextView tvLongBreakInterval;
    private TextView tvAutoFocusCount;
    private TextView tvAutoStartFocus;
    private TextView tvAutoStartBreak;
    private RecyclerView rvColorPicker;
    private int selectedColorIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_focus);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("添加专注");
        }

        initViews();
        initColorPicker();
    }

    private void initViews() {
        rvColorPicker = findViewById(R.id.rv_color_picker_focus);
        tvFocusDuration = findViewById(R.id.tv_focus_duration);
        tvShortBreak = findViewById(R.id.tv_short_break);
        tvLongBreak = findViewById(R.id.tv_long_break);
        tvLongBreakInterval = findViewById(R.id.tv_long_break_interval);
        tvAutoFocusCount = findViewById(R.id.tv_auto_focus_count);
        tvAutoStartFocus = findViewById(R.id.tv_auto_start_focus);
        tvAutoStartBreak = findViewById(R.id.tv_auto_start_break);

        // 设置默认值
        tvFocusDuration.setText("25分钟");
        tvShortBreak.setText("5分钟");
        tvLongBreak.setText("15分钟");
        tvLongBreakInterval.setText("4个");
        tvAutoFocusCount.setText("永久");

        // 点击事件
        findViewById(R.id.ll_focus_duration).setOnClickListener(v -> showDurationDialog("专注时长", tvFocusDuration, "分钟"));
        findViewById(R.id.ll_short_break).setOnClickListener(v -> showDurationDialog("短休息时长", tvShortBreak, "分钟"));
        findViewById(R.id.ll_long_break).setOnClickListener(v -> showDurationDialog("长休息时长", tvLongBreak, "分钟"));
        findViewById(R.id.ll_long_break_interval).setOnClickListener(v -> showDurationDialog("长休息间隔", tvLongBreakInterval, "个"));
        findViewById(R.id.ll_auto_focus_count).setOnClickListener(v -> showAutoFocusDialog());

        // Switch 的处理
        findViewById(R.id.switch_auto_start_focus).setOnClickListener(v -> {
            // Switch 开关逻辑
        });
        findViewById(R.id.switch_auto_start_break).setOnClickListener(v -> {
            // Switch 开关逻辑
        });
        findViewById(R.id.btn_create_focus).setOnClickListener(v -> createFocus());
    }

    private void initColorPicker() {
        List<Integer> colors = new ArrayList<>();
        colors.add(0xFF2196F3);  // 蓝
        colors.add(0xFFF44336);  // 红
        colors.add(0xFF4CAF50);  // 绿
        colors.add(0xFFFF9800);  // 橙
        colors.add(0xFF9C27B0);  // 紫
        colors.add(0xFF009688);  // 青
        colors.add(0xFF795548);  // 棕
        colors.add(0xFFFFEB3B);  // 黄

        ColorAdapter adapter = new ColorAdapter(colors, position -> {
            selectedColorIndex = position;
        });
        rvColorPicker.setLayoutManager(new GridLayoutManager(this, 8));
        rvColorPicker.setAdapter(adapter);
    }

    private void showDurationDialog(String title, TextView target, String unit) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_number_picker, null);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);
        tvTitle.setText(title);


        LinearLayout llOptions = view.findViewById(R.id.ll_options);
        int[] values = {0, 5, 10, 15, 20, 25, 30, 45, 60};
        for (int value : values) {
            TextView tvOption = new TextView(this);
            tvOption.setText(value + unit);
            tvOption.setTextSize(16);
            tvOption.setPadding(32, 24, 32, 24);
            tvOption.setTextColor(0xFF3E2723);
            tvOption.setBackgroundResource(R.drawable.ripple_item);
            tvOption.setOnClickListener(v -> {
                target.setText(value + unit);
                dialog.dismiss();
            });
            llOptions.addView(tvOption);
        }

        dialog.setContentView(view);
        dialog.show();
    }

    private void showAutoFocusDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_options, null);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);
        tvTitle.setText("自动番茄专注次数");

        LinearLayout llOptions = view.findViewById(R.id.ll_options);
        String[] options = {"永久", "1次", "2次", "3次", "4次", "5次", "8次", "10次"};
        for (String option : options) {
            TextView tvOption = new TextView(this);
            tvOption.setText(option);
            tvOption.setTextSize(16);
            tvOption.setPadding(32, 24, 32, 24);
            tvOption.setTextColor(0xFF3E2723);
            tvOption.setBackgroundResource(R.drawable.ripple_item);
            tvOption.setOnClickListener(v -> {
                tvAutoFocusCount.setText(option);
                dialog.dismiss();
            });
            llOptions.addView(tvOption);
        }

        dialog.setContentView(view);
        dialog.show();
    }



    private void createFocus() {
        Toast.makeText(this, "专注创建成功", Toast.LENGTH_SHORT).show();
        finish();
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