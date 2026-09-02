package com.example.todolist.activity;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.adapter.MessageAdapter;
import com.example.todolist.ai.XingHuoAI;
import com.example.todolist.model.Message;

/**
 * 聊天Activity
 * 使用碎片(Fragment)方式实现的简单聊天功能
 * 接入讯飞星火大模型，实现真正的智能对话
 */
public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText etMessage;
    private Button btnSend;
    private ProgressBar progressBar;
    private MessageAdapter adapter;
    private XingHuoAI ai;
    private boolean isAiMode = true;
    private String currentUser = "用户A";
    private String otherUser = "用户B";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // 设置 Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 返回按钮点击
        toolbar.setNavigationOnClickListener(v -> finish());


        initViews();
        setupRecyclerView();
        setupListeners();

        // 初始化AI
        ai = new XingHuoAI();

        // 添加欢迎消息
        addMessage("你好！我是你的AI待办助手。\n点击右上角菜单可切换到用户聊天模式。",
                Message.TYPE_RECEIVED, "AI助手");
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recycler_chat);
        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        progressBar = findViewById(R.id.progress_bar);
        if (progressBar == null) {
            progressBar = new ProgressBar(this);
            progressBar.setVisibility(View.GONE);
        }
    }


    private void setupRecyclerView() {
        adapter = new MessageAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String content = etMessage.getText().toString().trim();
        if (content.isEmpty()) return;

        addMessage(content, Message.TYPE_SENT, currentUser);
        etMessage.setText("");

        if (isAiMode) {
            showLoading(true);
            ai.chat(content, new XingHuoAI.AICallback() {
                @Override
                public void onSuccess(String reply) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        addMessage(reply, Message.TYPE_RECEIVED, "AI助手");
                    });
                }
                @Override
                public void onFailure(String error) {
                    runOnUiThread(() -> {
                        showLoading(false);
                        addMessage("AI服务暂时不可用: " + error, Message.TYPE_RECEIVED, "系统");
                    });
                }
            });
        } else {
            showLoading(true);
            recyclerView.postDelayed(() -> {
                runOnUiThread(() -> {
                    showLoading(false);
                    String reply = simulateUserReply(content);
                    addMessage(reply, Message.TYPE_RECEIVED, otherUser);
                });
            }, 1500);
        }
    }
    private String simulateUserReply(String content) {
        String msg = content.toLowerCase();
        if (msg.contains("你好") || msg.contains("嗨")) {
            return "你好呀！我是" + otherUser + "，有什么可以聊的？";
        } else if (msg.contains("待办") || msg.contains("任务")) {
            return "我今天也有几个待办要完成，一起加油！你习惯用什么方式管理待办？";
        } else if (msg.contains("时间") || msg.contains("几点")) {
            return "现在挺晚了，记得早点休息，待办明天再做也行。";
        } else if (msg.contains("谢谢")) {
            return "不客气！有需要随时找我。";
        } else if (msg.contains("习惯")) {
            return "我最近在培养早起习惯，用番茄钟效果还不错。你也试试？";
        } else {
            return "收到！\"" + content + "\" 记下了。你最近待办多吗？";
        }
    }

    /**
     * 添加用户消息到列表
     */
    private void addMessage(String content, int type, String sender) {
        adapter.addMessage(new Message(content, type, sender));
        scrollToBottom();
    }



    private void scrollToBottom() {
        recyclerView.post(() -> {
            if (adapter.getItemCount() > 0) {
                recyclerView.smoothScrollToPosition(adapter.getItemCount() - 1);
            }
        });
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        btnSend.setEnabled(!show);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.chat_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_switch_mode) {
            toggleMode();
            return true;
        } else if (id == R.id.action_switch_user) {
            switchUser();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void toggleMode() {
        isAiMode = !isAiMode;
        adapter.clear();

        if (isAiMode) {
            getSupportActionBar().setTitle("AI智能助手");
            addMessage("已切换到AI模式。我是你的智能待办助手！", Message.TYPE_RECEIVED, "AI助手");
        } else {
            getSupportActionBar().setTitle("用户聊天（模拟）");
            addMessage("已切换到用户聊天模式。\n当前你是【" + currentUser + "】，对方是【" + otherUser + "】",
                    Message.TYPE_RECEIVED, "系统");
        }
    }

    private void switchUser() {
        String temp = currentUser;
        currentUser = otherUser;
        otherUser = temp;
        Toast.makeText(this, "已切换为：" + currentUser, Toast.LENGTH_SHORT).show();

        if (!isAiMode) {
            addMessage("【" + currentUser + "】进入聊天室", Message.TYPE_RECEIVED, "系统");
        }
    }
}
