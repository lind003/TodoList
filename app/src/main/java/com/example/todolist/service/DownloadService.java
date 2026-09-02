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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 后台下载服务
 * 演示数据后台下载功能
 * 使用前台服务展示下载进度
 */
public class DownloadService extends Service {

    private static final String TAG = "DownloadService";
    public static final String EXTRA_DOWNLOAD_URL = "download_url";
    public static final String EXTRA_FILE_NAME = "file_name";

    private NotificationManager notificationManager;
    private int notificationId = 2;

    @Override
    public void onCreate() {
        super.onCreate();
        notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String downloadUrl = intent.getStringExtra(EXTRA_DOWNLOAD_URL);
        String fileName = intent.getStringExtra(EXTRA_FILE_NAME);

        if (downloadUrl == null) {
            downloadUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf";
        }
        if (fileName == null) {
            fileName = "sample_download.pdf";
        }

        // 启动前台服务
        startForeground(notificationId, createProgressNotification(0, fileName));

        // 在后台线程执行下载
        final String url = downloadUrl;
        final String name = fileName;
        new Thread(() -> startDownload(url, name)).start();

        return START_NOT_STICKY;
    }

    /**
     * 开始下载
     */
    private void startDownload(String downloadUrl, String fileName) {
        HttpURLConnection connection = null;
        InputStream inputStream = null;
        FileOutputStream outputStream = null;

        try {
            File outputDir = getExternalFilesDir("downloads");
            if (outputDir == null) {
                outputDir = getFilesDir();
            }
            File outputFile = new File(outputDir, fileName);

            URL url = new URL(downloadUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int fileLength = connection.getContentLength();
            inputStream = connection.getInputStream();
            outputStream = new FileOutputStream(outputFile);

            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalBytesRead = 0;
            int lastProgress = 0;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                totalBytesRead += bytesRead;

                // 更新进度
                if (fileLength > 0) {
                    int progress = (int) (totalBytesRead * 100 / fileLength);
                    if (progress - lastProgress >= 5) {
                        lastProgress = progress;
                        updateProgress(progress, fileName);
                    }
                }
            }

            outputStream.flush();
            Log.d(TAG, "下载完成: " + outputFile.getAbsolutePath());
            showCompleteNotification(fileName, outputFile.getAbsolutePath());

        } catch (IOException e) {
            Log.e(TAG, "下载失败: " + e.getMessage());
            showErrorNotification(fileName);
        } finally {
            try {
                if (inputStream != null) inputStream.close();
                if (outputStream != null) outputStream.close();
                if (connection != null) connection.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
            }
            stopForeground(true);
            stopSelf();
        }
    }

    /**
     * 创建进度通知
     */
    private Notification createProgressNotification(int progress, String fileName) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, MainApplication.CHANNEL_DOWNLOAD)
                .setContentTitle("正在下载")
                .setContentText(fileName)
                .setSmallIcon(R.drawable.ic_download)
                .setProgress(100, progress, false)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    /**
     * 更新进度
     */
    private void updateProgress(int progress, String fileName) {
        Notification notification = createProgressNotification(progress, fileName);
        notificationManager.notify(notificationId, notification);
    }

    /**
     * 下载完成通知
     */
    private void showCompleteNotification(String fileName, String filePath) {
        Notification notification = new NotificationCompat.Builder(this, MainApplication.CHANNEL_DOWNLOAD)
                .setContentTitle("下载完成")
                .setContentText(fileName + " 已下载到 " + filePath)
                .setSmallIcon(R.drawable.ic_done)
                .setAutoCancel(true)
                .build();
        notificationManager.notify(notificationId + 1, notification);
    }

    /**
     * 下载失败通知
     */
    private void showErrorNotification(String fileName) {
        Notification notification = new NotificationCompat.Builder(this, MainApplication.CHANNEL_DOWNLOAD)
                .setContentTitle("下载失败")
                .setContentText(fileName + " 下载过程中出现错误")
                .setSmallIcon(R.drawable.ic_notification)
                .setAutoCancel(true)
                .build();
        notificationManager.notify(notificationId + 2, notification);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
