package com.anzhuo.licai.data.model;

public class Budget {
    private long id;
    private long categoryId;
    private double amount;
    private String month;
    private long createdAt;
    private long updatedAt;

    private Category category;
    private double usedAmount;

    public Budget() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getUsedAmount() {
        return usedAmount;
    }

    public void setUsedAmount(double usedAmount) {
        this.usedAmount = usedAmount;
    }

    public double getRemainingAmount() {
        return amount - usedAmount;
    }

    public double getUsagePercentage() {
        if (amount <= 0) return 0;
        return (usedAmount / amount) * 100;
    }

    public boolean isExceeded() {
        return usedAmount > amount;
    }

    public boolean isWarning() {
        return getUsagePercentage() >= 80 && !isExceeded();
    }
}
