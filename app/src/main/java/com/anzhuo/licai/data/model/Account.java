package com.anzhuo.licai.data.model;

import com.anzhuo.licai.data.db.DatabaseHelper;

public class Account {
    private long id;
    private String name;
    private int type;
    private double balance;
    private double initialBalance;
    private String icon;
    private int color;
    private long createdAt;
    private long updatedAt;

    public Account() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getTypeText() {
        switch (type) {
            case DatabaseHelper.ACCOUNT_TYPE_CASH:
                return "现金";
            case DatabaseHelper.ACCOUNT_TYPE_BANK_CARD:
                return "银行卡";
            case DatabaseHelper.ACCOUNT_TYPE_CREDIT_CARD:
                return "信用卡";
            case DatabaseHelper.ACCOUNT_TYPE_ALIPAY:
                return "支付宝";
            case DatabaseHelper.ACCOUNT_TYPE_WECHAT:
                return "微信";
            default:
                return "其他";
        }
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public double getInitialBalance() {
        return initialBalance;
    }

    public void setInitialBalance(double initialBalance) {
        this.initialBalance = initialBalance;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
