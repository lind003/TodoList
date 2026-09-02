package com.example.todolist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.util.PreferenceUtil;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private TodoDbHelper dbHelper;
    private PreferenceUtil prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查密码锁是否启用
        prefs = PreferenceUtil.getInstance(this);
        if (prefs.isPasswordLockEnabled() && prefs.hasAppPassword()) {
            Intent lockIntent = new Intent(this, PasswordLockActivity.class);
            lockIntent.putExtra(PasswordLockActivity.EXTRA_MODE, PasswordLockActivity.MODE_VERIFY);
            startActivityForResult(lockIntent, 100);
            // 注意：这里不 return，让 Activity 继续创建但先不设置 ContentView
            // 等 onActivityResult 回调后再设置
            return;
        }

        // 没有密码锁，正常流程
        initNormalFlow();
    }

    /**
     * 正常登录流程（无密码锁或密码锁验证通过后调用）
     */
    private void initNormalFlow() {
        if (prefs.isLoggedIn()) {
            startMainActivity();
            return;
        }

        setContentView(R.layout.activity_login);
        dbHelper = TodoDbHelper.getInstance(this);
        initViews();
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvRegister = findViewById(R.id.tv_register);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty()) {
            etUsername.setError("请输入用户名");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("请输入密码");
            return;
        }

        if (dbHelper.validateLogin(username, password)) {
            prefs.setLoggedIn(true);
            prefs.setCurrentUser(username);
            Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show();
            startMainActivity();
        } else {
            Toast.makeText(this, "用户名或密码错误", Toast.LENGTH_SHORT).show();
        }
    }

    private void startMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            if (resultCode == RESULT_OK) {
                // 密码验证通过，继续正常流程
                initNormalFlow();
            } else {
                // 密码验证失败，退出APP
                finish();
            }
        }
    }
}