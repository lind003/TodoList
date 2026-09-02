package com.example.todolist.model;

import java.io.Serializable;
import java.util.UUID;

/**
 * 习惯数据模型
 */
public class HabitItem implements Serializable {
    public String id;
    public String name;
    public String time;
    public int color;
    public boolean isCompleted;

    public HabitItem() {
        this.id = UUID.randomUUID().toString();
        this.isCompleted = false;
    }

    public HabitItem(String name, String time, int color) {
        this();
        this.name = name;
        this.time = time;
        this.color = color;
    }
}