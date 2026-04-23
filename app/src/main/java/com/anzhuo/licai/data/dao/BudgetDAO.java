package com.anzhuo.licai.data.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Budget;
import com.anzhuo.licai.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class BudgetDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;
    private CategoryDAO categoryDAO;
    private TransactionDAO transactionDAO;

    public BudgetDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
        categoryDAO = new CategoryDAO(context);
        transactionDAO = new TransactionDAO(context);
    }

    private SQLiteDatabase getDatabase() {
        if (database == null || !database.isOpen()) {
            database = dbHelper.getWritableDatabase();
        }
        return database;
    }

    public long insert(Budget budget) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CATEGORY_ID, budget.getCategoryId());
        values.put(DatabaseHelper.COLUMN_AMOUNT, budget.getAmount());
        values.put(DatabaseHelper.COLUMN_MONTH, budget.getMonth());
        values.put(DatabaseHelper.COLUMN_CREATED_AT, System.currentTimeMillis());
        values.put(DatabaseHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        return getDatabase().insert(DatabaseHelper.TABLE_BUDGETS, null, values);
    }

    public int update(Budget budget) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CATEGORY_ID, budget.getCategoryId());
        values.put(DatabaseHelper.COLUMN_AMOUNT, budget.getAmount());
        values.put(DatabaseHelper.COLUMN_MONTH, budget.getMonth());
        values.put(DatabaseHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        return getDatabase().update(DatabaseHelper.TABLE_BUDGETS, values,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(budget.getId())});
    }

    public int delete(long id) {
        return getDatabase().delete(DatabaseHelper.TABLE_BUDGETS,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public Budget getById(long id) {
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_BUDGETS, null,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Budget budget = null;
        if (cursor != null && cursor.moveToFirst()) {
            budget = cursorToBudget(cursor);
            cursor.close();
        }
        return budget;
    }

    public List<Budget> getByMonth(String month) {
        List<Budget> budgets = new ArrayList<>();
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_BUDGETS, null,
                DatabaseHelper.COLUMN_MONTH + "=?",
                new String[]{month}, null, null,
                DatabaseHelper.COLUMN_CREATED_AT + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                budgets.add(cursorToBudget(cursor));
            }
            cursor.close();
        }
        return budgets;
    }

    public Budget getByCategoryAndMonth(long categoryId, String month) {
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_BUDGETS, null,
                DatabaseHelper.COLUMN_CATEGORY_ID + "=? AND " + DatabaseHelper.COLUMN_MONTH + "=?",
                new String[]{String.valueOf(categoryId), month}, null, null, null);
        Budget budget = null;
        if (cursor != null && cursor.moveToFirst()) {
            budget = cursorToBudget(cursor);
            cursor.close();
        }
        return budget;
    }

    public Budget getTotalBudget(String month) {
        return getByCategoryAndMonth(0, month);
    }

    public double calculateUsedAmount(long categoryId, long startDate, long endDate) {
        if (categoryId == 0) {
            return transactionDAO.getTotalAmount(DatabaseHelper.TYPE_EXPENSE, startDate, endDate);
        } else {
            return transactionDAO.getTotalAmount(DatabaseHelper.TYPE_EXPENSE, startDate, endDate, -1, categoryId);
        }
    }

    private Budget cursorToBudget(Cursor cursor) {
        Budget budget = new Budget();
        budget.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        budget.setCategoryId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ID)));
        budget.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT)));
        budget.setMonth(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTH)));
        budget.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CREATED_AT)));
        budget.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UPDATED_AT)));

        if (budget.getCategoryId() > 0) {
            Category category = categoryDAO.getById(budget.getCategoryId());
            budget.setCategory(category);
        }

        return budget;
    }
}
