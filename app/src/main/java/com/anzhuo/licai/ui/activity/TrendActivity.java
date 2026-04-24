package com.anzhuo.licai.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.anzhuo.licai.R;
import com.anzhuo.licai.controller.StatisticsController;
import com.anzhuo.licai.data.model.MonthSummary;
import com.anzhuo.licai.util.ChartUtil;
import com.anzhuo.licai.util.MoneyUtil;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.data.BarEntry;

import java.util.ArrayList;
import java.util.List;

public class TrendActivity extends AppCompatActivity {

    private BarChart barChartTrend;
    private LinearLayout llSummary;

    private StatisticsController statisticsController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trend);

        initViews();
        initControllers();
        loadTrendData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.trend_analysis);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        barChartTrend = findViewById(R.id.bar_chart_trend);
        llSummary = findViewById(R.id.ll_summary);

        ChartUtil.setupBarChart(barChartTrend);
    }

    private void initControllers() {
        statisticsController = new StatisticsController(this);
    }

    private void loadTrendData() {
        List<MonthSummary> summaries = statisticsController.getLastSixMonthsSummary();

        List<BarEntry> incomeEntries = new ArrayList<>();
        List<BarEntry> expenseEntries = new ArrayList<>();

        for (int i = 0; i < summaries.size(); i++) {
            MonthSummary summary = summaries.get(i);
            if (summary.getTotalIncome() > 0) {
                incomeEntries.add(new BarEntry(i, (float) summary.getTotalIncome()));
            }
            if (summary.getTotalExpense() > 0) {
                expenseEntries.add(new BarEntry(i, (float) summary.getTotalExpense()));
            }
        }

        if (!incomeEntries.isEmpty() || !expenseEntries.isEmpty()) {
            barChartTrend.setData(ChartUtil.createBarData(incomeEntries, expenseEntries));
            
            if (incomeEntries.size() > 0 && expenseEntries.size() > 0) {
                float groupSpace = 0.3f;
                float barSpace = 0.05f;
                barChartTrend.groupBars(-0.5f, groupSpace, barSpace);
            }
            
            barChartTrend.invalidate();
        }

        llSummary.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        
        for (MonthSummary summary : summaries) {
            android.view.View itemView = inflater.inflate(R.layout.item_trend_summary, llSummary, false);
            
            TextView tvMonth = itemView.findViewById(R.id.tv_month);
            TextView tvIncome = itemView.findViewById(R.id.tv_income);
            TextView tvExpense = itemView.findViewById(R.id.tv_expense);
            TextView tvBalance = itemView.findViewById(R.id.tv_balance);

            tvMonth.setText(summary.getMonth());
            tvIncome.setText("+" + MoneyUtil.formatWithSymbol(summary.getTotalIncome()));
            tvExpense.setText("-" + MoneyUtil.formatWithSymbol(summary.getTotalExpense()));
            tvBalance.setText(MoneyUtil.formatWithSymbol(summary.getBalance()));

            if (summary.getBalance() >= 0) {
                tvBalance.setTextColor(getColor(R.color.income_color));
            } else {
                tvBalance.setTextColor(getColor(R.color.expense_color));
            }

            llSummary.addView(itemView);
        }
    }
}
