package com.anzhuo.licai.data.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Account;
import com.anzhuo.licai.data.model.Category;
import com.anzhuo.licai.data.model.Transaction;

import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;
    private AccountDAO accountDAO;
    private CategoryDAO categoryDAO;

    public TransactionDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
        accountDAO = new AccountDAO(context);
        categoryDAO = new CategoryDAO(context);
    }

    private SQLiteDatabase getDatabase() {
        if (database == null || !database.isOpen()) {
            database = dbHelper.getWritableDatabase();
        }
        return database;
    }

    public long insert(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TYPE, transaction.getType());
        values.put(DatabaseHelper.COLUMN_AMOUNT, transaction.getAmount());
        values.put(DatabaseHelper.COLUMN_CATEGORY_ID, transaction.getCategoryId());
        values.put(DatabaseHelper.COLUMN_ACCOUNT_ID, transaction.getAccountId());
        values.put(DatabaseHelper.COLUMN_TO_ACCOUNT_ID, transaction.getToAccountId());
        values.put(DatabaseHelper.COLUMN_DATE, transaction.getDate());
        values.put(DatabaseHelper.COLUMN_REMARK, transaction.getRemark());
        values.put(DatabaseHelper.COLUMN_CREATED_AT, System.currentTimeMillis());
        values.put(DatabaseHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        return getDatabase().insert(DatabaseHelper.TABLE_TRANSACTIONS, null, values);
    }

    public int update(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TYPE, transaction.getType());
        values.put(DatabaseHelper.COLUMN_AMOUNT, transaction.getAmount());
        values.put(DatabaseHelper.COLUMN_CATEGORY_ID, transaction.getCategoryId());
        values.put(DatabaseHelper.COLUMN_ACCOUNT_ID, transaction.getAccountId());
        values.put(DatabaseHelper.COLUMN_TO_ACCOUNT_ID, transaction.getToAccountId());
        values.put(DatabaseHelper.COLUMN_DATE, transaction.getDate());
        values.put(DatabaseHelper.COLUMN_REMARK, transaction.getRemark());
        values.put(DatabaseHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        return getDatabase().update(DatabaseHelper.TABLE_TRANSACTIONS, values,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(transaction.getId())});
    }

    public int delete(long id) {
        return getDatabase().delete(DatabaseHelper.TABLE_TRANSACTIONS,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public Transaction getById(long id) {
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_TRANSACTIONS, null,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Transaction transaction = null;
        if (cursor != null && cursor.moveToFirst()) {
            transaction = cursorToTransaction(cursor);
            cursor.close();
        }
        return transaction;
    }

    public List<Transaction> getByDateRange(long startDate, long endDate) {
        return getByDateRange(startDate, endDate, -1, -1, -1);
    }

    public List<Transaction> getByDateRange(long startDate, long endDate, int type, long accountId, long categoryId) {
        List<Transaction> transactions = new ArrayList<>();
        
        StringBuilder selection = new StringBuilder(DatabaseHelper.COLUMN_DATE + " >= ? AND " + DatabaseHelper.COLUMN_DATE + " <= ?");
        List<String> selectionArgs = new ArrayList<>();
        selectionArgs.add(String.valueOf(startDate));
        selectionArgs.add(String.valueOf(endDate));

        if (type > 0) {
            selection.append(" AND ").append(DatabaseHelper.COLUMN_TYPE).append("=?");
            selectionArgs.add(String.valueOf(type));
        }
        if (accountId > 0) {
            selection.append(" AND (").append(DatabaseHelper.COLUMN_ACCOUNT_ID).append("=? OR ").append(DatabaseHelper.COLUMN_TO_ACCOUNT_ID).append("=?)");
            selectionArgs.add(String.valueOf(accountId));
            selectionArgs.add(String.valueOf(accountId));
        }
        if (categoryId > 0) {
            selection.append(" AND ").append(DatabaseHelper.COLUMN_CATEGORY_ID).append("=?");
            selectionArgs.add(String.valueOf(categoryId));
        }

        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_TRANSACTIONS, null,
                selection.toString(),
                selectionArgs.toArray(new String[0]), null, null,
                DatabaseHelper.COLUMN_DATE + " DESC");
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                transactions.add(cursorToTransaction(cursor));
            }
            cursor.close();
        }
        return transactions;
    }

    public List<Transaction> getByAccount(long accountId) {
        List<Transaction> transactions = new ArrayList<>();
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_TRANSACTIONS, null,
                DatabaseHelper.COLUMN_ACCOUNT_ID + "=? OR " + DatabaseHelper.COLUMN_TO_ACCOUNT_ID + "=?",
                new String[]{String.valueOf(accountId), String.valueOf(accountId)},
                null, null, DatabaseHelper.COLUMN_DATE + " DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                transactions.add(cursorToTransaction(cursor));
            }
            cursor.close();
        }
        return transactions;
    }

    public double getTotalAmount(int type, long startDate, long endDate) {
        return getTotalAmount(type, startDate, endDate, -1, -1);
    }

    public double getTotalAmount(int type, long startDate, long endDate, long accountId, long categoryId) {
        double total = 0;
        
        StringBuilder selection = new StringBuilder(DatabaseHelper.COLUMN_TYPE + "=? AND " + DatabaseHelper.COLUMN_DATE + " >= ? AND " + DatabaseHelper.COLUMN_DATE + " <= ?");
        List<String> selectionArgs = new ArrayList<>();
        selectionArgs.add(String.valueOf(type));
        selectionArgs.add(String.valueOf(startDate));
        selectionArgs.add(String.valueOf(endDate));

        if (accountId > 0) {
            selection.append(" AND ").append(DatabaseHelper.COLUMN_ACCOUNT_ID).append("=?");
            selectionArgs.add(String.valueOf(accountId));
        }
        if (categoryId > 0) {
            selection.append(" AND ").append(DatabaseHelper.COLUMN_CATEGORY_ID).append("=?");
            selectionArgs.add(String.valueOf(categoryId));
        }

        Cursor cursor = getDatabase().rawQuery(
                "SELECT SUM(" + DatabaseHelper.COLUMN_AMOUNT + ") FROM " + DatabaseHelper.TABLE_TRANSACTIONS + 
                " WHERE " + selection.toString(),
                selectionArgs.toArray(new String[0]));
        
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }
        return total;
    }

    public int getCountByDateRange(long startDate, long endDate) {
        int count = 0;
        Cursor cursor = getDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_TRANSACTIONS +
                " WHERE " + DatabaseHelper.COLUMN_DATE + " >= ? AND " + DatabaseHelper.COLUMN_DATE + " <= ?",
                new String[]{String.valueOf(startDate), String.valueOf(endDate)});
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    private Transaction cursorToTransaction(Cursor cursor) {
        Transaction transaction = new Transaction();
        transaction.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        transaction.setType(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)));
        transaction.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AMOUNT)));
        transaction.setCategoryId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ID)));
        transaction.setAccountId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ACCOUNT_ID)));
        transaction.setToAccountId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TO_ACCOUNT_ID)));
        transaction.setDate(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)));
        transaction.setRemark(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_REMARK)));
        transaction.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CREATED_AT)));
        transaction.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UPDATED_AT)));

        if (transaction.getCategoryId() > 0) {
            transaction.setCategory(categoryDAO.getById(transaction.getCategoryId()));
        }
        if (transaction.getAccountId() > 0) {
            transaction.setAccount(accountDAO.getById(transaction.getAccountId()));
        }
        if (transaction.getToAccountId() > 0) {
            transaction.setToAccount(accountDAO.getById(transaction.getToAccountId()));
        }

        return transaction;
    }
}
