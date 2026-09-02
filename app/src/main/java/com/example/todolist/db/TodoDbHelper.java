package com.example.todolist.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.todolist.fragment.HabitFragment;
import com.example.todolist.model.HabitItem;
import com.example.todolist.model.TodoItem;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite数据库帮助类
 * 数据持久化的核心实现方式之一：SQLite数据库
 * 提供了待办事项的增删改查操作
 */
public class TodoDbHelper extends SQLiteOpenHelper {

    private static final String TAG = "TodoDbHelper";
    private static final String DATABASE_NAME = "todo.db";
    private static final int DATABASE_VERSION = 4;

    // 表名
    public static final String TABLE_TODO = "todo_items";
    public static final String TABLE_USERS = "users";

    // 习惯表
    public static final String TABLE_HABITS = "habits";
    public static final String COLUMN_HABIT_ID = "habit_id";
    public static final String COLUMN_HABIT_NAME = "habit_name";
    public static final String COLUMN_HABIT_TIME = "habit_time";
    public static final String COLUMN_HABIT_COLOR = "habit_color";
    public static final String COLUMN_HABIT_COMPLETED = "habit_completed";
    public static final String COLUMN_HABIT_CREATE_TIME = "habit_create_time";

    // 待办事项表的列名
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_CREATE_TIME = "create_time";
    public static final String COLUMN_DUE_TIME = "due_time";
    public static final String COLUMN_COMPLETED = "completed";
    public static final String COLUMN_PRIORITY = "priority";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_IMAGE_PATH = "image_path";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_LATITUDE = "latitude";
    public static final String COLUMN_LONGITUDE = "longitude";
    public static final String COLUMN_HAS_REMINDER = "has_reminder";
    public static final String COLUMN_REMINDER_TIME = "reminder_time";
    public static final String COLUMN_AI_TAGS = "ai_tags";

    // 子任务表
    public static final String TABLE_SUB_TASKS = "sub_tasks";
    public static final String COLUMN_SUB_ID = "sub_id";
    public static final String COLUMN_SUB_TODO_ID = "todo_id";
    public static final String COLUMN_SUB_TITLE = "sub_title";
    public static final String COLUMN_SUB_COMPLETED = "sub_completed";

    // 用户表的列名
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_NICKNAME = "nickname";
    public static final String COLUMN_AVATAR = "avatar";
    public static final String COLUMN_REGISTER_TIME = "register_time";
    public static final String COLUMN_LAST_LOGIN = "last_login";

    // 创建习惯表的SQL
    private static final String CREATE_HABITS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_HABITS + " ("
            + COLUMN_HABIT_ID + " TEXT PRIMARY KEY, "
            + COLUMN_HABIT_NAME + " TEXT NOT NULL, "
            + COLUMN_HABIT_TIME + " TEXT, "
            + COLUMN_HABIT_COLOR + " INTEGER DEFAULT 0, "
            + COLUMN_HABIT_COMPLETED + " INTEGER DEFAULT 0, "
            + COLUMN_HABIT_CREATE_TIME + " INTEGER"
            + ")";

    // 创建待办事项表的SQL语句
    private static final String CREATE_TODO_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_TODO + " ("
            + COLUMN_ID + " TEXT PRIMARY KEY, "
            + COLUMN_TITLE + " TEXT NOT NULL, "
            + COLUMN_DESCRIPTION + " TEXT, "
            + COLUMN_CREATE_TIME + " INTEGER, "
            + COLUMN_DUE_TIME + " INTEGER, "
            + COLUMN_COMPLETED + " INTEGER DEFAULT 0, "
            + COLUMN_PRIORITY + " INTEGER DEFAULT 2, "
            + COLUMN_CATEGORY + " TEXT, "
            + COLUMN_IMAGE_PATH + " TEXT, "
            + COLUMN_LOCATION + " TEXT, "
            + COLUMN_LATITUDE + " REAL DEFAULT 0, "
            + COLUMN_LONGITUDE + " REAL DEFAULT 0, "
            + COLUMN_HAS_REMINDER + " INTEGER DEFAULT 0, "
            + COLUMN_REMINDER_TIME + " INTEGER, "
            + COLUMN_AI_TAGS + " TEXT"
            + ")";

