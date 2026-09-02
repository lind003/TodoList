package com.example.todolist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;
import com.example.todolist.util.PreferenceUtil;

public class PasswordLockActivity extends AppCompatActivity {

    private TextView tvPassword;
    private StringBuilder inputPassword = new StringBuilder();
    private String correctPassword;
    private boolean isSettingPassword = false;
    private boolean isConfirmingPassword = false;
    private String tempPassword;

    public static final String EXTRA_MODE = "mode";
    public static final String MODE_VERIFY = "verify";
    public static final String MODE_SET = "set";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_lock);

        tvPassword = findViewById(R.id.tv_password);

        String mode = getIntent().getStringExtra(EXTRA_MODE);
        if (MODE_SET.equals(mode)) {
            isSettingPassword = true;
            tvPassword.setHint("设置新密码");
        } else {
            correctPassword = PreferenceUtil.getInstance(this).getAppPassword();
            if (correctPassword == null || correctPassword.isEmpty()) {
                // 没有设置密码，直接进入
                finish();
                return;
            }
            tvPassword.setHint("请输入密码");
        }

        setupNumberButtons();
    }

    private void setupNumberButtons() {
        int[] buttonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        };

        for (int i = 0; i < buttonIds.length; i++) {
            final int number = i;
            findViewById(buttonIds[i]).setOnClickListener(v -> onNumberClick(number));
        }

        findViewById(R.id.btn_delete).setOnClickListener(v -> onDeleteClick());
        findViewById(R.id.btn_confirm).setOnClickListener(v -> onConfirmClick());
    }

    private void onNumberClick(int number) {
        if (inputPassword.length() < 6) {
            inputPassword.append(number);
            updatePasswordDisplay();
        }
    }

    private void onDeleteClick() {
        if (inputPassword.length() > 0) {
            inputPassword.deleteCharAt(inputPassword.length() - 1);
            updatePasswordDisplay();
        }
    }

    private void updatePasswordDisplay() {
        StringBuilder display = new StringBuilder();
        for (int i = 0; i < inputPassword.length(); i++) {
            display.append("● ");
        }
        tvPassword.setText(display.toString());
    }

    private void onConfirmClick() {
        String password = inputPassword.toString();

        if (isSettingPassword) {
            if (!isConfirmingPassword) {
                // 第一次输入
                if (password.length() < 4) {
                    Toast.makeText(this, "密码至少4位", Toast.LENGTH_SHORT).show();
                    return;
                }
                tempPassword = password;
                isConfirmingPassword = true;
                inputPassword.setLength(0);
                tvPassword.setText("");
                tvPassword.setHint("请再次输入确认");
                Toast.makeText(this, "请再次输入确认密码", Toast.LENGTH_SHORT).show();
            } else {
                // 确认密码
                if (password.equals(tempPassword)) {
                    PreferenceUtil.getInstance(this).setAppPassword(password);
                    PreferenceUtil.getInstance(this).setPasswordLockEnabled(true); // 启用密码锁
                    Toast.makeText(this, "密码设置成功！", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "两次密码不一致，请重新设置", Toast.LENGTH_SHORT).show();
                    isConfirmingPassword = false;
                    tempPassword = null;
                    inputPassword.setLength(0);
                    tvPassword.setText("");
                    tvPassword.setHint("设置新密码");
                }
            }
        } else {
            // 验证密码
            if (password.equals(correctPassword)) {
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "密码错误", Toast.LENGTH_SHORT).show();
                inputPassword.setLength(0);
                tvPassword.setText("");
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (!isSettingPassword) {
            // 验证模式下，返回键退出APP
            finishAffinity();
        } else {
            super.onBackPressed();
        }
    }
}