package com.anzhuo.licai.data.model;

public class StatisticsData {
    private String label;
    private double income;
    private double expense;
    private double balance;
    private long count;

    private Category category;
    private Account account;

    public StatisticsData() {
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public double getIncome() {
        return income;
    }

    public void setIncome(double income) {
        this.income = income;
    }

    public double getExpense() {
        return expense;
    }

    public void setExpense(double expense) {
        this.expense = expense;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public double getValue() {
        if (income > 0) return income;
        if (expense > 0) return expense;
        return balance;
    }

    public int getColor() {
        if (category != null) {
            return category.getColor();
        }
        if (account != null) {
            return account.getColor();
        }
        return 0xFF607D8B;
    }
}
