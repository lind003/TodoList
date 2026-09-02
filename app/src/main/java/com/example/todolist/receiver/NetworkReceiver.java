package com.example.todolist.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import android.widget.Toast;

import com.example.todolist.util.NetworkUtil;

/**
 * 网络状态广播接收器
 * 监听网络变化，当网络状态改变时进行相应处理
 * 展示广播机制的应用
 */
public class NetworkReceiver extends BroadcastReceiver {

    private static final String TAG = "NetworkReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.getAction())) {
            boolean isConnected = NetworkUtil.isNetworkAvailable(context);
            String type = NetworkUtil.getNetworkType(context);

            Log.d(TAG, "网络状态变化 - 是否连接: " + isConnected + ", 类型: " + type);

            if (isConnected) {
                Toast.makeText(context, "网络已连接 (" + type + ")", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "网络已断开，进入离线模式", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
