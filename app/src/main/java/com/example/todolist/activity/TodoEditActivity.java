package com.example.todolist.activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;
import com.example.todolist.ai.TodoClassifier;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.TodoItem;

import java.util.Calendar;

public class TodoEditActivity extends AppCompatActivity {

    public static final String EXTRA_TODO = "extra_todo";
    public static final String EXTRA_IS_EDIT = "extra_is_edit";

    private EditText etTitle;
    private EditText etDesc;
    private Spinner spinnerPriority;
    private Spinner spinnerCategory;
    private Button btnPickTime;
    private Button btnSave;
    private Switch switchReminder;
    private EditText etLocation;

    private TodoDbHelper dbHelper;
    private TodoItem currentTodo;
    private boolean isEditMode = false;
    private long selectedDueTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo_edit);

        dbHelper = TodoDbHelper.getInstance(this);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupSpinners();
        setupListeners();

        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_TODO)) {
            currentTodo = (TodoItem) intent.getSerializableExtra(EXTRA_TODO);
            isEditMode = intent.getBooleanExtra(EXTRA_IS_EDIT, false);
            if (currentTodo != null) {
                populateFields();
                setTitle("编辑待办");
            }
        } else {
            currentTodo = new TodoItem();
            setTitle("新建待办");
        }
    }

    private void initViews() {
        etTitle = findViewById(R.id.et_title);
        etDesc = findViewById(R.id.et_description);
        spinnerPriority = findViewById(R.id.spinner_priority);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnPickTime = findViewById(R.id.btn_pick_time);
        btnSave = findViewById(R.id.btn_save);
        switchReminder = findViewById(R.id.switch_reminder);
        etLocation = findViewById(R.id.et_location);
    }

    private void setupSpinners() {
        String[] priorities = {"低", "中", "高"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, priorities);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);

        String[] categories = {"默认", "工作", "学习", "生活", "购物", "健康"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
    }

    private void setupListeners() {
        btnPickTime.setOnClickListener(v -> showDateTimePicker());
        btnSave.setOnClickListener(v -> saveTodo());
    }

    private void populateFields() {
        etTitle.setText(currentTodo.getTitle());
        etDesc.setText(currentTodo.getDescription());
        etLocation.setText(currentTodo.getLocation() != null ? currentTodo.getLocation() : "");
        switchReminder.setChecked(currentTodo.isHasReminder());

        int priorityIndex = currentTodo.getPriority() - 1;
        if (priorityIndex >= 0 && priorityIndex < 3) {
            spinnerPriority.setSelection(priorityIndex);
        }

        String category = currentTodo.getCategory();
        String[] categories = {"默认", "工作", "学习", "生活", "购物", "健康"};
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                spinnerCategory.setSelection(i);
                break;
            }
        }

        selectedDueTime = currentTodo.getDueTime();
        if (selectedDueTime > 0) {
            btnPickTime.setText("已选择到期时间");
        }
    }

    private void showDateTimePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, day) -> {
            calendar.set(year, month, day);

            TimePickerDialog timePicker = new TimePickerDialog(this, (view1, hour, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
                selectedDueTime = calendar.getTimeInMillis();
                btnPickTime.setText(String.format("到期时间: %d-%02d-%02d %02d:%02d",
                        year, month + 1, day, hour, minute));
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            timePicker.show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void saveTodo() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("请输入标题");
            etTitle.requestFocus();
            return;
        }

        currentTodo.setTitle(title);
        currentTodo.setDescription(etDesc.getText().toString().trim());
        currentTodo.setPriority(spinnerPriority.getSelectedItemPosition() + 1);
        currentTodo.setCategory((String) spinnerCategory.getSelectedItem());
        currentTodo.setDueTime(selectedDueTime);
        currentTodo.setLocation(etLocation.getText().toString().trim());
        currentTodo.setHasReminder(switchReminder.isChecked());
        if (switchReminder.isChecked()) {
            currentTodo.setReminderTime(selectedDueTime);
        }

        // ===== AI智能分类 =====
        TodoClassifier classifier = new TodoClassifier(this);
        String content = title + " " + (currentTodo.getDescription() != null ? currentTodo.getDescription() : "");

        // 获取AI分类
        String aiTags = classifier.classify(content);
        currentTodo.setAiTags(aiTags);

        // 打印日志查看AI结果
        android.util.Log.d("AI_DEBUG", "Content: " + content);
        android.util.Log.d("AI_DEBUG", "AI Tags: " + aiTags);

        // 显示AI结果
        Toast.makeText(this, "AI分析: " + aiTags, Toast.LENGTH_LONG).show();

        // AI建议的优先级
        int aiPriority = classifier.suggestPriority(content);
        // 如果用户选择"中"（默认），使用AI建议
        if (spinnerPriority.getSelectedItemPosition() == 1) {
            currentTodo.setPriority(aiPriority);
        }

        // AI建议的分类
        String aiCategory = classifier.suggestCategory(content);
        // 如果用户选择"默认"，使用AI建议
        if ("默认".equals(spinnerCategory.getSelectedItem())) {
            currentTodo.setCategory(aiCategory);
        }

        if (isEditMode) {
            dbHelper.updateTodo(currentTodo);
            Toast.makeText(this, "已更新 (AI: " + aiTags + ")", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.insertTodo(currentTodo);
            Toast.makeText(this, "已添加！AI分类: " + aiTags, Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK);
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