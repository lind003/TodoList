package com.example.todolist.model;

import java.io.Serializable;

/**
 * 聊天消息数据模型类
 * 用于碎片聊天功能
 */
public class Message implements Serializable {

    public static final int TYPE_SENT = 1;
    public static final int TYPE_RECEIVED = 2;

    private String id;
    private String content;
    private int type;
    private long timestamp;
    private String sender;

    public Message(String content, int type, String sender) {
        this.content = content;
        this.type = type;
        this.sender = sender;
        this.timestamp = System.currentTimeMillis();
        this.id = String.valueOf(timestamp);
    }

    // ===== Getters and Setters =====

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }


    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public boolean isSent() {
        return type == TYPE_SENT;
    }
}
