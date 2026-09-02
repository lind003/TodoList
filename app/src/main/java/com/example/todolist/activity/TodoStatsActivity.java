package com.example.todolist.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import com.example.todolist.R;
import com.example.todolist.db.TodoDbHelper;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import java.util.ArrayList;

import java.util.ArrayList;

public class TodoStatsActivity extends AppCompatActivity {

    private TodoDbHelper dbHelper;
    private BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo_stats);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setTitle("待办数据");
        }

        dbHelper = TodoDbHelper.getInstance(this);
        barChart = findViewById(R.id.bar_chart);

        loadChartData();
    }

    private void loadChartData() {
        new Thread(() -> {
            int total = dbHelper.getTotalCount();
            int completed = dbHelper.getCompletedCount();
            int pending = total - completed;

            runOnUiThread(() -> setupChart(total, completed, pending));
        }).start();
    }

    private void setupChart(int total, int completed, int pending) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, total));
        entries.add(new BarEntry(1, completed));
        entries.add(new BarEntry(2, pending));

        BarDataSet dataSet = new BarDataSet(entries, "待办统计");
        dataSet.setColors(new int[]{Color.parseColor("#FFF5A623"),
                Color.parseColor("#66BB6A"),
                Color.parseColor("#E53935")});
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        // 设置X轴标签
        String[] labels = {"总数", "已完成", "待处理"};
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);

        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}