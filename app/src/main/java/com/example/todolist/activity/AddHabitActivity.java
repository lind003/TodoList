package com.example.todolist.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.adapter.ColorAdapter;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.HabitItem;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddHabitActivity extends AppCompatActivity {

    private TextView tvStartTime;
    private TextView tvHabitMeasure;
    private TextView tvHabitScene;
    private TextView tvRepeatFrequency;
    private TextView tvHabitPeriod;
    private Switch switchHabitReminder;
    private RecyclerView rvColorPicker;
    private int selectedColorIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("添加习惯");
        }

        initViews();
        initColorPicker();
    }

    private void initViews() {
        rvColorPicker = findViewById(R.id.rv_color_picker);
        tvStartTime = findViewById(R.id.tv_start_time);
        tvHabitMeasure = findViewById(R.id.tv_habit_measure);
        tvHabitScene = findViewById(R.id.tv_habit_scene);
        tvRepeatFrequency = findViewById(R.id.tv_repeat_frequency);
        tvHabitPeriod = findViewById(R.id.tv_habit_period);
        switchHabitReminder = findViewById(R.id.switch_habit_reminder);

        // 设置当前日期
        Calendar cal = Calendar.getInstance();
        tvStartTime.setText(String.format("%d.%02d.%02d", cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)));

        // 点击事件
        findViewById(R.id.ll_start_time).setOnClickListener(v -> showDatePicker());
        findViewById(R.id.ll_habit_measure).setOnClickListener(v -> showMeasureDialog());
        findViewById(R.id.ll_habit_scene).setOnClickListener(v -> showSceneDialog());
        findViewById(R.id.ll_repeat_frequency).setOnClickListener(v -> showFrequencyDialog());
        findViewById(R.id.ll_habit_period).setOnClickListener(v -> showPeriodDialog());
        // Switch 不需要设置点击事件，使用 OnCheckedChangeListener
        switchHabitReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // 处理提醒开关状态变化
            // 可以在这里保存状态或执行其他操作
        });
        findViewById(R.id.btn_create_habit).setOnClickListener(v -> createHabit());
    }

    private void initColorPicker() {
        List<Integer> colors = new ArrayList<>();
        colors.add(0xFF2196F3);
        colors.add(0xFFF44336);
        colors.add(0xFF4CAF50);
        colors.add(0xFFFF9800);
        colors.add(0xFF9C27B0);
        colors.add(0xFF009688);
        colors.add(0xFF795548);
        colors.add(0xFFFFEB3B);

        ColorAdapter adapter = new ColorAdapter(colors, position -> {
            selectedColorIndex = position;
        });
        rvColorPicker.setLayoutManager(new GridLayoutManager(this, 8));
        rvColorPicker.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            tvStartTime.setText(String.format("%d.%02d.%02d", year, month + 1, day));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showMeasureDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_options, null);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);
        tvTitle.setText("选择习惯计量");

        LinearLayout llOptions = view.findViewById(R.id.ll_options);
        String[] options = {"单次", "多次", "计时", "计数"};
        for (String option : options) {
            TextView tvOption = new TextView(this);
            tvOption.setText(option);
            tvOption.setTextSize(16);
            tvOption.setPadding(32, 24, 32, 24);
            tvOption.setTextColor(0xFF3E2723);
            tvOption.setBackgroundResource(R.drawable.ripple_item);
            tvOption.setOnClickListener(v -> {
                tvHabitMeasure.setText(option);
                dialog.dismiss();
            });
            llOptions.addView(tvOption);
        }

        dialog.setContentView(view);
        dialog.show();
    }

    private void showSceneDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_options, null);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);
        tvTitle.setText("选择情景时间");

        LinearLayout llOptions = view.findViewById(R.id.ll_options);
        String[] options = {"早上", "上午", "中午", "下午", "晚上"};
        for (String option : options) {
            TextView tvOption = new TextView(this);
            tvOption.setText(option);
            tvOption.setTextSize(16);
            tvOption.setPadding(32, 24, 32, 24);
            tvOption.setTextColor(0xFF3E2723);
            tvOption.setBackgroundResource(R.drawable.ripple_item);
            tvOption.setOnClickListener(v -> {
                tvHabitScene.setText(option);
                dialog.dismiss();
            });
            llOptions.addView(tvOption);
        }

        dialog.setContentView(view);
        dialog.show();
    }

    private void showFrequencyDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_options, null);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);
        tvTitle.setText("选择习惯频率");

        LinearLayout llOptions = view.findViewById(R.id.ll_options);
        String[] options = {"每天", "每周", "每周几天", "每月", "每月几天"};
        for (String option : options) {
            TextView tvOption = new TextView(this);
            tvOption.setText(option);
            tvOption.setTextSize(16);
            tvOption.setPadding(32, 24, 32, 24);
            tvOption.setTextColor(0xFF3E2723);
            tvOption.setBackgroundResource(R.drawable.ripple_item);
            tvOption.setOnClickListener(v -> {
                tvRepeatFrequency.setText(option);
                dialog.dismiss();
            });
            llOptions.addView(tvOption);
        }

        dialog.setContentView(view);
        dialog.show();
    }

    private void showPeriodDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_options, null);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);
        tvTitle.setText("选择习惯周期");

        LinearLayout llOptions = view.findViewById(R.id.ll_options);
        String[] options = {"永久", "5天", "7天", "10天", "14天", "15天", "20天", "30天"};
        for (String option : options) {
            TextView tvOption = new TextView(this);
            tvOption.setText(option);
            tvOption.setTextSize(16);
            tvOption.setPadding(32, 24, 32, 24);
            tvOption.setTextColor(0xFF3E2723);
            tvOption.setBackgroundResource(R.drawable.ripple_item);
            tvOption.setOnClickListener(v -> {
                tvHabitPeriod.setText(option);
                dialog.dismiss();
            });
            llOptions.addView(tvOption);
        }

        dialog.setContentView(view);
        dialog.show();
    }

    private void createHabit() {
        EditText etHabitName = findViewById(R.id.et_habit_name);
        String name = etHabitName.getText().toString().trim();

        if (name.isEmpty()) {
            etHabitName.setError("请输入习惯名称");
            etHabitName.requestFocus();
            return;
        }

        // 创建习惯对象
        HabitItem habit = new HabitItem();
        habit.name = name;
        habit.time = tvStartTime.getText().toString();
        habit.color = getSelectedColor();

        // 保存到数据库
        TodoDbHelper dbHelper = TodoDbHelper.getInstance(this);
        long result = dbHelper.insertHabit(habit);

        if (result > 0) {
            Toast.makeText(this, "习惯创建成功", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK); // 设置返回结果，让Fragment刷新
            finish();
        } else {
            Toast.makeText(this, "创建失败", Toast.LENGTH_SHORT).show();
        }
    }

    private int getSelectedColor() {
        // 根据 selectedColorIndex 返回颜色
        int[] colors = {0xFF2196F3, 0xFFF44336, 0xFF4CAF50, 0xFFFF9800,
                0xFF9C27B0, 0xFF009688, 0xFF795548, 0xFFFFEB3B};
        if (selectedColorIndex >= 0 && selectedColorIndex < colors.length) {
            return colors[selectedColorIndex];
        }
        return colors[0];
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