package com.example.todolist.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TodoItem implements Serializable {

    public static final int PRIORITY_HIGH = 3;
    public static final int PRIORITY_MEDIUM = 2;
    public static final int PRIORITY_LOW = 1;

    private String id;
    private String title;
    private String description;
    private long createTime;
    private long dueTime;
    private boolean completed;
    private int priority;
    private String category;
    private String imagePath;
    private String location;
    private double latitude;
    private double longitude;
    private boolean hasReminder;
    private long reminderTime;
    private String aiTags;

    // 子任务列表
    private List<SubTask> subTasks;

    public TodoItem() {
        this.id = UUID.randomUUID().toString(); // 确保每次生成唯一ID
        this.createTime = System.currentTimeMillis();
        this.completed = false;
        this.priority = PRIORITY_MEDIUM;
        this.category = "默认";
        this.hasReminder = false;
        this.latitude = 0;
        this.longitude = 0;
        this.subTasks = new ArrayList<>();
    }

    public TodoItem(String title, String description) {
        this();
        this.title = title;
        this.description = description;
    }

    // ===== Getters and Setters =====

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }

    public long getDueTime() { return dueTime; }
    public void setDueTime(long dueTime) { this.dueTime = dueTime; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public boolean isHasReminder() { return hasReminder; }
    public void setHasReminder(boolean hasReminder) { this.hasReminder = hasReminder; }

    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }

    public String getAiTags() { return aiTags; }
    public void setAiTags(String aiTags) { this.aiTags = aiTags; }

    public List<SubTask> getSubTasks() { return subTasks; }
    public void setSubTasks(List<SubTask> subTasks) { this.subTasks = subTasks; }

    public void addSubTask(SubTask subTask) {
        if (subTasks == null) {
            subTasks = new ArrayList<>();
        }
        subTasks.add(subTask);
    }

    public void removeSubTask(int index) {
        if (subTasks != null && index >= 0 && index < subTasks.size()) {
            subTasks.remove(index);
        }
    }

    /**
     * 检查所有子任务是否完成
     */
    public boolean areAllSubTasksCompleted() {
        if (subTasks == null || subTasks.isEmpty()) return true;
        for (SubTask task : subTasks) {
            if (!task.isCompleted()) return false;
        }
        return true;
    }

    public String getPriorityText() {
        switch (priority) {
            case PRIORITY_HIGH: return "高";
            case PRIORITY_MEDIUM: return "中";
            case PRIORITY_LOW: return "低";
            default: return "中";
        }
    }

    public int getPriorityColor() {
        switch (priority) {
            case PRIORITY_HIGH: return 0xFFE53935;
            case PRIORITY_MEDIUM: return 0xFFFFA726;
            case PRIORITY_LOW: return 0xFF66BB6A;
            default: return 0xFFFFA726;
        }
    }

    @Override
    public String toString() {
        return "TodoItem{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", completed=" + completed +
                ", priority=" + priority +
                ", category='" + category + '\'' +
                ", subTasks=" + (subTasks != null ? subTasks.size() : 0) +
                '}';
    }

    /**
     * 子任务内部类
     */
    public static class SubTask implements Serializable {
        private String id;
        private String title;
        private boolean completed;

        public SubTask() {
            this.id = UUID.randomUUID().toString();
            this.completed = false;
        }

        public SubTask(String title) {
            this();
            this.title = title;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }
    }
}