package com.anzhuo.licai.controller;

import android.content.Context;

import com.anzhuo.licai.data.dao.StatisticsDAO;
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.MonthSummary;
import com.anzhuo.licai.data.model.StatisticsData;

import java.util.Calendar;
import java.util.List;

public class StatisticsController {
    private StatisticsDAO statisticsDAO;

    public StatisticsController(Context context) {
        statisticsDAO = new StatisticsDAO(context);
    }

    public List<StatisticsData> getExpenseByCategoryThisMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        return statisticsDAO.getByCategory(DatabaseHelper.TYPE_EXPENSE, startDate, endDate);
    }

    public List<StatisticsData> getIncomeByCategoryThisMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        return statisticsDAO.getByCategory(DatabaseHelper.TYPE_INCOME, startDate, endDate);
    }

    public List<StatisticsData> getByAccountThisMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        return statisticsDAO.getByAccount(startDate, endDate);
    }

    public List<StatisticsData> getByDayThisMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        return statisticsDAO.getByDay(startDate, endDate);
    }

    public List<MonthSummary> getLastSixMonthsSummary() {
        return statisticsDAO.getMonthSummary(6);
    }

    public List<MonthSummary> getLastTwelveMonthsSummary() {
        return statisticsDAO.getMonthSummary(12);
    }

    public double getThisMonthIncome() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        return statisticsDAO.getTotalIncome(startDate, endDate);
    }

    public double getThisMonthExpense() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        return statisticsDAO.getTotalExpense(startDate, endDate);
    }

    public double getThisMonthBalance() {
        return getThisMonthIncome() - getThisMonthExpense();
    }

    public List<StatisticsData> getExpenseByCategory(long startDate, long endDate) {
        return statisticsDAO.getByCategory(DatabaseHelper.TYPE_EXPENSE, startDate, endDate);
    }

    public List<StatisticsData> getIncomeByCategory(long startDate, long endDate) {
        return statisticsDAO.getByCategory(DatabaseHelper.TYPE_INCOME, startDate, endDate);
    }

    public List<StatisticsData> getByAccount(long startDate, long endDate) {
        return statisticsDAO.getByAccount(startDate, endDate);
    }

    public List<StatisticsData> getByDay(long startDate, long endDate) {
        return statisticsDAO.getByDay(startDate, endDate);
    }
}
