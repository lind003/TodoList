package com.example.todolist.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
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
import com.example.todolist.model.TodoItem;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddTodoActivity extends AppCompatActivity {

    private TextView tvStartTime;
    private TextView tvEndTime;
    private TextView tvTodoFrequency;
    private TextView tvPriority;
    private Switch switchTodoReminder;
    private RecyclerView rvColorPicker;
    private LinearLayout llSubTasks;
    private EditText etTaskName;
    private int selectedColorIndex = 0;

    private List<TodoItem.SubTask> subTaskList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_todo);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("添加待办");
        }

        initViews();
        initColorPicker();
    }

    private void initViews() {
        rvColorPicker = findViewById(R.id.rv_color_picker_todo);
        tvStartTime = findViewById(R.id.tv_start_time_todo);
        tvEndTime = findViewById(R.id.tv_end_time_todo);
        tvTodoFrequency = findViewById(R.id.tv_todo_frequency);
        tvPriority = findViewById(R.id.tv_priority);
        switchTodoReminder = findViewById(R.id.switch_todo_reminder);
        llSubTasks = findViewById(R.id.ll_sub_tasks);
        etTaskName = findViewById(R.id.et_task_name);

        // 设置日期
        Calendar cal = Calendar.getInstance();
        tvStartTime.setText(String.format("%d.%02d.%02d", cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)));
        cal.add(Calendar.DAY_OF_MONTH, 1);
        tvEndTime.setText(String.format("%d.%02d.%02d", cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)));

        // 点击事件
        findViewById(R.id.ll_start_time_todo).setOnClickListener(v -> showDatePicker(tvStartTime));
        findViewById(R.id.ll_end_time_todo).setOnClickListener(v -> showDatePicker(tvEndTime));
        findViewById(R.id.ll_todo_frequency).setOnClickListener(v -> showFrequencyDialog());
        findViewById(R.id.ll_priority).setOnClickListener(v -> showPriorityDialog());
        switchTodoReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // 处理提醒开关变化
        });

        // 添加子任务按钮
        findViewById(R.id.btn_add_sub_task).setOnClickListener(v -> addSubTask());

        // 创建待办按钮
        findViewById(R.id.btn_create_todo).setOnClickListener(v -> createTodo());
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

    private void showDatePicker(TextView target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            target.setText(String.format("%d.%02d.%02d", year, month + 1, day));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showFrequencyDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_options, null);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);
        tvTitle.setText("选择待办频率");

        LinearLayout llOptions = view.findViewById(R.id.ll_options);
        String[] options = {"关闭", "每天", "每周", "每周几天", "每月", "每月几天"};
        for (String option : options) {
            TextView tvOption = new TextView(this);
            tvOption.setText(option);
            tvOption.setTextSize(16);
            tvOption.setPadding(32, 24, 32, 24);
            tvOption.setTextColor(0xFF3E2723);
            tvOption.setBackgroundResource(R.drawable.ripple_item);
            tvOption.setOnClickListener(v -> {
                tvTodoFrequency.setText(option);
                dialog.dismiss();
            });
            llOptions.addView(tvOption);
        }

        dialog.setContentView(view);
        dialog.show();
    }

    private void showPriorityDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_priority, null);

        LinearLayout llHigh = view.findViewById(R.id.ll_high_priority);
        LinearLayout llMedium = view.findViewById(R.id.ll_medium_priority);
        LinearLayout llLow = view.findViewById(R.id.ll_low_priority);
        LinearLayout llNone = view.findViewById(R.id.ll_none_priority);

        llHigh.setOnClickListener(v -> {
            tvPriority.setText("高优先级");
            dialog.dismiss();
        });
        llMedium.setOnClickListener(v -> {
            tvPriority.setText("中优先级");
            dialog.dismiss();
        });
        llLow.setOnClickListener(v -> {
            tvPriority.setText("低优先级");
            dialog.dismiss();
        });
        llNone.setOnClickListener(v -> {
            tvPriority.setText("无优先级");
            dialog.dismiss();
        });

        dialog.setContentView(view);
        dialog.show();
    }

    /**
     * 添加子任务
     */
    private void addSubTask() {
        View subTaskView = LayoutInflater.from(this).inflate(R.layout.item_sub_task, llSubTasks, false);

        CheckBox checkBox = subTaskView.findViewById(R.id.cb_sub_task);
        EditText etSubTask = subTaskView.findViewById(R.id.et_sub_task);
        ImageButton btnRemove = subTaskView.findViewById(R.id.btn_remove_sub_task);

        // 删除按钮
        btnRemove.setOnClickListener(v -> {
            llSubTasks.removeView(subTaskView);
            // 从列表中移除
            updateSubTaskList();
        });

        llSubTasks.addView(subTaskView);
    }

    /**
     * 更新子任务列表
     */
    private void updateSubTaskList() {
        subTaskList.clear();
        for (int i = 0; i < llSubTasks.getChildCount(); i++) {
            View view = llSubTasks.getChildAt(i);
            EditText etSubTask = view.findViewById(R.id.et_sub_task);
            CheckBox checkBox = view.findViewById(R.id.cb_sub_task);

            if (etSubTask != null) {
                String text = etSubTask.getText().toString().trim();
                if (!text.isEmpty()) {
                    TodoItem.SubTask subTask = new TodoItem.SubTask(text);
                    subTask.setCompleted(checkBox != null && checkBox.isChecked());
                    subTaskList.add(subTask);
                }
            }
        }
    }

    private void createTodo() {
        String title = etTaskName.getText().toString().trim();
        if (title.isEmpty()) {
            etTaskName.setError("请输入任务名称");
            etTaskName.requestFocus();
            return;
        }

        // 检查是否有子任务
        updateSubTaskList();
        if (subTaskList.isEmpty()) {
            Toast.makeText(this, "请至少添加一个待办事项", Toast.LENGTH_SHORT).show();
            return;
        }

        // 创建TodoItem
        TodoItem todo = new TodoItem();
        todo.setTitle(title);
        todo.setDescription(tvStartTime.getText() + " - " + tvEndTime.getText());

        // 设置优先级
        String priorityText = tvPriority.getText().toString();
        if (priorityText.contains("高")) {
            todo.setPriority(TodoItem.PRIORITY_HIGH);
        } else if (priorityText.contains("低")) {
            todo.setPriority(TodoItem.PRIORITY_LOW);
        } else {
            todo.setPriority(TodoItem.PRIORITY_MEDIUM);
        }

        // 添加子任务
        for (TodoItem.SubTask subTask : subTaskList) {
            todo.addSubTask(subTask);
        }

        todo.setHasReminder(switchTodoReminder.isChecked());

        // 保存到数据库
        TodoDbHelper dbHelper = TodoDbHelper.getInstance(this);
        dbHelper.insertTodo(todo);

        Toast.makeText(this, "待办创建成功！包含 " + subTaskList.size() + " 个子任务", Toast.LENGTH_SHORT).show();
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