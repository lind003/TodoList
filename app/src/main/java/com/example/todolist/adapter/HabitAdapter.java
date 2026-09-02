package com.example.todolist.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.model.HabitItem;

import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {
    private List<HabitItem> habits;
    private OnHabitClickListener listener;

    public interface OnHabitClickListener {
        void onHabitClick(HabitItem habit, int position);
        void onCheckClick(HabitItem habit, int position);
        void onHabitLongClick(HabitItem habit, int position);
    }

    public HabitAdapter(List<HabitItem> habits, OnHabitClickListener listener) {
        this.habits = habits;
        this.listener = listener;
    }

    public void updateList(List<HabitItem> newHabits) {
        this.habits = newHabits;
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < habits.size()) {
            habits.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        HabitItem habit = habits.get(position);
        holder.tvHabitName.setText(habit.name);
        holder.tvHabitTime.setText(habit.time);
        holder.viewColor.setBackgroundColor(habit.color);

        // ===== 打卡状态显示 =====
        if (habit.isCompleted) {
            // 已完成：显示绿色勾，卡片变半透明
            holder.btnCheck.setImageResource(R.drawable.ic_check_circle);
            holder.btnCheck.setColorFilter(0xFF4CAF50); // 绿色
            // 给整个卡片添加完成效果
            holder.itemView.setAlpha(0.6f);
        } else {
            // 未完成：显示空心圆，卡片正常
            holder.btnCheck.setImageResource(R.drawable.ic_check_circle_outline);
            holder.btnCheck.setColorFilter(0xFFCCCCCC); // 灰色
            holder.itemView.setAlpha(1.0f);
        }

        // 点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHabitClick(habit, position);
            }
        });

        // 长按删除
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onHabitLongClick(habit, position);
                return true;
            }
            return false;
        });

        // 打卡按钮点击
        holder.btnCheck.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCheckClick(habit, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return habits == null ? 0 : habits.size();
    }

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        TextView tvHabitName, tvHabitTime;
        View viewColor;
        ImageView btnCheck;

        HabitViewHolder(View itemView) {
            super(itemView);
            tvHabitName = itemView.findViewById(R.id.tv_habit_name);
            tvHabitTime = itemView.findViewById(R.id.tv_habit_time);
            viewColor = itemView.findViewById(R.id.view_color);
            btnCheck = itemView.findViewById(R.id.btn_check);
        }
    }
}