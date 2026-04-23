package com.anzhuo.licai.data.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public CategoryDAO(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    private SQLiteDatabase getDatabase() {
        if (database == null || !database.isOpen()) {
            database = dbHelper.getWritableDatabase();
        }
        return database;
    }

    public long insert(Category category) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, category.getName());
        values.put(DatabaseHelper.COLUMN_TYPE, category.getType());
        values.put(DatabaseHelper.COLUMN_ICON, category.getIcon());
        values.put(DatabaseHelper.COLUMN_COLOR, category.getColor());
        values.put(DatabaseHelper.COLUMN_SORT_ORDER, category.getSortOrder());
        values.put(DatabaseHelper.COLUMN_IS_DEFAULT, category.isDefault() ? 1 : 0);
        return getDatabase().insert(DatabaseHelper.TABLE_CATEGORIES, null, values);
    }

    public int update(Category category) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, category.getName());
        values.put(DatabaseHelper.COLUMN_TYPE, category.getType());
        values.put(DatabaseHelper.COLUMN_ICON, category.getIcon());
        values.put(DatabaseHelper.COLUMN_COLOR, category.getColor());
        values.put(DatabaseHelper.COLUMN_SORT_ORDER, category.getSortOrder());
        values.put(DatabaseHelper.COLUMN_IS_DEFAULT, category.isDefault() ? 1 : 0);
        return getDatabase().update(DatabaseHelper.TABLE_CATEGORIES, values,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(category.getId())});
    }

    public int delete(long id) {
        return getDatabase().delete(DatabaseHelper.TABLE_CATEGORIES,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public Category getById(long id) {
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_CATEGORIES, null,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Category category = null;
        if (cursor != null && cursor.moveToFirst()) {
            category = cursorToCategory(cursor);
            cursor.close();
        }
        return category;
    }

    public List<Category> getByType(int type) {
        List<Category> categories = new ArrayList<>();
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_CATEGORIES, null,
                DatabaseHelper.COLUMN_TYPE + "=?",
                new String[]{String.valueOf(type)}, null, null,
                DatabaseHelper.COLUMN_SORT_ORDER + " ASC, " + DatabaseHelper.COLUMN_ID + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                categories.add(cursorToCategory(cursor));
            }
            cursor.close();
        }
        return categories;
    }

    public List<Category> getAll() {
        List<Category> categories = new ArrayList<>();
        Cursor cursor = getDatabase().query(DatabaseHelper.TABLE_CATEGORIES, null,
                null, null, null, null,
                DatabaseHelper.COLUMN_TYPE + " ASC, " + DatabaseHelper.COLUMN_SORT_ORDER + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                categories.add(cursorToCategory(cursor));
            }
            cursor.close();
        }
        return categories;
    }

    public Category getFirstByType(int type) {
        List<Category> categories = getByType(type);
        if (!categories.isEmpty()) {
            return categories.get(0);
        }
        return null;
    }

    private Category cursorToCategory(Cursor cursor) {
        Category category = new Category();
        category.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        category.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)));
        category.setType(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)));
        category.setIcon(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ICON)));
        category.setColor(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COLOR)));
        category.setSortOrder(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SORT_ORDER)));
        category.setDefault(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IS_DEFAULT)) == 1);
        return category;
    }
}
