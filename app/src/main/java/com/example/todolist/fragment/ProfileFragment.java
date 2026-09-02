package com.example.todolist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.example.todolist.R;
import com.example.todolist.activity.FeedbackActivity;
import com.example.todolist.activity.LoginActivity;
import com.example.todolist.activity.PasswordLockActivity;
import com.example.todolist.activity.ReminderManageActivity;
import com.example.todolist.activity.SceneManageActivity;
import com.example.todolist.activity.SettingsActivity;
import com.example.todolist.activity.TodoStatsActivity;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.util.PreferenceUtil;

public class ProfileFragment extends Fragment {

    private TodoDbHelper dbHelper;
    private TextView tvUsername;
    private TextView tvVipStatus;
    private SwitchCompat switchPasswordLock;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = TodoDbHelper.getInstance(requireContext());

        // 获取用户信息视图
        tvUsername = view.findViewById(R.id.tv_username);
        tvVipStatus = view.findViewById(R.id.tv_vip_status);

        TextView tvHabitCount = view.findViewById(R.id.tv_habit_count);
        TextView tvTodoCount = view.findViewById(R.id.tv_todo_count);
        TextView tvFocusCount = view.findViewById(R.id.tv_focus_count);

        loadStats(tvHabitCount, tvTodoCount, tvFocusCount);
        updateUserInfo();

        LinearLayout itemDataBackup = view.findViewById(R.id.item_data_backup);
        LinearLayout itemPasswordLock = view.findViewById(R.id.item_password_lock);
        LinearLayout itemHabitScene = view.findViewById(R.id.item_habit_scene);
        LinearLayout itemDailyReminder = view.findViewById(R.id.item_daily_reminder);
        LinearLayout itemFeedback = view.findViewById(R.id.item_feedback);
        LinearLayout itemPermission = view.findViewById(R.id.item_permission);
        LinearLayout itemHelp = view.findViewById(R.id.item_help);
        LinearLayout itemSettings = view.findViewById(R.id.item_settings);

        // 获取密码锁Switch
        switchPasswordLock = itemPasswordLock.findViewById(R.id.switch_password_lock);
        if (switchPasswordLock == null) {
            // 如果布局中没有这个ID，需要添加
            switchPasswordLock = new SwitchCompat(requireContext());
        }

        // 同步密码锁状态
        updatePasswordLockStatus();

        itemDataBackup.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), TodoStatsActivity.class));
        });

        // 密码锁点击
        itemPasswordLock.setOnClickListener(v -> {
            PreferenceUtil prefs = PreferenceUtil.getInstance(requireContext());
            if (prefs.isPasswordLockEnabled()) {
                // 已启用，询问是否关闭
                new AlertDialog.Builder(requireContext())
                        .setTitle("密码锁已开启")
                        .setMessage("是否关闭密码锁？")
                        .setPositiveButton("关闭密码锁", (dialog, which) -> {
                            prefs.setPasswordLockEnabled(false);
                            updatePasswordLockStatus();
                            Toast.makeText(getContext(), "密码锁已关闭", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("修改密码", (dialog, which) -> {
                            Intent intent = new Intent(getContext(), PasswordLockActivity.class);
                            intent.putExtra(PasswordLockActivity.EXTRA_MODE, PasswordLockActivity.MODE_SET);
                            startActivity(intent);
                        })
                        .setNeutralButton("取消", (dialog, which) -> {
                            // 恢复开关状态
                            updatePasswordLockStatus();
                        })
                        .show();
            } else {
                // 未启用，设置密码
                if (prefs.hasAppPassword()) {
                    // 有密码但未启用，直接开启
                    prefs.setPasswordLockEnabled(true);
                    updatePasswordLockStatus();
                    Toast.makeText(getContext(), "密码锁已开启", Toast.LENGTH_SHORT).show();
                } else {
                    // 没有密码，去设置
                    Intent intent = new Intent(getContext(), PasswordLockActivity.class);
                    intent.putExtra(PasswordLockActivity.EXTRA_MODE, PasswordLockActivity.MODE_SET);
                    startActivity(intent);
                }
            }
        });

        itemHabitScene.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), SceneManageActivity.class));
        });

        itemDailyReminder.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), ReminderManageActivity.class));
        });

        itemFeedback.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), FeedbackActivity.class));
        });

        itemPermission.setOnClickListener(v -> {
            Toast.makeText(getContext(), "使用权限功能开发中", Toast.LENGTH_SHORT).show();
        });

        itemHelp.setOnClickListener(v -> {
            Toast.makeText(getContext(), "帮助功能开发中", Toast.LENGTH_SHORT).show();
        });

        itemSettings.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), SettingsActivity.class));
        });

        // 用户信息区域点击
        View userInfoArea = view.findViewById(R.id.user_info_area);
        if (userInfoArea != null) {
            userInfoArea.setOnClickListener(v -> {
                PreferenceUtil prefs = PreferenceUtil.getInstance(requireContext());
                if (!prefs.isLoggedIn()) {
                    Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(getContext(), LoginActivity.class));
                }
            });
        }
    }

    /**
     * 更新密码锁开关状态
     */
    private void updatePasswordLockStatus() {
        PreferenceUtil prefs = PreferenceUtil.getInstance(requireContext());
        boolean enabled = prefs.isPasswordLockEnabled();

        // 更新Switch状态
        if (switchPasswordLock != null) {
            switchPasswordLock.setChecked(enabled);
        }

        // 如果没有设置密码，显示"未设置"
        if (!prefs.hasAppPassword()) {
            // 可以在这里更新文本显示
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次返回页面时刷新密码锁状态
        updatePasswordLockStatus();

        View view = getView();
        if (view != null) {
            TextView tvHabitCount = view.findViewById(R.id.tv_habit_count);
            TextView tvTodoCount = view.findViewById(R.id.tv_todo_count);
            TextView tvFocusCount = view.findViewById(R.id.tv_focus_count);
            loadStats(tvHabitCount, tvTodoCount, tvFocusCount);
            updateUserInfo();
        }
    }

    private void updateUserInfo() {
        PreferenceUtil prefs = PreferenceUtil.getInstance(requireContext());
        String username = prefs.getCurrentUser();

        if (tvUsername != null) {
            if (username != null && !username.isEmpty()) {
                tvUsername.setText(username);
            } else {
                tvUsername.setText("未登录");
            }
        }

        if (tvVipStatus != null) {
            tvVipStatus.setText("您还未开通VIP会员");
        }
    }

    private void loadStats(TextView tvHabitCount, TextView tvTodoCount, TextView tvFocusCount) {
        new Thread(() -> {
            int totalTodos = dbHelper.getTotalCount();
            requireActivity().runOnUiThread(() -> {
                tvTodoCount.setText(String.valueOf(totalTodos));
                tvHabitCount.setText("3");
                tvFocusCount.setText("1");
            });
        }).start();
    }
}