package com.example.todolist.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SharedPreferences工具类
 * 数据持久化方式之一：轻量级键值对存储
 * 用于存储用户偏好设置、登录状态等
 */
public class PreferenceUtil {

    private static final String PREF_NAME = "todo_prefs";
    private static PreferenceUtil instance;
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    private PreferenceUtil(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public static synchronized PreferenceUtil getInstance(Context context) {
        if (instance == null) {
            instance = new PreferenceUtil(context);
        }
        return instance;
    }

    // 用户登录相关
    public void setLoggedIn(boolean loggedIn) {
        editor.putBoolean("is_logged_in", loggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean("is_logged_in", false);
    }

    public void setCurrentUser(String username) {
        editor.putString("current_user", username).apply();
    }

    public String getCurrentUser() {
        return prefs.getString("current_user", "");
    }

    public void clearUser() {
        editor.remove("is_logged_in")
                .remove("current_user")
                .apply();
    }

    // 应用设置
    public void setDarkMode(boolean darkMode) {
        editor.putBoolean("dark_mode", darkMode).apply();
    }

    public boolean isDarkMode() {
        return prefs.getBoolean("dark_mode", false);
    }

    public void setNotificationEnabled(boolean enabled) {
        editor.putBoolean("notification_enabled", enabled).apply();
    }

    public boolean isNotificationEnabled() {
        return prefs.getBoolean("notification_enabled", true);
    }

    public void setDefaultView(int viewType) {
        editor.putInt("default_view", viewType).apply();
    }

    public int getDefaultView() {
        return prefs.getInt("default_view", 0);
    }

    public void setSortType(int sortType) {
        editor.putInt("sort_type", sortType).apply();
    }

    public int getSortType() {
        return prefs.getInt("sort_type", 0);
    }

    // 首次启动标记
    public void setFirstLaunch(boolean first) {
        editor.putBoolean("first_launch", first).apply();
    }

    public boolean isFirstLaunch() {
        return prefs.getBoolean("first_launch", true);
    }

    // AI功能开关
    public void setAiEnabled(boolean enabled) {
        editor.putBoolean("ai_enabled", enabled).apply();
    }

    public boolean isAiEnabled() {
        return prefs.getBoolean("ai_enabled", true);
    }

    public void clearAll() {
        editor.clear().apply();
    }

    // 密码锁相关
    public void setAppPassword(String password) {
        editor.putString("app_password", password).apply();
    }

    public String getAppPassword() {
        return prefs.getString("app_password", null);
    }

    public boolean hasAppPassword() {
        String password = getAppPassword();
        return password != null && !password.isEmpty();
    }

    public boolean verifyAppPassword(String input) {
        String password = getAppPassword();
        return password != null && password.equals(input);
    }

    public void clearAppPassword() {
        editor.remove("app_password").apply();
    }


    // 密码锁开关（是否启用）
    public void setPasswordLockEnabled(boolean enabled) {
        editor.putBoolean("password_lock_enabled", enabled).apply();
    }

    public boolean isPasswordLockEnabled() {
        return prefs.getBoolean("password_lock_enabled", false);
    }
}
