package com.example.todolist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.TodoItem;
import com.example.todolist.util.FileUtil;
import com.example.todolist.util.PreferenceUtil;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private TodoDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("设置");
            actionBar.setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_top_gradient));
        }

        dbHelper = TodoDbHelper.getInstance(this);

        initViews();
    }

    private void initViews() {
        // 关于我们
        findViewById(R.id.item_about).setOnClickListener(v -> {
            startActivity(new Intent(this, AboutActivity.class));
        });

        // 问题反馈
        findViewById(R.id.item_feedback).setOnClickListener(v -> {
            startActivity(new Intent(this, FeedbackActivity.class));
        });

        // 隐私政策
        findViewById(R.id.item_privacy).setOnClickListener(v -> {
            startActivity(new Intent(this, PrivacyActivity.class));
        });

        // 用户服务
        findViewById(R.id.item_user_service).setOnClickListener(v -> {
            Toast.makeText(this, "用户服务", Toast.LENGTH_SHORT).show();
        });

        // 版本更新
        findViewById(R.id.item_version).setOnClickListener(v -> {
            Toast.makeText(this, "当前版本: 1.0.0", Toast.LENGTH_SHORT).show();
        });

        // ===== 数据持久化功能展示 =====

        // 导出数据（文件存储 - JSON）
        findViewById(R.id.item_export_json).setOnClickListener(v -> {
            List<TodoItem> todos = dbHelper.getAllTodos();
            boolean success = FileUtil.exportToJson(this, todos, "todo_export");
            if (success) {
                Toast.makeText(this, "JSON导出成功！路径: " + FileUtil.getExportPath(this), Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "导出失败", Toast.LENGTH_SHORT).show();
            }
        });

        // 导出数据（文件存储 - TXT）
        findViewById(R.id.item_export_txt).setOnClickListener(v -> {
            List<TodoItem> todos = dbHelper.getAllTodos();
            boolean success = FileUtil.exportToTxt(this, todos, "todo_export_txt");
            if (success) {
                Toast.makeText(this, "TXT导出成功！", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "导出失败", Toast.LENGTH_SHORT).show();
            }
        });

        // 导入数据（文件存储）
        findViewById(R.id.item_import).setOnClickListener(v -> {
            List<TodoItem> imported = FileUtil.importFromJson(this, "todo_export");
            if (!imported.isEmpty()) {
                for (TodoItem todo : imported) {
                    dbHelper.insertTodo(todo);
                }
                Toast.makeText(this, "成功导入 " + imported.size() + " 条待办", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "没有找到导出文件", Toast.LENGTH_SHORT).show();
            }
        });

        // 清除SharedPreferences（展示轻量级存储）
        findViewById(R.id.item_clear_prefs).setOnClickListener(v -> {
            PreferenceUtil.getInstance(this).clearAll();
            Toast.makeText(this, "已清除所有偏好设置（SharedPreferences演示）", Toast.LENGTH_SHORT).show();
        });

        // ContentProvider数据共享演示
        findViewById(R.id.item_provider_demo).setOnClickListener(v -> {
            startActivity(new Intent(this, ProviderDemoActivity.class));
        });

        // 退出登录
        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            PreferenceUtil.getInstance(this).clearUser();
            Toast.makeText(this, "已退出登录", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // 注销账号
        findViewById(R.id.btn_delete_account).setOnClickListener(v -> {
            Toast.makeText(this, "注销账号功能开发中", Toast.LENGTH_SHORT).show();
        });


        // 强制下线演示（广播机制）
        findViewById(R.id.item_force_offline).setOnClickListener(v -> {
            // 发送强制下线广播
            Intent intent = new Intent("com.example.todolist.FORCE_OFFLINE");
            intent.setPackage(getPackageName());
            sendBroadcast(intent);
        });

        // 网络状态
        findViewById(R.id.item_network_status).setOnClickListener(v -> {
            boolean available = com.example.todolist.util.NetworkUtil.isNetworkAvailable(this);
            String type = com.example.todolist.util.NetworkUtil.getNetworkType(this);
            Toast.makeText(this, "网络" + (available ? "已连接" : "未连接") + " (" + type + ")", Toast.LENGTH_LONG).show();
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