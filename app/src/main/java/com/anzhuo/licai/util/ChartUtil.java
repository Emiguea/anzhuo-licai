package com.anzhuo.licai.util;

import android.content.Context;
import android.graphics.Color;

import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;

public class ChartUtil {

    public static int[] CHART_COLORS = new int[]{
            0xFF4CAF50,
            0xFFF44336,
            0xFFFF9800,
            0xFF2196F3,
            0xFF9C27B0,
            0xFF00BCD4,
            0xFFFF5722,
            0xFF795548,
            0xFF607D8B,
            0xFFE91E63,
            0xFF3F51B5,
            0xFF009688,
            0xFFFFC107,
            0xFF8BC34A
    };

    public static PieData createPieData(List<PieEntry> entries, String label) {
        PieDataSet dataSet = new PieDataSet(entries, label);
        dataSet.setColors(CHART_COLORS);
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(5f);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return MoneyUtil.format(value);
            }
        });
        return data;
    }

    public static BarData createBarData(List<BarEntry> incomeEntries, List<BarEntry> expenseEntries) {
        List<BarDataSet> dataSets = new ArrayList<>();

        if (incomeEntries != null && !incomeEntries.isEmpty()) {
            BarDataSet incomeSet = new BarDataSet(incomeEntries, "收入");
            incomeSet.setColor(0xFF4CAF50);
            incomeSet.setValueTextSize(10f);
            dataSets.add(incomeSet);
        }

        if (expenseEntries != null && !expenseEntries.isEmpty()) {
            BarDataSet expenseSet = new BarDataSet(expenseEntries, "支出");
            expenseSet.setColor(0xFFF44336);
            expenseSet.setValueTextSize(10f);
            dataSets.add(expenseSet);
        }

        float groupSpace = 0.3f;
        float barSpace = 0.05f;
        float barWidth = 0.3f;

        BarData data = new BarData(dataSets.toArray(new BarDataSet[0]));
        data.setBarWidth(barWidth);
        data.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value == 0) return "";
                return MoneyUtil.formatLargeNumber(value);
            }
        });

        return data;
    }

    public static void setupBarChart(com.github.mikephil.charting.charts.BarChart chart) {
        chart.setDrawBarShadow(false);
        chart.setDrawValueAboveBar(true);
        chart.getDescription().setEnabled(false);
        chart.setMaxVisibleValueCount(60);
        chart.setPinchZoom(false);
        chart.setDrawGridBackground(false);
        chart.setFitBars(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7);
        xAxis.setTextSize(10f);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setLabelCount(8, false);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridLineWidth(0.5f);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setTextSize(10f);

        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setEnabled(false);

        Legend l = chart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        l.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        l.setDrawInside(false);
        l.setFormSize(8f);
        l.setXEntrySpace(4f);
    }

    public static void setupPieChart(com.github.mikephil.charting.charts.PieChart chart) {
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);
        chart.setExtraOffsets(5, 10, 5, 5);

        chart.setDragDecelerationFrictionCoef(0.95f);
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.WHITE);
        chart.setTransparentCircleColor(Color.WHITE);
        chart.setTransparentCircleAlpha(110);
        chart.setHoleRadius(58f);
        chart.setTransparentCircleRadius(61f);
        chart.setDrawCenterText(true);

        chart.setRotationAngle(0);
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);

        Legend l = chart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        l.setOrientation(Legend.LegendOrientation.VERTICAL);
        l.setDrawInside(false);
        l.setXEntrySpace(7f);
        l.setYEntrySpace(0f);
        l.setYOffset(0f);

        chart.setEntryLabelColor(Color.WHITE);
        chart.setEntryLabelTextSize(12f);
    }

    public static PieData createPieDataWithColors(List<PieEntry> entries, String label, List<Integer> colors) {
        PieDataSet dataSet = new PieDataSet(entries, label);
        
        if (colors != null && !colors.isEmpty()) {
            dataSet.setColors(colors);
        } else {
            dataSet.setColors(CHART_COLORS);
        }
        
        dataSet.setSliceSpace(2f);
        dataSet.setSelectionShift(5f);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return MoneyUtil.format(value);
            }
        });
        return data;
    }
}
