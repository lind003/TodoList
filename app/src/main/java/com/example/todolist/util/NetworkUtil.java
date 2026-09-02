package com.example.todolist.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * 网络工具类
 * 网络技术应用：HTTP请求、网络状态检测
 * 使用OkHttp和原生HttpURLConnection两种实现方式
 */
public class NetworkUtil {

    private static final String TAG = "NetworkUtil";
    private static NetworkUtil instance;
    private OkHttpClient client;
    private ExecutorService executor;
    private Handler mainHandler;

    public interface NetworkCallback {
        void onSuccess(String response);
        void onFailure(String error);
    }

    private NetworkUtil() {
        client = new OkHttpClient();
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized NetworkUtil getInstance() {
        if (instance == null) {
            instance = new NetworkUtil();
        }
        return instance;
    }

    /**
     * 使用OkHttp发送GET请求
     */
    public void get(String url, NetworkCallback callback) {
        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> callback.onFailure(e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    final String result = response.body().string();
                    mainHandler.post(() -> callback.onSuccess(result));
                } else {
                    mainHandler.post(() -> callback.onFailure("HTTP " + response.code()));
                }
            }
        });
    }

    /**
     * 使用HttpURLConnection发送GET请求（原生方式）
     */
    public void getWithURLConnection(String urlStr, NetworkCallback callback) {
        executor.execute(() -> {
            HttpURLConnection connection = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(urlStr);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                InputStream inputStream = connection.getInputStream();
                reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                final String result = response.toString();
                mainHandler.post(() -> callback.onSuccess(result));

            } catch (Exception e) {
                final String error = e.getMessage();
                mainHandler.post(() -> callback.onFailure(error));
            } finally {
                if (reader != null) {
                    try { reader.close(); } catch (IOException e) { /* ignore */ }
                }
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    /**
     * 获取天气信息（示例API）
     */
    public void getWeather(String city, NetworkCallback callback) {
        // 使用免费的天气API
        String url = "https://wttr.in/" + city + "?format=%C+%t+%h";
        getWithURLConnection(url, callback);
    }

    /**
     * 检查网络是否可用
     */
    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }

    /**
     * 获取网络类型
     */
    public static String getNetworkType(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo info = cm.getActiveNetworkInfo();
            if (info != null && info.isConnected()) {
                int type = info.getType();
                if (type == ConnectivityManager.TYPE_WIFI) {
                    return "WiFi";
                } else if (type == ConnectivityManager.TYPE_MOBILE) {
                    return "移动数据";
                }
            }
        }
        return "无网络";
    }

    /**
     * 关闭线程池
     */
    public void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
    /**
     * 位置服务
     */
    public void getAddressFromCoordinates(double lat, double lng, NetworkCallback callback) {
        // BigDataCloud 免费反向地理编码 API
        String url = "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude="
                + lat + "&longitude=" + lng + "&localityLanguage=zh";
        getWithURLConnection(url, callback);
    }
}
