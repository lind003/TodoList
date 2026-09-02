package com.example.todolist.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.R;

import java.util.ArrayList;
import java.util.List;

public class SceneManageActivity extends AppCompatActivity {

    private EditText etSceneName;
    private LinearLayout llSceneList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scene_manage);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("情景管理");
        }

        etSceneName = findViewById(R.id.et_scene_name);
        llSceneList = findViewById(R.id.ll_scene_list);
        ImageButton btnAdd = findViewById(R.id.btn_add_scene);

        btnAdd.setOnClickListener(v -> addScene());

        // 加载默认情景
        loadDefaultScenes();
    }

    private void loadDefaultScenes() {
        String[] scenes = {"早上", "上午", "中午", "下午", "晚上"};
        for (String scene : scenes) {
            addSceneItem(scene, 0);
        }
    }

    private void addScene() {
        String name = etSceneName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "请输入情景名称", Toast.LENGTH_SHORT).show();
            return;
        }
        addSceneItem(name, 0);
        etSceneName.setText("");
        Toast.makeText(this, "情景添加成功", Toast.LENGTH_SHORT).show();
    }

    private void addSceneItem(String name, int count) {
        View itemView = getLayoutInflater().inflate(R.layout.item_scene, llSceneList, false);

        TextView tvName = itemView.findViewById(R.id.tv_scene_name);
        TextView tvCount = itemView.findViewById(R.id.tv_scene_count);
        ImageButton btnMore = itemView.findViewById(R.id.btn_more);

        tvName.setText(name);
        tvCount.setText(count + "个习惯");

        btnMore.setOnClickListener(v -> {
            Toast.makeText(this, "更多选项: " + name, Toast.LENGTH_SHORT).show();
        });

        llSceneList.addView(itemView);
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