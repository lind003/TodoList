package com.example.todolist.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.adapter.TodoAdapter;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.TodoItem;

import java.util.ArrayList;
import java.util.List;

/**
 * 已完成列表Fragment
 * 展示所有已完成的待办事项
 * 支持取消完成状态、删除操作
 */
public class DoneListFragment extends Fragment implements TodoAdapter.OnTodoClickListener {

    private RecyclerView recyclerView;
    private TodoAdapter adapter;
    private TodoDbHelper dbHelper;
    private List<TodoItem> doneList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_done_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = TodoDbHelper.getInstance(requireContext());
        doneList = new ArrayList<>();

        recyclerView = view.findViewById(R.id.recycler_done);
        setupRecyclerView();
        loadDoneTodos();
    }

    private void setupRecyclerView() {
        adapter = new TodoAdapter(doneList);
        adapter.setOnTodoClickListener(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    /**
     * 加载已完成的待办事项
     */
    private void loadDoneTodos() {
        new Thread(() -> {
            List<TodoItem> todos = dbHelper.getCompletedTodos();
            requireActivity().runOnUiThread(() -> {
                doneList.clear();
                doneList.addAll(todos);
                adapter.updateList(doneList);
            });
        }).start();
    }

    @Override
    public void onTodoClick(TodoItem todo, int position) {
        // 点击可查看详情，此处不做处理
    }

    @Override
    public void onTodoLongClick(TodoItem todo, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("删除已完成事项")
                .setMessage("确定要删除 \"" + todo.getTitle() + "\" 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    dbHelper.deleteTodo(todo.getId());
                    adapter.removeItem(position);
                    Toast.makeText(getContext(), "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    public void onCheckBoxClick(TodoItem todo, boolean isChecked, int position) {
        // 取消完成状态
        dbHelper.toggleTodoComplete(todo.getId(), isChecked);
        todo.setCompleted(isChecked);

        // 从未完成列表中移除
        adapter.removeItem(position);
        Toast.makeText(getContext(), "已恢复到待办列表", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDoneTodos();
    }
}
