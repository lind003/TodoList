package com.example.todolist.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.adapter.MessageAdapter;
import com.example.todolist.model.Message;

/**
 * 聊天Fragment
 * 使用碎片(Fragment)实现的简单聊天功能
 * 这是主界面中通过Tab切换的聊天界面
 */
public class ChatFragment extends Fragment {

    private RecyclerView recyclerView;
    private EditText etMessage;
    private Button btnSend;
    private MessageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_chat);
        etMessage = view.findViewById(R.id.et_message);
        btnSend = view.findViewById(R.id.btn_send);

        setupRecyclerView();
        setupListeners();

        // 添加欢迎消息
        adapter.addMessage(new Message("你好！我是你的待办助手，有什么可以帮你的吗？",
                Message.TYPE_RECEIVED, "助手"));
    }

    private void setupRecyclerView() {
        adapter = new MessageAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String content = etMessage.getText().toString().trim();
        if (content.isEmpty()) {
            return;
        }

        // 发送用户消息
        adapter.addMessage(new Message(content, Message.TYPE_SENT, "我"));
        etMessage.setText("");
        recyclerView.scrollToPosition(adapter.getItemCount() - 1);

        // 模拟自动回复
        recyclerView.postDelayed(() -> {
            String reply = generateReply(content);
            adapter.addMessage(new Message(reply, Message.TYPE_RECEIVED, "助手"));
            recyclerView.scrollToPosition(adapter.getItemCount() - 1);
        }, 800);
    }

    /**
     * 根据用户输入生成简单回复
     */
    private String generateReply(String userMessage) {
        String msg = userMessage.toLowerCase();
        if (msg.contains("待办") || msg.contains("任务")) {
            return "你可以在待办标签页中添加和管理你的任务。点击右下角的+按钮即可添加新待办！";
        } else if (msg.contains("完成") || msg.contains("做完")) {
            return "完成任务后，点击复选框即可标记为已完成，你可以在已完成标签页中查看。";
        } else if (msg.contains("删除")) {
            return "长按任意待办事项即可弹出删除选项。";
        } else if (msg.contains("位置") || msg.contains("定位")) {
            return "打开侧边栏，选择定位服务即可获取你的当前位置信息。";
        } else if (msg.contains("天气")) {
            return "在网络功能页面可以查看实时天气信息哦！";
        } else if (msg.contains("你好") || msg.contains("嗨")) {
            return "你好呀！我是你的智能助手，有什么问题都可以问我~";
        } else if (msg.contains("谢谢")) {
            return "不客气！有需要随时找我。";
        } else {
            return "收到！如果你有任何关于待办事项的问题，我都可以帮你解答。";
        }
    }
}
