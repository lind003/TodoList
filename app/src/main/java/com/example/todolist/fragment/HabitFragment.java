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

import com.example.todolist.R;
import com.example.todolist.activity.AddHabitActivity;
import com.example.todolist.adapter.DateAdapter;
import com.example.todolist.adapter.HabitAdapter;
import com.example.todolist.db.TodoDbHelper;
import com.example.todolist.model.HabitItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HabitFragment extends Fragment {

    private RecyclerView rvDateSelector;
    private RecyclerView rvHabits;
    private TextView tvMonthYear;
    private DateAdapter dateAdapter;
    private HabitAdapter habitAdapter;
    private List<DateItem> dates;
    private TodoDbHelper dbHelper;
    private List<HabitItem> habitList;
    private boolean isFirstLoad = true; // 标记是否首次加载

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_habit, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = TodoDbHelper.getInstance(requireContext());
        habitList = new ArrayList<>();

        tvMonthYear = view.findViewById(R.id.tv_month_year);
        rvDateSelector = view.findViewById(R.id.rv_date_selector);
        rvHabits = view.findViewById(R.id.rv_habits);

        // 菜单按钮
        ImageButton btnMenu = view.findViewById(R.id.btn_menu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                if (getActivity() instanceof com.example.todolist.activity.MainActivity) {
                    ((com.example.todolist.activity.MainActivity) getActivity()).openDrawer();
                }
            });
        }

        setupDateSelector();
        setupHabitList();

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MM月/yyyy年", Locale.CHINA);
        tvMonthYear.setText(sdf.format(cal.getTime()));

        view.findViewById(R.id.btn_add_habit).setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddHabitActivity.class));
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
            dates.add(new DateItem(weekDay, String.format("%02d", day), isToday));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        dateAdapter = new DateAdapter(dates, position -> {
            for (int i = 0; i < dates.size(); i++) {
                dates.get(i).isSelected = (i == position);
            }
            dateAdapter.notifyDataSetChanged();
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(),
                LinearLayoutManager.HORIZONTAL, false);
        rvDateSelector.setLayoutManager(layoutManager);
        rvDateSelector.setAdapter(dateAdapter);
    }

    private void setupHabitList() {
        habitAdapter = new HabitAdapter(habitList, new HabitAdapter.OnHabitClickListener() {
            @Override
            public void onHabitClick(HabitItem habit, int position) {
                // 点击习惯可以编辑
            }

            @Override
            public void onCheckClick(HabitItem habit, int position) {
                // 打卡
                habit.isCompleted = !habit.isCompleted;
                dbHelper.updateHabit(habit);
                habitAdapter.notifyItemChanged(position);

                String msg = habit.isCompleted ? "打卡成功！" : "已取消打卡";
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onHabitLongClick(HabitItem habit, int position) {
                // 长按删除
                new AlertDialog.Builder(requireContext())
                        .setTitle("删除习惯")
                        .setMessage("确定要删除 \"" + habit.name + "\" 吗？")
                        .setPositiveButton("删除", (dialog, which) -> {
                            dbHelper.deleteHabit(habit.id);
                            habitAdapter.removeItem(position);
                            Toast.makeText(getContext(), "已删除", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        });
        rvHabits.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHabits.setAdapter(habitAdapter);

        // 只在首次加载时从数据库读取
        if (isFirstLoad) {
            loadHabits();
            isFirstLoad = false;
        }
    }

    /**
     * 从数据库加载习惯
     */
    private void loadHabits() {
        new Thread(() -> {
            List<HabitItem> habits = dbHelper.getAllHabits();
            requireActivity().runOnUiThread(() -> {
                habitList.clear();

                if (habits.isEmpty()) {
                    // 只有数据库为空时，才添加默认示例
                    HabitItem habit1 = new HabitItem("早起", "07:00", 0xFF2196F3);
                    HabitItem habit2 = new HabitItem("阅读", "20:00", 0xFF4CAF50);
                    HabitItem habit3 = new HabitItem("运动", "18:00", 0xFFFF9800);

                    habitList.add(habit1);
                    habitList.add(habit2);
                    habitList.add(habit3);

                    // 保存到数据库
                    dbHelper.insertHabit(habit1);
                    dbHelper.insertHabit(habit2);
                    dbHelper.insertHabit(habit3);
                } else {
                    // 数据库有数据，直接使用数据库数据
                    habitList.addAll(habits);
                }

                habitAdapter.updateList(habitList);
            });
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        // 从添加页面返回时刷新列表
        if (!isFirstLoad) {
            refreshHabits();
        }
    }
    /**
     * 刷新习惯列表（不添加默认数据）
     */
    private void refreshHabits() {
        new Thread(() -> {
            List<HabitItem> habits = dbHelper.getAllHabits();
            requireActivity().runOnUiThread(() -> {
                habitList.clear();
                habitList.addAll(habits);
                habitAdapter.updateList(habitList);
            });
        }).start();
    }

    // 日期数据类
    public static class DateItem {
        public String weekDay;
        public String day;
        public boolean isSelected;

        public DateItem(String weekDay, String day, boolean isSelected) {
            this.weekDay = weekDay;
            this.day = day;
            this.isSelected = isSelected;
        }
    }
}