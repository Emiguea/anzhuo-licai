package com.anzhuo.licai.controller;

import android.content.Context;

import com.anzhuo.licai.data.dao.StatisticsDAO;
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.MonthSummary;
import com.anzhuo.licai.data.model.StatisticsData;
import com.anzhuo.licai.util.DateUtil;

import java.util.List;

public class StatisticsController {
    private StatisticsDAO statisticsDAO;

    public StatisticsController(Context context) {
        statisticsDAO = new StatisticsDAO(context);
    }

    public List<StatisticsData> getExpenseByCategoryThisMonth() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return statisticsDAO.getByCategory(DatabaseHelper.TYPE_EXPENSE, startDate, endDate);
    }

    public List<StatisticsData> getIncomeByCategoryThisMonth() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return statisticsDAO.getByCategory(DatabaseHelper.TYPE_INCOME, startDate, endDate);
    }

    public List<StatisticsData> getByAccountThisMonth() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return statisticsDAO.getByAccount(startDate, endDate);
    }

    public List<StatisticsData> getByDayThisMonth() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return statisticsDAO.getByDay(startDate, endDate);
    }

    public List<MonthSummary> getLastSixMonthsSummary() {
        return statisticsDAO.getMonthSummary(6);
    }

    public List<MonthSummary> getLastTwelveMonthsSummary() {
        return statisticsDAO.getMonthSummary(12);
    }

    public double getThisMonthIncome() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return statisticsDAO.getTotalIncome(startDate, endDate);
    }

    public double getThisMonthExpense() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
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
