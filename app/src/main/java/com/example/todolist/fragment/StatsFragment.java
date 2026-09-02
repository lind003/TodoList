package com.example.todolist.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.todolist.R;
import com.example.todolist.db.TodoDbHelper;

/**
 * 统计Fragment
 * 展示待办事项的统计信息
 * 使用进度条和文字展示完成度
 */
public class StatsFragment extends Fragment {

    private TextView tvTotalCount;
    private TextView tvCompletedCount;
    private TextView tvPendingCount;
    private TextView tvCompletionRate;
    private ProgressBar progressCompletion;
    private ProgressBar progressLoading;

    private TodoDbHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = TodoDbHelper.getInstance(requireContext());

        tvTotalCount = view.findViewById(R.id.tv_total_count);
        tvCompletedCount = view.findViewById(R.id.tv_completed_count);
        tvPendingCount = view.findViewById(R.id.tv_pending_count);
        tvCompletionRate = view.findViewById(R.id.tv_completion_rate);
        progressCompletion = view.findViewById(R.id.progress_completion);
        progressLoading = view.findViewById(R.id.progress_loading);

        loadStats();
    }

    /**
     * 加载统计数据
     */
    private void loadStats() {
        progressLoading.setVisibility(View.VISIBLE);

        new Thread(() -> {
            final int total = dbHelper.getTotalCount();
            final int completed = dbHelper.getCompletedCount();
            final int pending = total - completed;
            final int rate = total > 0 ? (completed * 100 / total) : 0;

            requireActivity().runOnUiThread(() -> {
                tvTotalCount.setText(String.valueOf(total));
                tvCompletedCount.setText(String.valueOf(completed));
                tvPendingCount.setText(String.valueOf(pending));
                tvCompletionRate.setText(rate + "%");
                progressCompletion.setProgress(rate);
                progressLoading.setVisibility(View.GONE);
            });
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }
}
