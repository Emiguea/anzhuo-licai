package com.anzhuo.licai.ui.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.anzhuo.licai.R;
import com.anzhuo.licai.controller.StatisticsController;
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.MonthSummary;
import com.anzhuo.licai.data.model.StatisticsData;
import com.anzhuo.licai.util.ChartUtil;
import com.anzhuo.licai.util.DateUtil;
import com.anzhuo.licai.util.MoneyUtil;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvCurrentMonth;
    private TextView tvSummaryIncome;
    private TextView tvSummaryExpense;
    private Button btnPrevMonth;
    private Button btnNextMonth;
    private BarChart barChart;
    private PieChart pieChartExpense;
    private PieChart pieChartIncome;

    private StatisticsController statisticsController;
    private Calendar currentMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        initViews();
        initControllers();
        setupClickListeners();

        currentMonth = Calendar.getInstance();
        updateMonthDisplay();
        loadStatistics();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.monthly_statistics);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvCurrentMonth = findViewById(R.id.tv_current_month);
        tvSummaryIncome = findViewById(R.id.tv_summary_income);
        tvSummaryExpense = findViewById(R.id.tv_summary_expense);
        btnPrevMonth = findViewById(R.id.btn_prev_month);
        btnNextMonth = findViewById(R.id.btn_next_month);
        barChart = findViewById(R.id.bar_chart);
        pieChartExpense = findViewById(R.id.pie_chart_expense);
        pieChartIncome = findViewById(R.id.pie_chart_income);

        ChartUtil.setupBarChart(barChart);
        ChartUtil.setupPieChart(pieChartExpense);
        ChartUtil.setupPieChart(pieChartIncome);

        pieChartExpense.setCenterText("支出分布");
        pieChartIncome.setCenterText("收入分布");
    }

    private void initControllers() {
        statisticsController = new StatisticsController(this);
    }

    private void setupClickListeners() {
        btnPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            updateMonthDisplay();
            loadStatistics();
        });

        btnNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            updateMonthDisplay();
            loadStatistics();
        });
    }

    private void updateMonthDisplay() {
        int year = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH) + 1;
        tvCurrentMonth.setText(String.format("%d年%d月", year, month));
    }

    private void loadStatistics() {
        int year = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH);
        
        long startDate = DateUtil.getStartOfMonth(year, month);
        long endDate = DateUtil.getEndOfMonth(year, month);

        double income = statisticsController.getTotalIncome(startDate, endDate);
        double expense = statisticsController.getTotalExpense(startDate, endDate);
        
        tvSummaryIncome.setText("+" + MoneyUtil.formatWithSymbol(income));
        tvSummaryExpense.setText("-" + MoneyUtil.formatWithSymbol(expense));

        loadBarChart();
        loadPieCharts();
    }

    private void loadBarChart() {
        List<StatisticsData> dailyData = statisticsController.getByDay(
                DateUtil.getStartOfMonth(currentMonth.get(Calendar.YEAR), currentMonth.get(Calendar.MONTH)),
                DateUtil.getEndOfMonth(currentMonth.get(Calendar.YEAR), currentMonth.get(Calendar.MONTH))
        );

        List<BarEntry> incomeEntries = new ArrayList<>();
        List<BarEntry> expenseEntries = new ArrayList<>();

        for (int i = 0; i < dailyData.size(); i++) {
            StatisticsData data = dailyData.get(i);
            if (data.getIncome() > 0) {
                incomeEntries.add(new BarEntry(i, (float) data.getIncome()));
            }
            if (data.getExpense() > 0) {
                expenseEntries.add(new BarEntry(i, (float) data.getExpense()));
            }
        }

        if (!incomeEntries.isEmpty() || !expenseEntries.isEmpty()) {
            barChart.setData(ChartUtil.createBarData(incomeEntries, expenseEntries));
            
            float groupSpace = 0.3f;
            float barSpace = 0.05f;
            float barWidth = 0.3f;
            
            if (incomeEntries.size() > 0 && expenseEntries.size() > 0) {
                barChart.groupBars(-0.5f, groupSpace, barSpace);
            }
            
            barChart.invalidate();
        }
    }

    private void loadPieCharts() {
        int year = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH);
        long startDate = DateUtil.getStartOfMonth(year, month);
        long endDate = DateUtil.getEndOfMonth(year, month);

        List<StatisticsData> expenseCategories = statisticsController.getExpenseByCategory(startDate, endDate);
        List<PieEntry> expenseEntries = new ArrayList<>();
        List<Integer> expenseColors = new ArrayList<>();

        for (StatisticsData data : expenseCategories) {
            expenseEntries.add(new PieEntry((float) data.getExpense(), data.getLabel()));
            expenseColors.add(data.getColor());
        }

        if (!expenseEntries.isEmpty()) {
            pieChartExpense.setData(ChartUtil.createPieDataWithColors(expenseEntries, "支出", expenseColors));
            pieChartExpense.invalidate();
        } else {
            pieChartExpense.clear();
        }

        List<StatisticsData> incomeCategories = statisticsController.getIncomeByCategory(startDate, endDate);
        List<PieEntry> incomeEntries = new ArrayList<>();
        List<Integer> incomeColors = new ArrayList<>();

        for (StatisticsData data : incomeCategories) {
            incomeEntries.add(new PieEntry((float) data.getIncome(), data.getLabel()));
            incomeColors.add(data.getColor());
        }

        if (!incomeEntries.isEmpty()) {
            pieChartIncome.setData(ChartUtil.createPieDataWithColors(incomeEntries, "收入", incomeColors));
            pieChartIncome.invalidate();
        } else {
            pieChartIncome.clear();
        }
    }
}
