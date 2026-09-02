package com.example.todolist.service;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.todolist.MainApplication;
import com.example.todolist.R;
import com.example.todolist.activity.MainActivity;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.TodoItem;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 待办提醒服务
 * 后台服务：定期检查待办事项的到期时间，发送通知提醒
 */
public class TodoReminderService extends Service {

    private static final String TAG = "TodoReminderService";
    private static final long CHECK_INTERVAL_MS = 60000; // 每分钟检查一次

    private Timer timer;
    private TodoDbHelper dbHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        dbHelper = TodoDbHelper.getInstance(this);
        Log.d(TAG, "提醒服务已创建");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "提醒服务已启动");

        // 启动前台服务通知
        startForeground(1, createServiceNotification());

        // 启动定时器检查到期事项
        startReminderCheck();

        return START_STICKY;
    }

    /**
     * 创建前台服务通知
     */
    private Notification createServiceNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, MainApplication.CHANNEL_REMINDER)
                .setContentTitle("待办提醒服务")
                .setContentText("正在后台运行，监控待办事项到期时间")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(pendingIntent)
                .build();
    }

    /**
     * 启动定时检查
     */
    private void startReminderCheck() {
        if (timer != null) {
            timer.cancel();
        }

        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkAndNotify();
            }
        }, 0, CHECK_INTERVAL_MS);
    }

    /**
     * 检查待办事项并发送通知
     */
    private void checkAndNotify() {
        long currentTime = System.currentTimeMillis();
        List<TodoItem> todos = dbHelper.getUncompletedTodos();

        for (TodoItem todo : todos) {
            if (todo.isHasReminder() && todo.getReminderTime() > 0) {
                // 检查是否接近到期时间（5分钟内）
                long timeDiff = todo.getReminderTime() - currentTime;
                if (timeDiff > 0 && timeDiff <= 300000) {
                    sendReminderNotification(todo);
                }
            }
        }
    }

    /**
     * 发送提醒通知
     */
    private void sendReminderNotification(TodoItem todo) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("todo_id", todo.getId());
        PendingIntent pendingIntent = PendingIntent.getActivity(this,
                todo.getId().hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, MainApplication.CHANNEL_REMINDER)
                .setContentTitle("待办事项提醒")
                .setContentText(todo.getTitle())
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("待办: " + todo.getTitle() + "\n" + todo.getDescription()))
                .setSmallIcon(R.drawable.ic_notification)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();

        manager.notify(todo.getId().hashCode(), notification);
        Log.d(TAG, "已发送提醒通知: " + todo.getTitle());
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        Log.d(TAG, "提醒服务已停止");
    }
}
