package com.anzhuo.licai.data.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Account;

import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public AccountDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    private SQLiteDatabase getDatabase() {
        if (database == null || !database.isOpen()) {
            database = dbHelper.getWritableDatabase();
        }
        return database;
    }

    public long insert(Account account) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, account.getName());
        values.put(DatabaseHelper.COLUMN_TYPE, account.getType());
        values.put(DatabaseHelper.COLUMN_BALANCE, account.getBalance());
        values.put(DatabaseHelper.COLUMN_INITIAL_BALANCE, account.getInitialBalance());
        values.put(DatabaseHelper.COLUMN_ICON, account.getIcon());
        values.put(DatabaseHelper.COLUMN_COLOR, account.getColor());
        values.put(DatabaseHelper.COLUMN_CREATED_AT, System.currentTimeMillis());
        values.put(DatabaseHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        return getDatabase().insert(DatabaseHelper.TABLE_ACCOUNTS, null, values);
    }

    public int update(Account account) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, account.getName());
        values.put(DatabaseHelper.COLUMN_TYPE, account.getType());
        values.put(DatabaseHelper.COLUMN_BALANCE, account.getBalance());
        values.put(DatabaseHelper.COLUMN_INITIAL_BALANCE, account.getInitialBalance());
        values.put(DatabaseHelper.COLUMN_ICON, account.getIcon());
        values.put(DatabaseHelper.COLUMN_COLOR, account.getColor());
        values.put(DatabaseHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        return getDatabase().update(DatabaseHelper.TABLE_ACCOUNTS, values,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(account.getId())});
    }

    public int delete(long id) {
        return getDatabase().delete(DatabaseHelper.TABLE_ACCOUNTS,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public Account getById(long id) {
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_ACCOUNTS, null,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Account account = null;
        if (cursor != null && cursor.moveToFirst()) {
            account = cursorToAccount(cursor);
            cursor.close();
        }
        return account;
    }

    public List<Account> getAll() {
        List<Account> accounts = new ArrayList<>();
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_ACCOUNTS, null,
                null, null, null, null,
                DatabaseHelper.COLUMN_SORT_ORDER + " ASC, " + DatabaseHelper.COLUMN_CREATED_AT + " DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                accounts.add(cursorToAccount(cursor));
            }
            cursor.close();
        }
        return accounts;
    }

    public double getTotalBalance() {
        double total = 0;
        Cursor cursor = getDatabase().rawQuery(
                "SELECT SUM(" + DatabaseHelper.COLUMN_BALANCE + ") FROM " + DatabaseHelper.TABLE_ACCOUNTS, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }
        return total;
    }

    public int getCount() {
        int count = 0;
        Cursor cursor = getDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_ACCOUNTS, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    private Account cursorToAccount(Cursor cursor) {
        Account account = new Account();
        account.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        account.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)));
        account.setType(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)));
        account.setBalance(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BALANCE)));
        account.setInitialBalance(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INITIAL_BALANCE)));
        account.setIcon(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ICON)));
        account.setColor(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COLOR)));
        account.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CREATED_AT)));
        account.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UPDATED_AT)));
        return account;
    }
}
