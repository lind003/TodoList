package com.example.todolist;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

/**
 * 自定义Application类
 * 用于全局初始化和通知渠道创建
 */
public class MainApplication extends Application {

    public static final String CHANNEL_REMINDER = "todo_reminder_channel";
    public static final String CHANNEL_DOWNLOAD = "download_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannels();
    }

    /**
     * 创建通知渠道（Android 8.0+需要）
     */
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 提醒通知渠道
            NotificationChannel reminderChannel = new NotificationChannel(
                    CHANNEL_REMINDER,
                    "待办提醒",
                    NotificationManager.IMPORTANCE_HIGH
            );
            reminderChannel.setDescription("待办事项的到期提醒通知");

            // 下载通知渠道
            NotificationChannel downloadChannel = new NotificationChannel(
                    CHANNEL_DOWNLOAD,
                    "下载通知",
                    NotificationManager.IMPORTANCE_LOW
            );
            downloadChannel.setDescription("后台下载进度通知");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(reminderChannel);
                manager.createNotificationChannel(downloadChannel);
            }
        }
    }
}
