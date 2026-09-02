package com.example.todolist.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.todolist.service.TodoReminderService;

/**
 * 开机启动接收器
 * 设备重启后自动启动待办提醒服务
 * 展示广播机制在系统事件监听中的应用
 */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Log.d(TAG, "设备已重启，启动待办提醒服务");
            Intent serviceIntent = new Intent(context, TodoReminderService.class);
            context.startService(serviceIntent);
        }
    }
}
