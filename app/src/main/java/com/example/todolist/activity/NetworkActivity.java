package com.example.todolist.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.TodoItem;
import com.example.todolist.util.FileUtil;
import com.example.todolist.util.NetworkUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * 网络功能Activity
 * 整合网络技术的应用：
 * 1. HTTP请求获取网络数据
 * 2. 网络状态检测
 * 3. 线下保存功能（离线缓存）
 * 4. 数据导出导入
 */
public class NetworkActivity extends AppCompatActivity {

    private TextView tvNetworkStatus;
    private TextView tvNetworkType;
    private TextView tvWeatherInfo;
    private TextView tvCacheData;
    private Button btnCheckNetwork;
    private Button btnFetchWeather;
    private Button btnExportData;
    private Button btnImportData;
    private Button btnCacheData;
    private ProgressBar progressBar;

    private TodoDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("网络功能");
        }

        dbHelper = TodoDbHelper.getInstance(this);

        initViews();
        checkNetworkStatus();
        loadCachedData();
    }

    private void initViews() {
        tvNetworkStatus = findViewById(R.id.tv_network_status);
        tvNetworkType = findViewById(R.id.tv_network_type);
        tvWeatherInfo = findViewById(R.id.tv_weather_info);
        tvCacheData = findViewById(R.id.tv_cache_data);
        btnCheckNetwork = findViewById(R.id.btn_check_network);
        btnFetchWeather = findViewById(R.id.btn_fetch_weather);
        btnExportData = findViewById(R.id.btn_export_data);
        btnImportData = findViewById(R.id.btn_import_data);
        btnCacheData = findViewById(R.id.btn_cache_data);
        progressBar = findViewById(R.id.progress_bar);

        btnCheckNetwork.setOnClickListener(v -> checkNetworkStatus());
        btnFetchWeather.setOnClickListener(v -> fetchWeather());
        btnExportData.setOnClickListener(v -> exportData());
        btnImportData.setOnClickListener(v -> importData());
        btnCacheData.setOnClickListener(v -> cacheData());
    }

    /**
     * 检查网络状态
     */
    private void checkNetworkStatus() {
        boolean available = NetworkUtil.isNetworkAvailable(this);
        String type = NetworkUtil.getNetworkType(this);

        tvNetworkStatus.setText(available ? "网络状态: 已连接" : "网络状态: 未连接");
        tvNetworkType.setText("网络类型: " + type);

        if (!available) {
            Toast.makeText(this, "当前无网络，已切换到离线模式", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 获取天气信息（网络请求示例）
     */
    private void fetchWeather() {
        if (!NetworkUtil.isNetworkAvailable(this)) {
            Toast.makeText(this, "无网络连接，显示缓存数据", Toast.LENGTH_SHORT).show();
            showCachedWeather();
            return;
        }

        showLoading(true);
        NetworkUtil.getInstance().getWeather("Shenzhen", new NetworkUtil.NetworkCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    showLoading(false);
                    tvWeatherInfo.setText("深圳天气: " + response);
                    // 缓存天气数据
                    FileUtil.saveToInternal(NetworkActivity.this, "weather_cache.txt", response);
                });
            }

            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    tvWeatherInfo.setText("获取天气失败: " + error);
                    showCachedWeather();
                });
            }
        });
    }

    /**
     * 显示缓存的天气数据（线下保存功能）
     */
    private void showCachedWeather() {
        String cached = FileUtil.readFromInternal(this, "weather_cache.txt");
        if (!cached.isEmpty()) {
            tvWeatherInfo.setText("[缓存] " + cached);
        } else {
            tvWeatherInfo.setText("暂无天气数据");
        }
    }

    /**
     * 导出数据（文件持久化）
     */
    private void exportData() {
        List<TodoItem> todos = dbHelper.getAllTodos();
        boolean success = FileUtil.exportToJson(this, todos, "todo_export");
        if (success) {
            Toast.makeText(this, "数据已导出到: " + FileUtil.getExportPath(this), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "导出失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 导入数据
     */
    private void importData() {
        List<TodoItem> imported = FileUtil.importFromJson(this, "todo_export");
        if (!imported.isEmpty()) {
            for (TodoItem todo : imported) {
                dbHelper.insertTodo(todo);
            }
            Toast.makeText(this, "成功导入 " + imported.size() + " 条待办事项", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "没有找到导出文件", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 缓存数据到本地（线下保存功能示例）
     */
    private void cacheData() {
        List<TodoItem> todos = dbHelper.getAllTodos();
        boolean success = FileUtil.backupData(this, todos);
        if (success) {
            Toast.makeText(this, "数据已缓存到本地", Toast.LENGTH_SHORT).show();
            loadCachedData();
        } else {
            Toast.makeText(this, "缓存失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 加载已缓存的数据
     */
    private void loadCachedData() {
        String cached = FileUtil.readFromInternal(this, "todo_backup.json");
        if (!cached.isEmpty()) {
            try {
                JSONArray array = new JSONArray(cached);
                tvCacheData.setText("已缓存 " + array.length() + " 条待办事项数据");
            } catch (JSONException e) {
                tvCacheData.setText("缓存数据存在");
            }
        } else {
            tvCacheData.setText("暂无缓存数据");
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnFetchWeather.setEnabled(!show);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        NetworkUtil.getInstance().shutdown();
    }
}
