package com.example.todolist.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;

public class PrivacyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("隐私政策");
        }

        TextView tvPrivacy = findViewById(R.id.tv_privacy);
        tvPrivacy.setText(getPrivacyText());
    }

    private String getPrivacyText() {
        return "隐私政策\n\n" +
                "1. 信息收集\n" +
                "我们仅收集您在使用应用过程中主动提供的信息，包括习惯记录、待办事项等。\n\n" +
                "2. 信息使用\n" +
                "您的数据仅用于提供应用服务，不会用于其他商业用途。\n\n" +
                "3. 数据安全\n" +
                "我们采用加密技术保护您的数据安全。\n\n" +
                "4. 用户权利\n" +
                "您有权随时删除您的账户和数据。\n\n" +
                "5. 联系我们\n" +
                "如有任何问题，请通过问题反馈功能联系我们。";
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}