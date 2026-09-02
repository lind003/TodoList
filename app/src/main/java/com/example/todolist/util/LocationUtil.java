package com.example.todolist.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.ActivityCompat;

/**
 * 定位工具类
 * 基于位置的服务：获取用户当前位置
 * 使用Android原生LocationManager
 */
public class LocationUtil {

    private static final String TAG = "LocationUtil";
    private static final long MIN_TIME_MS = 5000;
    private static final float MIN_DISTANCE_M = 10;

    private Context context;
    private LocationManager locationManager;
    private LocationCallback callback;

    public interface LocationCallback {
        void onLocationResult(double latitude, double longitude, String address);
        void onLocationError(String error);
    }

    public LocationUtil(Context context) {
        this.context = context.getApplicationContext();
        this.locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    /**
     * 开始获取位置
     */
    public void startLocation(LocationCallback callback) {
        this.callback = callback;

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            if (callback != null) {
                callback.onLocationError("缺少定位权限");
            }
            return;
        }

        // 先获取最后已知位置
        Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (lastLocation == null) {
            lastLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }
        if (lastLocation != null && callback != null) {
            callback.onLocationResult(lastLocation.getLatitude(), lastLocation.getLongitude(),
                    "最后已知位置");
        }

        // 请求实时位置更新
        try {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    MIN_TIME_MS,
                    MIN_DISTANCE_M,
                    locationListener,
                    Looper.getMainLooper()
            );
        } catch (Exception e) {
            Log.e(TAG, "GPS定位失败，尝试网络定位: " + e.getMessage());
            try {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        MIN_TIME_MS,
                        MIN_DISTANCE_M,
                        locationListener,
                        Looper.getMainLooper()
                );
            } catch (Exception e2) {
                if (callback != null) {
                    callback.onLocationError("定位失败: " + e2.getMessage());
                }
            }
        }
    }

    /**
     * 停止定位
     */
    public void stopLocation() {
        locationManager.removeUpdates(locationListener);
    }

    private LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            if (callback != null) {
                callback.onLocationResult(location.getLatitude(), location.getLongitude(),
                        "纬度: " + String.format("%.4f", location.getLatitude())
                                + ", 经度: " + String.format("%.4f", location.getLongitude()));
            }
        }

        @Override
        public void onProviderEnabled(String provider) {
            Log.d(TAG, "定位提供者已启用: " + provider);
        }

        @Override
        public void onProviderDisabled(String provider) {
            if (callback != null) {
                callback.onLocationError("定位服务已关闭");
            }
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {}
    };

    /**
     * 检查定位权限
     */
    public static boolean checkPermission(Context context) {
        return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }
}
