package com.example.todolist.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.todolist.fragment.HabitFragment;
import com.example.todolist.fragment.TodoFragment;
import com.example.todolist.fragment.FocusFragment;
import com.example.todolist.fragment.ProfileFragment;

/**
 * ViewPager2适配器
 * 管理四个Fragment：待办列表、已完成列表、统计、聊天
 */
public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new HabitFragment();
            case 1: return new TodoFragment();
            case 2: return new FocusFragment();
            case 3: return new ProfileFragment();
            default: return new HabitFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}