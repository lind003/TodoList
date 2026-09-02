package com.example.todolist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.todolist.R;
import com.example.todolist.activity.AddTodoActivity;
import com.example.todolist.activity.TodoEditActivity;
import com.example.todolist.adapter.DateAdapter;
import com.example.todolist.adapter.TodoAdapter;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.TodoItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TodoFragment extends Fragment implements TodoAdapter.OnTodoClickListener {

    private RecyclerView rvDateSelector;
    private RecyclerView rvTodos;
    private TextView tvMonthYear;
    private SwipeRefreshLayout swipeRefresh;
    private TodoAdapter todoAdapter;
    private TodoDbHelper dbHelper;
    private List<TodoItem> todoList;
    private DateAdapter dateAdapter;
    private List<HabitFragment.DateItem> dates;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_todo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = TodoDbHelper.getInstance(requireContext());
        todoList = new ArrayList<>();

        tvMonthYear = view.findViewById(R.id.tv_month_year);
        rvDateSelector = view.findViewById(R.id.rv_date_selector);
        rvTodos = view.findViewById(R.id.rv_todos);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);

        // 菜单按钮点击 - 打开侧边栏
        ImageButton btnMenu = view.findViewById(R.id.btn_menu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                if (getActivity() instanceof com.example.todolist.activity.MainActivity) {
                    ((com.example.todolist.activity.MainActivity) getActivity()).openDrawer();
                }
            });
        }

        setupDateSelector();
        setupTodoList();
        setupSwipeRefresh();

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MM月/yyyy年", Locale.CHINA);
        tvMonthYear.setText(sdf.format(cal.getTime()));

        view.findViewById(R.id.btn_add_todo).setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddTodoActivity.class));
        });
    }

    private void setupDateSelector() {
        dates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        String[] weekDays = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};

        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        for (int i = 0; i < 7; i++) {
            int day = cal.get(Calendar.DAY_OF_MONTH);
            String weekDay = weekDays[i];
            boolean isToday = i == 0;
            dates.add(new HabitFragment.DateItem(weekDay, String.format("%02d", day), isToday));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        dateAdapter = new DateAdapter(dates, position -> {
            for (int i = 0; i < dates.size(); i++) {
                dates.get(i).isSelected = (i == position);
            }
            dateAdapter.notifyDataSetChanged();
            loadTodosForDate(position);
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(),
                LinearLayoutManager.HORIZONTAL, false);
        rvDateSelector.setLayoutManager(layoutManager);
        rvDateSelector.setAdapter(dateAdapter);
    }

    private void setupTodoList() {
        todoAdapter = new TodoAdapter(todoList);
        todoAdapter.setOnTodoClickListener(this);
        rvTodos.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTodos.setAdapter(todoAdapter);
        loadTodos();
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(this::loadTodos);
        swipeRefresh.setColorSchemeResources(R.color.primary_orange);
    }

    private void loadTodos() {
        swipeRefresh.setRefreshing(true);
        new Thread(() -> {
            // 获取所有待办，包括已完成和未完成
            List<TodoItem> todos = dbHelper.getAllTodos();
            requireActivity().runOnUiThread(() -> {
                todoList.clear();
                todoList.addAll(todos);
                todoAdapter.updateList(todoList);
                swipeRefresh.setRefreshing(false);
            });
        }).start();
    }

    private void loadTodosForDate(int position) {
        loadTodos();
    }

    @Override
    public void onTodoClick(TodoItem todo, int position) {
        Intent intent = new Intent(getContext(), TodoEditActivity.class);
        intent.putExtra(TodoEditActivity.EXTRA_TODO, todo);
        intent.putExtra(TodoEditActivity.EXTRA_IS_EDIT, true);
        startActivity(intent);
    }

    @Override
    public void onTodoLongClick(TodoItem todo, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("删除待办")
                .setMessage("确定要删除 \"" + todo.getTitle() + "\" 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    dbHelper.deleteTodo(todo.getId());
                    todoAdapter.removeItem(position);
                    Toast.makeText(getContext(), "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    public void onCheckBoxClick(TodoItem todo, boolean isChecked, int position) {
        dbHelper.toggleTodoComplete(todo.getId(), isChecked);
        todo.setCompleted(isChecked);

        // 不删除，只刷新UI显示
        todoAdapter.notifyItemChanged(position);

        if (isChecked) {
            Toast.makeText(getContext(), "已完成！", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "已恢复为未完成", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTodos();
    }
}