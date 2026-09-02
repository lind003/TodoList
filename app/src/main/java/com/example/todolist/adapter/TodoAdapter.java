package com.example.todolist.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.model.TodoItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView适配器
 * 用于展示待办事项列表（包含子任务）
 */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

    private List<TodoItem> todoList;
    private OnTodoClickListener listener;
    private SimpleDateFormat dateFormat;

    public interface OnTodoClickListener {
        void onTodoClick(TodoItem todo, int position);
        void onTodoLongClick(TodoItem todo, int position);
        void onCheckBoxClick(TodoItem todo, boolean isChecked, int position);
    }

    public TodoAdapter(List<TodoItem> todoList) {
        this.todoList = todoList != null ? todoList : new ArrayList<>();
        this.dateFormat = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
    }

    public void setOnTodoClickListener(OnTodoClickListener listener) {
        this.listener = listener;
    }

    public void updateList(List<TodoItem> newList) {
        this.todoList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < todoList.size()) {
            todoList.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        TodoItem todo = todoList.get(position);
        holder.bind(todo, position);
    }

    @Override
    public int getItemCount() {
        return todoList.size();
    }

    class TodoViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        CheckBox checkBox;
        TextView tvTitle;
        TextView tvDescription;
        TextView tvPriority;
        LinearLayout llSubTasks;
        TextView tvAiTags;

        TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            checkBox = itemView.findViewById(R.id.cb_complete);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvPriority = itemView.findViewById(R.id.tv_priority);
            llSubTasks = itemView.findViewById(R.id.ll_sub_tasks);
            tvAiTags = itemView.findViewById(R.id.tv_ai_tags);
        }

        void bind(TodoItem todo, int position) {
            checkBox.setChecked(todo.isCompleted());
            tvTitle.setText(todo.getTitle());
            tvDescription.setText(todo.getDescription());

            // 设置优先级样式
            switch (todo.getPriority()) {
                case TodoItem.PRIORITY_HIGH:
                    tvPriority.setText("高");
                    tvPriority.setBackgroundColor(0xFFE53935);
                    break;
                case TodoItem.PRIORITY_MEDIUM:
                    tvPriority.setText("中");
                    tvPriority.setBackgroundColor(0xFFFFA726);
                    break;
                case TodoItem.PRIORITY_LOW:
                    tvPriority.setText("低");
                    tvPriority.setBackgroundColor(0xFF66BB6A);
                    break;
                default:
                    tvPriority.setText("中");
                    tvPriority.setBackgroundColor(0xFFFFA726);
                    break;
            }

            // 根据完成状态设置文字样式
            if (todo.isCompleted()) {
                tvTitle.setAlpha(0.5f);
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                tvDescription.setAlpha(0.5f);
                tvDescription.setPaintFlags(tvDescription.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                // 卡片背景变浅色
                cardView.setCardBackgroundColor(0xFFF5F5F5);
            } else {
                tvTitle.setAlpha(1.0f);
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                tvDescription.setAlpha(1.0f);
                tvDescription.setPaintFlags(tvDescription.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                // 卡片背景恢复白色
                cardView.setCardBackgroundColor(0xFFFFFFFF);
            }

            // 显示子任务
            displaySubTasks(todo);

            // 显示AI标签,如果AI分类结果是"默认"，就不显示标签。
            String aiTags = todo.getAiTags();
            if (aiTags != null && !aiTags.isEmpty() && !"默认".equals(aiTags)) {
                tvAiTags.setText("AI: " + aiTags);
                tvAiTags.setVisibility(View.VISIBLE);
            } else {
                tvAiTags.setVisibility(View.GONE);
            }

            // 点击事件
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTodoClick(todo, position);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onTodoLongClick(todo, position);
                    return true;
                }
                return false;
            });

            checkBox.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCheckBoxClick(todo, checkBox.isChecked(), position);
                }
            });
        }

        /**
         * 显示子任务列表
         */
        private void displaySubTasks(TodoItem todo) {
            llSubTasks.removeAllViews();

            List<TodoItem.SubTask> subTasks = todo.getSubTasks();
            if (subTasks == null || subTasks.isEmpty()) {
                llSubTasks.setVisibility(View.GONE);
                return;
            }

            llSubTasks.setVisibility(View.VISIBLE);

            for (TodoItem.SubTask subTask : subTasks) {
                View subTaskView = LayoutInflater.from(itemView.getContext())
                        .inflate(R.layout.item_sub_task_mini, llSubTasks, false);

                CheckBox cbSubTask = subTaskView.findViewById(R.id.cb_sub_task_mini);
                TextView tvSubTitle = subTaskView.findViewById(R.id.tv_sub_task_title);

                cbSubTask.setChecked(subTask.isCompleted());
                tvSubTitle.setText(subTask.getTitle());

                // 子任务完成状态样式
                if (subTask.isCompleted()) {
                    tvSubTitle.setAlpha(0.5f);
                    tvSubTitle.setPaintFlags(tvSubTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                }

                cbSubTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    subTask.setCompleted(isChecked);
                    if (isChecked) {
                        tvSubTitle.setAlpha(0.5f);
                        tvSubTitle.setPaintFlags(tvSubTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    } else {
                        tvSubTitle.setAlpha(1.0f);
                        tvSubTitle.setPaintFlags(tvSubTitle.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    }
                    // 检查是否所有子任务完成
                    if (todo.areAllSubTasksCompleted()) {
                        checkBox.setChecked(true);
                        if (listener != null) {
                            listener.onCheckBoxClick(todo, true, getAdapterPosition());
                        }
                    }
                });

                llSubTasks.addView(subTaskView);
            }
        }
    }
}