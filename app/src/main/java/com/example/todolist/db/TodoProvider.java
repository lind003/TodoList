package com.example.todolist.db;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.util.Log;

/**
 * ContentProvider实现
 * 数据共享技术：跨程序提供与共享数据
 * 其他应用可以通过此Provider访问待办事项数据
 */
public class TodoProvider extends ContentProvider {

    private static final String TAG = "TodoProvider";

    // 授权名 - 必须与 AndroidManifest.xml 中的 authorities 一致
    public static final String AUTHORITY = "com.example.todolist.provider";

    // URI定义
    public static final Uri TODO_CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/todo");
    public static final Uri USER_CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/user");

    // URI匹配码
    private static final int TODO_ALL = 1;
    private static final int TODO_ITEM = 2;
    private static final int USER_ALL = 3;
    private static final int USER_ITEM = 4;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, "todo", TODO_ALL);
        uriMatcher.addURI(AUTHORITY, "todo/#", TODO_ITEM);
        uriMatcher.addURI(AUTHORITY, "user", USER_ALL);
        uriMatcher.addURI(AUTHORITY, "user/#", USER_ITEM);
    }

    private TodoDbHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = TodoDbHelper.getInstance(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        int match = uriMatcher.match(uri);
        Log.d(TAG, "query URI: " + uri + ", match: " + match);

        switch (match) {
            case TODO_ALL:
                cursor = db.query(TodoDbHelper.TABLE_TODO, projection, selection,
                        selectionArgs, null, null, sortOrder);
                break;
            case TODO_ITEM:
                String todoId = uri.getPathSegments().get(1);
                cursor = db.query(TodoDbHelper.TABLE_TODO, projection,
                        "id=?", new String[]{todoId}, null, null, sortOrder);
                break;
            case USER_ALL:
                cursor = db.query(TodoDbHelper.TABLE_USERS, projection, selection,
                        selectionArgs, null, null, sortOrder);
                break;
            case USER_ITEM:
                String userId = uri.getPathSegments().get(1);
                cursor = db.query(TodoDbHelper.TABLE_USERS, projection,
                        "user_id=?", new String[]{userId}, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (cursor != null && getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Uri returnUri = null;

        int match = uriMatcher.match(uri);
        switch (match) {
            case TODO_ALL:
                long todoId = db.insert(TodoDbHelper.TABLE_TODO, null, values);
                if (todoId > 0) {
                    returnUri = ContentUris.withAppendedId(TODO_CONTENT_URI, todoId);
                }
                break;
            case USER_ALL:
                long userId = db.insert(TodoDbHelper.TABLE_USERS, null, values);
                if (userId > 0) {
                    returnUri = ContentUris.withAppendedId(USER_CONTENT_URI, userId);
                }
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (returnUri != null && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return returnUri;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = 0;

        int match = uriMatcher.match(uri);
        switch (match) {
            case TODO_ALL:
                rowsDeleted = db.delete(TodoDbHelper.TABLE_TODO, selection, selectionArgs);
                break;
            case TODO_ITEM:
                String todoId = uri.getPathSegments().get(1);
                rowsDeleted = db.delete(TodoDbHelper.TABLE_TODO,
                        "id=?", new String[]{todoId});
                break;
            case USER_ALL:
                rowsDeleted = db.delete(TodoDbHelper.TABLE_USERS, selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (rowsDeleted > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsDeleted;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsUpdated = 0;

        int match = uriMatcher.match(uri);
        switch (match) {
            case TODO_ALL:
                rowsUpdated = db.update(TodoDbHelper.TABLE_TODO, values, selection, selectionArgs);
                break;
            case TODO_ITEM:
                String todoId = uri.getPathSegments().get(1);
                rowsUpdated = db.update(TodoDbHelper.TABLE_TODO, values,
                        "id=?", new String[]{todoId});
                break;
            case USER_ALL:
                rowsUpdated = db.update(TodoDbHelper.TABLE_USERS, values, selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (rowsUpdated > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsUpdated;
    }

    @Override
    public String getType(Uri uri) {
        int match = uriMatcher.match(uri);
        switch (match) {
            case TODO_ALL:
                return "vnd.android.cursor.dir/vnd.com.example.todolist.todo";
            case TODO_ITEM:
                return "vnd.android.cursor.item/vnd.com.example.todolist.todo";
            case USER_ALL:
                return "vnd.android.cursor.dir/vnd.com.example.todolist.user";
            case USER_ITEM:
                return "vnd.android.cursor.item/vnd.com.example.todolist.user";
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }
}