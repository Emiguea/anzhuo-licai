package com.anzhuo.licai.data.dao;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.MonthSummary;
import com.anzhuo.licai.data.model.StatisticsData;

import java.util.ArrayList;
import java.util.List;

public class StatisticsDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;
    private CategoryDAO categoryDAO;
    private AccountDAO accountDAO;

    public StatisticsDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
        categoryDAO = new CategoryDAO(context);
        accountDAO = new AccountDAO(context);
    }

    private SQLiteDatabase getDatabase() {
        if (database == null || !database.isOpen()) {
            database = dbHelper.getWritableDatabase();
        }
        return database;
    }

    public List<StatisticsData> getByCategory(int type, long startDate, long endDate) {
        List<StatisticsData> dataList = new ArrayList<>();
        
        String query = "SELECT " + DatabaseHelper.COLUMN_CATEGORY_ID + ", " +
                "SUM(" + DatabaseHelper.COLUMN_AMOUNT + ") as total, " +
                "COUNT(*) as count " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " " +
                "WHERE " + DatabaseHelper.COLUMN_TYPE + "=? " +
                "AND " + DatabaseHelper.COLUMN_DATE + " >= ? " +
                "AND " + DatabaseHelper.COLUMN_DATE + " <= ? " +
                "GROUP BY " + DatabaseHelper.COLUMN_CATEGORY_ID + " " +
                "ORDER BY total DESC";

        Cursor cursor = getDatabase().rawQuery(query, new String[]{
                String.valueOf(type),
                String.valueOf(startDate),
                String.valueOf(endDate)
        });

        if (cursor != null) {
            while (cursor.moveToNext()) {
                StatisticsData data = new StatisticsData();
                long categoryId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ID));
                data.setCategory(categoryDAO.getById(categoryId));
                data.setLabel(data.getCategory() != null ? data.getCategory().getName() : "未知");
                
                if (type == DatabaseHelper.TYPE_INCOME) {
                    data.setIncome(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                } else {
                    data.setExpense(cursor.getDouble(cursor.getColumnIndexOrThrow("total")));
                }
                
                data.setCount(cursor.getLong(cursor.getColumnIndexOrThrow("count")));
                dataList.add(data);
            }
            cursor.close();
        }
        return dataList;
    }

    public List<StatisticsData> getByAccount(long startDate, long endDate) {
        List<StatisticsData> dataList = new ArrayList<>();
        
        String query = "SELECT " + DatabaseHelper.COLUMN_ACCOUNT_ID + ", " +
                "SUM(CASE WHEN " + DatabaseHelper.COLUMN_TYPE + "=" + DatabaseHelper.TYPE_INCOME + " THEN " + DatabaseHelper.COLUMN_AMOUNT + " ELSE 0 END) as total_income, " +
                "SUM(CASE WHEN " + DatabaseHelper.COLUMN_TYPE + "=" + DatabaseHelper.TYPE_EXPENSE + " THEN " + DatabaseHelper.COLUMN_AMOUNT + " ELSE 0 END) as total_expense, " +
                "COUNT(*) as count " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " " +
                "WHERE " + DatabaseHelper.COLUMN_DATE + " >= ? " +
                "AND " + DatabaseHelper.COLUMN_DATE + " <= ? " +
                "GROUP BY " + DatabaseHelper.COLUMN_ACCOUNT_ID + " " +
                "ORDER BY (total_income - total_expense) DESC";

        Cursor cursor = getDatabase().rawQuery(query, new String[]{
                String.valueOf(startDate),
                String.valueOf(endDate)
        });

        if (cursor != null) {
            while (cursor.moveToNext()) {
                StatisticsData data = new StatisticsData();
                long accountId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ACCOUNT_ID));
                data.setAccount(accountDAO.getById(accountId));
                data.setLabel(data.getAccount() != null ? data.getAccount().getName() : "未知");
                data.setIncome(cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
                data.setExpense(cursor.getDouble(cursor.getColumnIndexOrThrow("total_expense")));
                data.setBalance(data.getIncome() - data.getExpense());
                data.setCount(cursor.getLong(cursor.getColumnIndexOrThrow("count")));
                dataList.add(data);
            }
            cursor.close();
        }
        return dataList;
    }

    public List<StatisticsData> getByDay(long startDate, long endDate) {
        List<StatisticsData> dataList = new ArrayList<>();
        
        String query = "SELECT date(" + DatabaseHelper.COLUMN_DATE + "/1000, 'unixepoch', 'localtime') as day, " +
                "SUM(CASE WHEN " + DatabaseHelper.COLUMN_TYPE + "=" + DatabaseHelper.TYPE_INCOME + " THEN " + DatabaseHelper.COLUMN_AMOUNT + " ELSE 0 END) as total_income, " +
                "SUM(CASE WHEN " + DatabaseHelper.COLUMN_TYPE + "=" + DatabaseHelper.TYPE_EXPENSE + " THEN " + DatabaseHelper.COLUMN_AMOUNT + " ELSE 0 END) as total_expense, " +
                "COUNT(*) as count " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " " +
                "WHERE " + DatabaseHelper.COLUMN_DATE + " >= ? " +
                "AND " + DatabaseHelper.COLUMN_DATE + " <= ? " +
                "GROUP BY day " +
                "ORDER BY day ASC";

        Cursor cursor = getDatabase().rawQuery(query, new String[]{
                String.valueOf(startDate),
                String.valueOf(endDate)
        });

        if (cursor != null) {
            while (cursor.moveToNext()) {
                StatisticsData data = new StatisticsData();
                data.setLabel(cursor.getString(cursor.getColumnIndexOrThrow("day")));
                data.setIncome(cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
                data.setExpense(cursor.getDouble(cursor.getColumnIndexOrThrow("total_expense")));
                data.setBalance(data.getIncome() - data.getExpense());
                data.setCount(cursor.getLong(cursor.getColumnIndexOrThrow("count")));
                dataList.add(data);
            }
            cursor.close();
        }
        return dataList;
    }

    public List<MonthSummary> getMonthSummary(int monthCount) {
        List<MonthSummary> summaryList = new ArrayList<>();
        
        String query = "SELECT strftime('%Y-%m', " + DatabaseHelper.COLUMN_DATE + "/1000, 'unixepoch', 'localtime') as month, " +
                "SUM(CASE WHEN " + DatabaseHelper.COLUMN_TYPE + "=" + DatabaseHelper.TYPE_INCOME + " THEN " + DatabaseHelper.COLUMN_AMOUNT + " ELSE 0 END) as total_income, " +
                "SUM(CASE WHEN " + DatabaseHelper.COLUMN_TYPE + "=" + DatabaseHelper.TYPE_EXPENSE + " THEN " + DatabaseHelper.COLUMN_AMOUNT + " ELSE 0 END) as total_expense, " +
                "COUNT(*) as count " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " " +
                "GROUP BY month " +
                "ORDER BY month DESC " +
                "LIMIT ?";

        Cursor cursor = getDatabase().rawQuery(query, new String[]{String.valueOf(monthCount)});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                MonthSummary summary = new MonthSummary();
                summary.setMonth(cursor.getString(cursor.getColumnIndexOrThrow("month")));
                summary.setTotalIncome(cursor.getDouble(cursor.getColumnIndexOrThrow("total_income")));
                summary.setTotalExpense(cursor.getDouble(cursor.getColumnIndexOrThrow("total_expense")));
                summary.setBalance(summary.getTotalIncome() - summary.getTotalExpense());
                summary.setTransactionCount(cursor.getInt(cursor.getColumnIndexOrThrow("count")));
                summaryList.add(0, summary);
            }
            cursor.close();
        }
        return summaryList;
    }

    public double getTotalIncome(long startDate, long endDate) {
        return getTotalByType(DatabaseHelper.TYPE_INCOME, startDate, endDate);
    }

    public double getTotalExpense(long startDate, long endDate) {
        return getTotalByType(DatabaseHelper.TYPE_EXPENSE, startDate, endDate);
    }

    private double getTotalByType(int type, long startDate, long endDate) {
        double total = 0;
        String query = "SELECT SUM(" + DatabaseHelper.COLUMN_AMOUNT + ") FROM " + DatabaseHelper.TABLE_TRANSACTIONS +
                " WHERE " + DatabaseHelper.COLUMN_TYPE + "=? " +
                "AND " + DatabaseHelper.COLUMN_DATE + " >= ? " +
                "AND " + DatabaseHelper.COLUMN_DATE + " <= ?";

        Cursor cursor = getDatabase().rawQuery(query, new String[]{
                String.valueOf(type),
                String.valueOf(startDate),
                String.valueOf(endDate)
        });

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }
        return total;
    }
}
