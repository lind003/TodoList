package com.example.todolist.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.fragment.HabitFragment;

import java.util.List;

public class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateViewHolder> {
    private List<HabitFragment.DateItem> dates;
    private OnDateClickListener listener;

    public interface OnDateClickListener {
        void onDateClick(int position);
    }

    public DateAdapter(List<HabitFragment.DateItem> dates, OnDateClickListener listener) {
        this.dates = dates;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_date_selector, parent, false);
        return new DateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DateViewHolder holder, int position) {
        HabitFragment.DateItem item = dates.get(position);
        holder.tvWeekDay.setText(item.weekDay);
        holder.tvDay.setText(item.day);

        if (item.isSelected) {
            holder.itemView.setBackgroundResource(R.drawable.bg_date_selected);
            holder.tvWeekDay.setTextColor(0xFFFFFFFF);
            holder.tvDay.setTextColor(0xFFFFFFFF);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_date_normal);
            holder.tvWeekDay.setTextColor(0xFF8D6E63);
            holder.tvDay.setTextColor(0xFF3E2723);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDateClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dates == null ? 0 : dates.size();
    }

    static class DateViewHolder extends RecyclerView.ViewHolder {
        TextView tvWeekDay, tvDay;

        DateViewHolder(View itemView) {
            super(itemView);
            tvWeekDay = itemView.findViewById(R.id.tv_week_day);
            tvDay = itemView.findViewById(R.id.tv_day);
        }
    }
}