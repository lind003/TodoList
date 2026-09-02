package com.example.todolist.model;

import java.io.Serializable;

/**
 * 用户数据模型类
 * 用于存储用户登录信息
 */
public class User implements Serializable {

    private int id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private long registerTime;
    private long lastLoginTime;
    private boolean isLoggedIn;

    public User() {
        this.registerTime = System.currentTimeMillis();
        this.isLoggedIn = false;
    }

    public User(String username, String password) {
        this();
        this.username = username;
        this.password = password;
        this.nickname = username;
    }

    // ===== Getters and Setters =====

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public long getRegisterTime() { return registerTime; }
    public void setRegisterTime(long registerTime) { this.registerTime = registerTime; }

    public long getLastLoginTime() { return lastLoginTime; }
    public void setLastLoginTime(long lastLoginTime) { this.lastLoginTime = lastLoginTime; }

    public boolean isLoggedIn() { return isLoggedIn; }
    public void setLoggedIn(boolean loggedIn) { isLoggedIn = loggedIn; }
}
