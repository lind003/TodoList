package com.example.todolist.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;

import java.util.List;

public class ColorAdapter extends RecyclerView.Adapter<ColorAdapter.ColorViewHolder> {

    private List<Integer> colors;
    private OnColorSelectedListener listener;
    private int selectedPosition = 0;

    public interface OnColorSelectedListener {
        void onColorSelected(int position);
    }

    public ColorAdapter(List<Integer> colors, OnColorSelectedListener listener) {
        this.colors = colors;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ColorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_color_circle, parent, false);
        return new ColorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ColorViewHolder holder, int position) {
        // 获取当前适配器位置（推荐方式）
        int currentPosition = holder.getAdapterPosition();
        // 如果位置无效，直接返回
        if (currentPosition == RecyclerView.NO_POSITION) {
            return;
        }

        // 使用 currentPosition 而不是 position 参数
        holder.bind(colors.get(currentPosition), currentPosition == selectedPosition);

        holder.itemView.setOnClickListener(v -> {
            // 在点击事件中也需要获取最新位置
            int clickPosition = holder.getAdapterPosition();
            if (clickPosition != RecyclerView.NO_POSITION) {
                int previous = selectedPosition;
                selectedPosition = clickPosition;
                notifyItemChanged(previous);
                notifyItemChanged(clickPosition);
                if (listener != null) {
                    listener.onColorSelected(clickPosition);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return colors == null ? 0 : colors.size();
    }

    // 更新数据的方法
    public void updateColors(List<Integer> newColors) {
        this.colors = newColors;
        selectedPosition = 0;
        notifyDataSetChanged();
    }

    static class ColorViewHolder extends RecyclerView.ViewHolder {
        View viewColor;
        View viewSelected;

        ColorViewHolder(View itemView) {
            super(itemView);
            viewColor = itemView.findViewById(R.id.view_color);
            viewSelected = itemView.findViewById(R.id.view_selected);
        }

        void bind(int color, boolean isSelected) {
            viewColor.setBackgroundColor(color);
            viewSelected.setVisibility(isSelected ? View.VISIBLE : View.GONE);
        }
    }
}