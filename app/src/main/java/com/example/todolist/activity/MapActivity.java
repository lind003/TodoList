package com.example.todolist.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.todolist.R;
import com.example.todolist.util.LocationUtil;
import com.example.todolist.util.NetworkUtil;

import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private TextView tvLocation;
    private TextView tvLatitude;
    private TextView tvLongitude;
    private TextView tvAddress;
    private Button btnGetLocation;
    private Button btnStopLocation;

    private LocationUtil locationUtil;
    private ExecutorService executor; // 线程池
    private Handler mainHandler;      // 主线程Handler

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("定位服务");
        }

        // 初始化线程池和Handler
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
        locationUtil = new LocationUtil(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tvLocation = findViewById(R.id.tv_location);
        tvLatitude = findViewById(R.id.tv_latitude);
        tvLongitude = findViewById(R.id.tv_longitude);
        tvAddress = findViewById(R.id.tv_address);
        btnGetLocation = findViewById(R.id.btn_get_location);
        btnStopLocation = findViewById(R.id.btn_stop_location);
    }

    private void setupListeners() {
        btnGetLocation.setOnClickListener(v -> checkAndGetLocation());
        btnStopLocation.setOnClickListener(v -> stopLocation());
    }

    private void checkAndGetLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            startLocation();
        }
    }

    private void startLocation() {
        tvLocation.setText("正在定位...");
        btnGetLocation.setEnabled(false);
        tvAddress.setText(""); // 清空旧地址

        locationUtil.startLocation(new LocationUtil.LocationCallback() {
            @Override
            public void onLocationResult(double latitude, double longitude, String address) {
                runOnUiThread(() -> {
                    tvLatitude.setText(String.format("纬度: %.6f", latitude));
                    tvLongitude.setText(String.format("经度: %.6f", longitude));
                    tvLocation.setText("定位成功");

                    // 启动反向地理编码（异步）
                    getAddressFromLocationAsync(latitude, longitude);
                });
            }

            @Override
            public void onLocationError(String error) {
                runOnUiThread(() -> {
                    tvLocation.setText("定位失败: " + error);
                    btnGetLocation.setEnabled(true);
                });
            }
        });
    }

    /**
     * 通过经纬度获取地址（已添加反向地理编码），在后台线程执行Geocoder
     */
    private void getAddressFromLocationAsync(double latitude, double longitude) {
        tvAddress.setText("正在解析地址...");

        // 先尝试免费的 BigDataCloud API
        NetworkUtil.getInstance().getAddressFromCoordinates(latitude, longitude,
                new NetworkUtil.NetworkCallback() {
                    @Override
                    public void onSuccess(String response) {
                        // 解析 JSON 结果
                        try {
                            JSONObject json = new JSONObject(response);
                            StringBuilder address = new StringBuilder();

                            // 提取地址信息
                            String locality = json.optString("locality", "");
                            String city = json.optString("city", "");
                            String country = json.optString("countryName", "");

                            if (!locality.isEmpty()) address.append("地区：").append(locality).append("\n");
                            if (!city.isEmpty()) address.append("城市：").append(city).append("\n");
                            if (!country.isEmpty()) address.append("国家：").append(country).append("\n");

                            if (address.length() == 0) {
                                address.append("地址信息：").append(json.optString("plusCode", "未知"));
                            }

                            final String result = address.toString();
                            mainHandler.post(() -> {
                                tvAddress.setText(result);
                                btnGetLocation.setEnabled(true);
                            });

                        } catch (Exception e) {
                            // 解析失败，降级显示坐标
                            showCoordinatesFallback(latitude, longitude);
                        }
                    }

                    @Override
                    public void onFailure(String error) {
                        // API 失败，降级显示坐标
                        showCoordinatesFallback(latitude, longitude);
                    }
                });
    }
    // 降级显示：只显示经纬度
    private void showCoordinatesFallback(double latitude, double longitude) {
        mainHandler.post(() -> {
            tvAddress.setText("网络地址解析失败（模拟器常见）\n\n"
                    + "坐标信息：\n"
                    + "纬度: " + String.format("%.6f", latitude) + "\n"
                    + "经度: " + String.format("%.6f", longitude) + "\n\n"
                    + "提示：真机测试时通常可正常解析地址");
            btnGetLocation.setEnabled(true);
        });
    }
    private void stopLocation() {
        locationUtil.stopLocation();
        tvLocation.setText("定位已停止");
        tvAddress.setText("");
        btnGetLocation.setEnabled(true);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocation();
            } else {
                Toast.makeText(this, "需要定位权限才能使用此功能", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        locationUtil.stopLocation();
        // 关闭线程池
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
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