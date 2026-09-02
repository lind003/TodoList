package com.example.todolist.receiver;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import com.example.todolist.activity.LoginActivity;
import com.example.todolist.util.ActivityCollector;
import com.example.todolist.util.PreferenceUtil;

public class ForceOfflineReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        PreferenceUtil.getInstance(context).clearUser();

        new Handler(Looper.getMainLooper()).post(() -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("强制下线通知");
            builder.setMessage("您的账号已被强制下线，请重新登录。");
            builder.setCancelable(false);
            builder.setPositiveButton("确定", (DialogInterface dialog, int which) -> {
                ActivityCollector.finishAll();
                Intent loginIntent = new Intent(context, LoginActivity.class);
                loginIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                context.startActivity(loginIntent);
            });

            AlertDialog dialog = builder.create();
            dialog.show();
        });
    }
}