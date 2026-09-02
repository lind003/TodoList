package com.example.todolist.activity;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;

public class ProviderDemoActivity extends AppCompatActivity {

    private TextView tvProviderData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_demo);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("ContentProvider数据共享演示");
        }

        tvProviderData = findViewById(R.id.tv_provider_data);

        Button btnQuery = findViewById(R.id.btn_query);
        Button btnInsert = findViewById(R.id.btn_insert);

        btnQuery.setOnClickListener(v -> queryTodos());
        btnInsert.setOnClickListener(v -> insertDemoTodo());
    }

    private void queryTodos() {
        try {
            // 使用正确的URI查询
            Uri uri = Uri.parse("content://com.example.todolist.provider/todo");
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                StringBuilder sb = new StringBuilder();
                sb.append("查询到 ").append(cursor.getCount()).append(" 条待办：\n\n");

                // 获取列名
                String[] columns = cursor.getColumnNames();
                sb.append("列名: ");
                for (String col : columns) {
                    sb.append(col).append(", ");
                }
                sb.append("\n\n");

                do {
                    // 安全获取列索引
                    int titleIndex = cursor.getColumnIndex("title");
                    int categoryIndex = cursor.getColumnIndex("category");
                    int completedIndex = cursor.getColumnIndex("completed");
                    int idIndex = cursor.getColumnIndex("id");

                    sb.append("ID: ").append(idIndex >= 0 ? cursor.getString(idIndex) : "N/A").append("\n");
                    sb.append("标题: ").append(titleIndex >= 0 ? cursor.getString(titleIndex) : "N/A").append("\n");
                    sb.append("分类: ").append(categoryIndex >= 0 ? cursor.getString(categoryIndex) : "N/A").append("\n");
                    sb.append("状态: ").append(completedIndex >= 0 ?
                            (cursor.getInt(completedIndex) == 1 ? "已完成" : "未完成") : "N/A").append("\n");
                    sb.append("-------------------\n");
                } while (cursor.moveToNext());
                cursor.close();
                tvProviderData.setText(sb.toString());
            } else {
                tvProviderData.setText("暂无数据，请先通过主应用添加待办事项");
                Toast.makeText(this, "数据库为空，请先添加待办", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            tvProviderData.setText("查询失败: " + e.getMessage() + "\n\n请确保：\n1. 已添加待办事项\n2. ContentProvider已正确配置");
            Toast.makeText(this, "查询失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void insertDemoTodo() {
        Toast.makeText(this, "请通过主应用添加待办，数据会自动共享", Toast.LENGTH_SHORT).show();
    }
}