package com.example.todolist.util;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import com.example.todolist.model.TodoItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件操作工具类
 * 数据持久化方式之一：文件存储
 * 支持将待办事项导出为JSON/TXT格式，也支持导入
 */
public class FileUtil {

    private static final String TAG = "FileUtil";
    private static final String EXPORT_DIR = "MinimalTodo";
    private static final String BACKUP_FILE = "todo_backup.json";

    /**
     * 导出待办事项为JSON文件（外部存储）
     * 展示数据持久化：文件存储方式
     */
    public static boolean exportToJson(Context context, List<TodoItem> todos, String filename) {
        try {
            File dir = new File(context.getExternalFilesDir(null), EXPORT_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File file = new File(dir, filename + ".json");
            Gson gson = new Gson();
            String json = gson.toJson(todos);

            FileWriter writer = new FileWriter(file);
            writer.write(json);
            writer.close();

            Log.d(TAG, "导出成功: " + file.getAbsolutePath());
            return true;
        } catch (IOException e) {
            Log.e(TAG, "导出失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 从JSON文件导入待办事项
     */
    public static List<TodoItem> importFromJson(Context context, String filename) {
        List<TodoItem> todos = new ArrayList<>();
        try {
            File dir = new File(context.getExternalFilesDir(null), EXPORT_DIR);
            File file = new File(dir, filename + ".json");

            if (!file.exists()) {
                Log.w(TAG, "文件不存在: " + file.getAbsolutePath());
                return todos;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            Gson gson = new Gson();
            todos = gson.fromJson(sb.toString(), new TypeToken<List<TodoItem>>(){}.getType());
            Log.d(TAG, "导入成功，共 " + todos.size() + " 条记录");
        } catch (IOException e) {
            Log.e(TAG, "导入失败: " + e.getMessage());
        }
        return todos;
    }

    /**
     * 保存待办事项到内部存储（私有文件）
     */
    public static boolean saveToInternal(Context context, String filename, String content) {
        try {
            FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE);
            OutputStreamWriter writer = new OutputStreamWriter(fos);
            writer.write(content);
            writer.close();
            return true;
        } catch (IOException e) {
            Log.e(TAG, "内部存储失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 从内部存储读取
     */
    public static String readFromInternal(Context context, String filename) {
        StringBuilder sb = new StringBuilder();
        try {
            FileInputStream fis = context.openFileInput(filename);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
        } catch (IOException e) {
            Log.e(TAG, "读取内部存储失败: " + e.getMessage());
        }
        return sb.toString();
    }

    /**
     * 导出为TXT格式（纯文本）
     */
    public static boolean exportToTxt(Context context, List<TodoItem> todos, String filename) {
        try {
            File dir = new File(context.getExternalFilesDir(null), EXPORT_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File file = new File(dir, filename + ".txt");
            FileWriter writer = new FileWriter(file);

            writer.write("===== 极简待办清单导出 =====\n\n");
            for (TodoItem todo : todos) {
                writer.write("[ " + (todo.isCompleted() ? "✓" : " ") + " ] ");
                writer.write(todo.getTitle());
                writer.write(" (" + todo.getPriorityText() + "优先级)");
                writer.write(" [" + todo.getCategory() + "]\n");
                if (todo.getDescription() != null && !todo.getDescription().isEmpty()) {
                    writer.write("    描述: " + todo.getDescription() + "\n");
                }
                writer.write("\n");
            }
            writer.write("===== 共 " + todos.size() + " 条待办事项 =====\n");
            writer.close();

            return true;
        } catch (IOException e) {
            Log.e(TAG, "TXT导出失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 备份数据到内部存储
     */
    public static boolean backupData(Context context, List<TodoItem> todos) {
        Gson gson = new Gson();
        String json = gson.toJson(todos);
        return saveToInternal(context, BACKUP_FILE, json);
    }

    /**
     * 从备份恢复数据
     */
    public static List<TodoItem> restoreData(Context context) {
        String json = readFromInternal(context, BACKUP_FILE);
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Gson gson = new Gson();
        return gson.fromJson(json, new TypeToken<List<TodoItem>>(){}.getType());
    }

    /**
     * 获取导出目录路径
     */
    public static String getExportPath(Context context) {
        File dir = new File(context.getExternalFilesDir(null), EXPORT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir.getAbsolutePath();
    }
}