    // 创建子任务表的SQL
    private static final String CREATE_SUB_TASKS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SUB_TASKS + " ("
            + COLUMN_SUB_ID + " TEXT PRIMARY KEY, "
            + COLUMN_SUB_TODO_ID + " TEXT NOT NULL, "
            + COLUMN_SUB_TITLE + " TEXT NOT NULL, "
            + COLUMN_SUB_COMPLETED + " INTEGER DEFAULT 0, "
            + "FOREIGN KEY(" + COLUMN_SUB_TODO_ID + ") REFERENCES " + TABLE_TODO + "(" + COLUMN_ID + ")"
            + ")";

    // 创建用户表的SQL语句
    private static final String CREATE_USERS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " ("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_USERNAME + " TEXT UNIQUE NOT NULL, "
            + COLUMN_PASSWORD + " TEXT NOT NULL, "
            + COLUMN_NICKNAME + " TEXT, "
            + COLUMN_AVATAR + " TEXT, "
            + COLUMN_REGISTER_TIME + " INTEGER, "
            + COLUMN_LAST_LOGIN + " INTEGER"
            + ")";

    private static TodoDbHelper instance;

    private TodoDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized TodoDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new TodoDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TODO_TABLE);
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_SUB_TASKS_TABLE);
        db.execSQL(CREATE_HABITS_TABLE);
        Log.d(TAG, "数据库表创建成功");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_TODO + " ADD COLUMN " + COLUMN_AI_TAGS + " TEXT");
        }
        if (oldVersion < 3) {
            db.execSQL(CREATE_SUB_TASKS_TABLE);
        }
        if (oldVersion < 4) {
            db.execSQL(CREATE_HABITS_TABLE);
        }
    }

    // ===== 习惯 CRUD 操作 =====

    public long insertHabit(HabitItem habit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HABIT_ID, habit.id);
        values.put(COLUMN_HABIT_NAME, habit.name);
        values.put(COLUMN_HABIT_TIME, habit.time);
        values.put(COLUMN_HABIT_COLOR, habit.color);
        values.put(COLUMN_HABIT_COMPLETED, habit.isCompleted ? 1 : 0);
        values.put(COLUMN_HABIT_CREATE_TIME, System.currentTimeMillis());
        return db.replace(TABLE_HABITS, null, values);
    }

    public int updateHabit(HabitItem habit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HABIT_NAME, habit.name);
        values.put(COLUMN_HABIT_TIME, habit.time);
        values.put(COLUMN_HABIT_COLOR, habit.color);
        values.put(COLUMN_HABIT_COMPLETED, habit.isCompleted ? 1 : 0);
        return db.update(TABLE_HABITS, values, COLUMN_HABIT_ID + "=?", new String[]{habit.id});
    }

    public int deleteHabit(String habitId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_HABITS, COLUMN_HABIT_ID + "=?", new String[]{habitId});
    }

    public List<HabitItem> getAllHabits() {
        List<HabitItem> habits = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HABITS, null, null, null, null, null,
                COLUMN_HABIT_CREATE_TIME + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                HabitItem habit = new HabitItem();
                habit.id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HABIT_ID));
                habit.name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HABIT_NAME));
                habit.time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HABIT_TIME));
                habit.color = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HABIT_COLOR));
                habit.isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HABIT_COMPLETED)) == 1;
                habits.add(habit);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return habits;
    }

    // ===== 待办事项 CRUD 操作 =====

    /**
     * 插入待办事项,带子任务
     */
    public long insertTodo(TodoItem todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = todoToValues(todo);
        long result = db.replace(TABLE_TODO, null, values);

        // 保存子任务
        if (todo.getSubTasks() != null) {
            for (TodoItem.SubTask subTask : todo.getSubTasks()) {
                insertSubTask(todo.getId(), subTask);
            }
        }
        return result;
    }

    /**
     * 更新待办事项
     */
    public int updateTodo(TodoItem todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = todoToValues(todo);

        // 先删除旧子任务，再插入新子任务
        deleteSubTasksByTodoId(todo.getId());
        if (todo.getSubTasks() != null) {
            for (TodoItem.SubTask subTask : todo.getSubTasks()) {
                insertSubTask(todo.getId(), subTask);
            }
        }

        return db.update(TABLE_TODO, values, COLUMN_ID + "=?", new String[]{todo.getId()});
    }

    /**
     * 删除待办事项
     */
    public int deleteTodo(String todoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // 先删除子任务
        deleteSubTasksByTodoId(todoId);
        return db.delete(TABLE_TODO, COLUMN_ID + "=?", new String[]{todoId});
    }

    /**
     * 根据ID查询待办事项
     */
    public TodoItem getTodoById(String todoId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODO, null, COLUMN_ID + "=?",
                new String[]{todoId}, null, null, null);
        TodoItem todo = null;
        if (cursor != null && cursor.moveToFirst()) {
            todo = cursorToTodo(cursor);
            cursor.close();
        }
        return todo;
    }
    /**
     * 获取所有待办事项（包括已完成和未完成）
     */
    public List<TodoItem> getAllTodos() {
        List<TodoItem> todos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODO, null, null, null, null, null,
                COLUMN_CREATE_TIME + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                todos.add(cursorToTodo(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return todos;
    }


    /**
     * 获取未完成的待办事项
     */
    public List<TodoItem> getUncompletedTodos() {
        List<TodoItem> todos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODO, null, COLUMN_COMPLETED + "=?",
                new String[]{"0"}, null, null, COLUMN_PRIORITY + " DESC, " + COLUMN_DUE_TIME + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                todos.add(cursorToTodo(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return todos;
    }

    /**
     * 获取已完成的待办事项
     */
    public List<TodoItem> getCompletedTodos() {
        List<TodoItem> todos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODO, null, COLUMN_COMPLETED + "=?",
                new String[]{"1"}, null, null, COLUMN_CREATE_TIME + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                todos.add(cursorToTodo(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return todos;
    }

    /**
     * 按分类获取待办事项
     */
    public List<TodoItem> getTodosByCategory(String category) {
        List<TodoItem> todos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODO, null, COLUMN_CATEGORY + "=?",
                new String[]{category}, null, null, COLUMN_CREATE_TIME + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                todos.add(cursorToTodo(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return todos;
    }

    /**
     * 切换完成状态
     */
    public void toggleTodoComplete(String todoId, boolean completed) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMPLETED, completed ? 1 : 0);
        db.update(TABLE_TODO, values, COLUMN_ID + "=?", new String[]{todoId});
    }

    /**
     * 搜索待办事项
     */
    public List<TodoItem> searchTodos(String keyword) {
        List<TodoItem> todos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODO, null,
                COLUMN_TITLE + " LIKE ? OR " + COLUMN_DESCRIPTION + " LIKE ?",
                new String[]{"%" + keyword + "%", "%" + keyword + "%"},
                null, null, COLUMN_CREATE_TIME + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                todos.add(cursorToTodo(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return todos;
    }

    /**
     * 统计完成数量
     */
    public int getCompletedCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TODO + " WHERE " + COLUMN_COMPLETED + "=1", null);
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getTotalCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TODO, null);
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }



    // ===== 子任务 CRUD 操作 =====

    public long insertSubTask(String todoId, TodoItem.SubTask subTask) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SUB_ID, subTask.getId());
        values.put(COLUMN_SUB_TODO_ID, todoId);
        values.put(COLUMN_SUB_TITLE, subTask.getTitle());
        values.put(COLUMN_SUB_COMPLETED, subTask.isCompleted() ? 1 : 0);
        return db.insert(TABLE_SUB_TASKS, null, values);
    }

    public List<TodoItem.SubTask> getSubTasksByTodoId(String todoId) {
        List<TodoItem.SubTask> subTasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SUB_TASKS, null, COLUMN_SUB_TODO_ID + "=?",
                new String[]{todoId}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                TodoItem.SubTask subTask = new TodoItem.SubTask();
                subTask.setId(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUB_ID)));
                subTask.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUB_TITLE)));
                subTask.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SUB_COMPLETED)) == 1);
                subTasks.add(subTask);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return subTasks;
    }

    public int updateSubTask(TodoItem.SubTask subTask) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SUB_TITLE, subTask.getTitle());
        values.put(COLUMN_SUB_COMPLETED, subTask.isCompleted() ? 1 : 0);
        return db.update(TABLE_SUB_TASKS, values, COLUMN_SUB_ID + "=?", new String[]{subTask.getId()});
    }

    public int deleteSubTask(String subTaskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_SUB_TASKS, COLUMN_SUB_ID + "=?", new String[]{subTaskId});
    }

    public void deleteSubTasksByTodoId(String todoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SUB_TASKS, COLUMN_SUB_TODO_ID + "=?", new String[]{todoId});
    }

    // ===== 用户相关操作 =====

    /**
     * 注册用户
     */
    public long registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_NICKNAME, username);
        values.put(COLUMN_REGISTER_TIME, System.currentTimeMillis());
        try {
            return db.insert(TABLE_USERS, null, values);
        } catch (Exception e) {
            Log.e(TAG, "注册失败: " + e.getMessage());
            return -1;
        }
    }

    /**
     * 验证登录
     */
    public boolean validateLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        boolean valid = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        return valid;
    }

    /**
     * 更新登录时间
     */
    public void updateLoginTime(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LAST_LOGIN, System.currentTimeMillis());
        db.update(TABLE_USERS, values, COLUMN_USERNAME + "=?", new String[]{username});
    }

    // ===== 工具方法 =====

    private ContentValues todoToValues(TodoItem todo) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, todo.getId());
        values.put(COLUMN_TITLE, todo.getTitle());
        values.put(COLUMN_DESCRIPTION, todo.getDescription());
        values.put(COLUMN_CREATE_TIME, todo.getCreateTime());
        values.put(COLUMN_DUE_TIME, todo.getDueTime());
        values.put(COLUMN_COMPLETED, todo.isCompleted() ? 1 : 0);
        values.put(COLUMN_PRIORITY, todo.getPriority());
        values.put(COLUMN_CATEGORY, todo.getCategory());
        values.put(COLUMN_IMAGE_PATH, todo.getImagePath());
        values.put(COLUMN_LOCATION, todo.getLocation());
        values.put(COLUMN_LATITUDE, todo.getLatitude());
        values.put(COLUMN_LONGITUDE, todo.getLongitude());
        values.put(COLUMN_HAS_REMINDER, todo.isHasReminder() ? 1 : 0);
        values.put(COLUMN_REMINDER_TIME, todo.getReminderTime());
        values.put(COLUMN_AI_TAGS, todo.getAiTags());
        return values;
    }

    private TodoItem cursorToTodo(Cursor cursor) {
        TodoItem todo = new TodoItem();
        todo.setId(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        todo.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
        todo.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
        todo.setCreateTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATE_TIME)));
        todo.setDueTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DUE_TIME)));
        todo.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1);
        todo.setPriority(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)));
        todo.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)));
        todo.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH)));
        todo.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
        todo.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE)));
        todo.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE)));
        todo.setHasReminder(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HAS_REMINDER)) == 1);
        todo.setReminderTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_REMINDER_TIME)));
        todo.setAiTags(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AI_TAGS)));
        todo.setSubTasks(getSubTasksByTodoId(todo.getId()));
        return todo;
    }
}
