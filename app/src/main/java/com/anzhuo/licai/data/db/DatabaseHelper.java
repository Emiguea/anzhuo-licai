package com.anzhuo.licai.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "licai.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ACCOUNTS = "accounts";
    public static final String TABLE_CATEGORIES = "categories";
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String TABLE_BUDGETS = "budgets";

    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_BALANCE = "balance";
    public static final String COLUMN_INITIAL_BALANCE = "initial_balance";
    public static final String COLUMN_ICON = "icon";
    public static final String COLUMN_COLOR = "color";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String COLUMN_UPDATED_AT = "updated_at";
    
    public static final String COLUMN_SORT_ORDER = "sort_order";
    public static final String COLUMN_IS_DEFAULT = "is_default";

    public static final String COLUMN_AMOUNT = "amount";
    public static final String COLUMN_CATEGORY_ID = "category_id";
    public static final String COLUMN_ACCOUNT_ID = "account_id";
    public static final String COLUMN_TO_ACCOUNT_ID = "to_account_id";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_REMARK = "remark";

    public static final String COLUMN_MONTH = "month";

    public static final int TYPE_INCOME = 1;
    public static final int TYPE_EXPENSE = 2;
    public static final int TYPE_TRANSFER = 3;

    public static final int ACCOUNT_TYPE_CASH = 1;
    public static final int ACCOUNT_TYPE_BANK_CARD = 2;
    public static final int ACCOUNT_TYPE_CREDIT_CARD = 3;
    public static final int ACCOUNT_TYPE_ALIPAY = 4;
    public static final int ACCOUNT_TYPE_WECHAT = 5;
    public static final int ACCOUNT_TYPE_OTHER = 6;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createAccountsTable(db);
        createCategoriesTable(db);
        createTransactionsTable(db);
        createBudgetsTable(db);
        insertDefaultData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACCOUNTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGETS);
        onCreate(db);
    }

    private void createAccountsTable(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_ACCOUNTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_TYPE + " INTEGER NOT NULL DEFAULT " + ACCOUNT_TYPE_CASH + ", "
                + COLUMN_BALANCE + " REAL NOT NULL DEFAULT 0, "
                + COLUMN_INITIAL_BALANCE + " REAL NOT NULL DEFAULT 0, "
                + COLUMN_ICON + " TEXT, "
                + COLUMN_COLOR + " INTEGER, "
                + COLUMN_CREATED_AT + " INTEGER, "
                + COLUMN_UPDATED_AT + " INTEGER"
                + ")";
        db.execSQL(createTable);
    }

    private void createCategoriesTable(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_CATEGORIES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_TYPE + " INTEGER NOT NULL, "
                + COLUMN_ICON + " TEXT, "
                + COLUMN_COLOR + " INTEGER, "
                + COLUMN_SORT_ORDER + " INTEGER DEFAULT 0, "
                + COLUMN_IS_DEFAULT + " INTEGER DEFAULT 0"
                + ")";
        db.execSQL(createTable);
    }

    private void createTransactionsTable(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TYPE + " INTEGER NOT NULL, "
                + COLUMN_AMOUNT + " REAL NOT NULL DEFAULT 0, "
                + COLUMN_CATEGORY_ID + " INTEGER, "
                + COLUMN_ACCOUNT_ID + " INTEGER NOT NULL, "
                + COLUMN_TO_ACCOUNT_ID + " INTEGER, "
                + COLUMN_DATE + " INTEGER NOT NULL, "
                + COLUMN_REMARK + " TEXT, "
                + COLUMN_CREATED_AT + " INTEGER, "
                + COLUMN_UPDATED_AT + " INTEGER, "
                + "FOREIGN KEY (" + COLUMN_ACCOUNT_ID + ") REFERENCES " + TABLE_ACCOUNTS + "(" + COLUMN_ID + "), "
                + "FOREIGN KEY (" + COLUMN_TO_ACCOUNT_ID + ") REFERENCES " + TABLE_ACCOUNTS + "(" + COLUMN_ID + "), "
                + "FOREIGN KEY (" + COLUMN_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COLUMN_ID + ")"
                + ")";
        db.execSQL(createTable);

        db.execSQL("CREATE INDEX idx_transactions_date ON " + TABLE_TRANSACTIONS + "(" + COLUMN_DATE + ")");
        db.execSQL("CREATE INDEX idx_transactions_account ON " + TABLE_TRANSACTIONS + "(" + COLUMN_ACCOUNT_ID + ")");
        db.execSQL("CREATE INDEX idx_transactions_type ON " + TABLE_TRANSACTIONS + "(" + COLUMN_TYPE + ")");
    }

    private void createBudgetsTable(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BUDGETS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_CATEGORY_ID + " INTEGER, "
                + COLUMN_AMOUNT + " REAL NOT NULL DEFAULT 0, "
                + COLUMN_MONTH + " TEXT NOT NULL, "
                + COLUMN_CREATED_AT + " INTEGER, "
                + COLUMN_UPDATED_AT + " INTEGER, "
                + "FOREIGN KEY (" + COLUMN_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COLUMN_ID + ")"
                + ")";
        db.execSQL(createTable);
    }

    private void insertDefaultData(SQLiteDatabase db) {
        insertDefaultAccounts(db);
        insertDefaultCategories(db);
    }

    private void insertDefaultAccounts(SQLiteDatabase db) {
        long currentTime = System.currentTimeMillis();
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, "现金");
        values.put(COLUMN_TYPE, ACCOUNT_TYPE_CASH);
        values.put(COLUMN_BALANCE, 0.0);
        values.put(COLUMN_INITIAL_BALANCE, 0.0);
        values.put(COLUMN_ICON, "ic_cash");
        values.put(COLUMN_COLOR, 0xFF4CAF50);
        values.put(COLUMN_CREATED_AT, currentTime);
        values.put(COLUMN_UPDATED_AT, currentTime);
        db.insert(TABLE_ACCOUNTS, null, values);

        values.clear();
        values.put(COLUMN_NAME, "银行卡");
        values.put(COLUMN_TYPE, ACCOUNT_TYPE_BANK_CARD);
        values.put(COLUMN_BALANCE, 0.0);
        values.put(COLUMN_INITIAL_BALANCE, 0.0);
        values.put(COLUMN_ICON, "ic_bank");
        values.put(COLUMN_COLOR, 0xFF2196F3);
        values.put(COLUMN_CREATED_AT, currentTime);
        values.put(COLUMN_UPDATED_AT, currentTime);
        db.insert(TABLE_ACCOUNTS, null, values);

        values.clear();
        values.put(COLUMN_NAME, "支付宝");
        values.put(COLUMN_TYPE, ACCOUNT_TYPE_ALIPAY);
        values.put(COLUMN_BALANCE, 0.0);
        values.put(COLUMN_INITIAL_BALANCE, 0.0);
        values.put(COLUMN_ICON, "ic_alipay");
        values.put(COLUMN_COLOR, 0xFFFF9800);
        values.put(COLUMN_CREATED_AT, currentTime);
        values.put(COLUMN_UPDATED_AT, currentTime);
        db.insert(TABLE_ACCOUNTS, null, values);

        values.clear();
        values.put(COLUMN_NAME, "微信");
        values.put(COLUMN_TYPE, ACCOUNT_TYPE_WECHAT);
        values.put(COLUMN_BALANCE, 0.0);
        values.put(COLUMN_INITIAL_BALANCE, 0.0);
        values.put(COLUMN_ICON, "ic_wechat");
        values.put(COLUMN_COLOR, 0xFF00C853);
        values.put(COLUMN_CREATED_AT, currentTime);
        values.put(COLUMN_UPDATED_AT, currentTime);
        db.insert(TABLE_ACCOUNTS, null, values);
    }

    private void insertDefaultCategories(SQLiteDatabase db) {
        String[] expenseCategories = {"餐饮", "交通", "购物", "娱乐", "医疗", "教育", "住房", "通讯", "服饰", "美容", "运动", "旅行", "日用", "其他支出"};
        int[] expenseColors = {0xFFF44336, 0xFFFF9800, 0xFF9C27B0, 0xFF673AB7, 0xFFE91E63, 0xFF00BCD4, 0xFF795548, 0xFF607D8B, 0xFFE91E63, 0xFF9C27B0, 0xFF4CAF50, 0xFF2196F3, 0xFFFF5722, 0xFF9E9E9E};
        
        for (int i = 0; i < expenseCategories.length; i++) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, expenseCategories[i]);
            values.put(COLUMN_TYPE, TYPE_EXPENSE);
            values.put(COLUMN_ICON, "ic_category_" + (i + 1));
            values.put(COLUMN_COLOR, expenseColors[i]);
            values.put(COLUMN_SORT_ORDER, i);
            values.put(COLUMN_IS_DEFAULT, 1);
            db.insert(TABLE_CATEGORIES, null, values);
        }

        String[] incomeCategories = {"工资", "奖金", "投资", "兼职", "红包", "其他收入"};
        int[] incomeColors = {0xFF4CAF50, 0xFFFF9800, 0xFF2196F3, 0xFF9C27B0, 0xFFE91E63, 0xFF9E9E9E};
        
        for (int i = 0; i < incomeCategories.length; i++) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, incomeCategories[i]);
            values.put(COLUMN_TYPE, TYPE_INCOME);
            values.put(COLUMN_ICON, "ic_income_" + (i + 1));
            values.put(COLUMN_COLOR, incomeColors[i]);
            values.put(COLUMN_SORT_ORDER, i);
            values.put(COLUMN_IS_DEFAULT, 1);
            db.insert(TABLE_CATEGORIES, null, values);
        }
    }
}
