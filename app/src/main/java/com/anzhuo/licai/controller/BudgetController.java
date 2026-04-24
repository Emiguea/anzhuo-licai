package com.anzhuo.licai.controller;

import android.content.Context;

import com.anzhuo.licai.data.dao.BudgetDAO;
import com.anzhuo.licai.data.model.Budget;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BudgetController {
    private BudgetDAO budgetDAO;

    public BudgetController(Context context) {
        budgetDAO = new BudgetDAO(context);
    }

    public boolean addBudget(Budget budget) {
        long id = budgetDAO.insert(budget);
        return id > 0;
    }

    public boolean updateBudget(Budget budget) {
        int result = budgetDAO.update(budget);
        return result > 0;
    }

    public boolean deleteBudget(long id) {
        int result = budgetDAO.delete(id);
        return result > 0;
    }

    public Budget getBudgetById(long id) {
        return budgetDAO.getById(id);
    }

    public List<Budget> getBudgetsThisMonth() {
        String month = getCurrentMonth();
        List<Budget> budgets = budgetDAO.getByMonth(month);
        
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        for (Budget budget : budgets) {
            double usedAmount = budgetDAO.calculateUsedAmount(budget.getCategoryId(), startDate, endDate);
            budget.setUsedAmount(usedAmount);
        }
        
        return budgets;
    }

    public Budget getTotalBudgetThisMonth() {
        String month = getCurrentMonth();
        Budget budget = budgetDAO.getTotalBudget(month);
        
        if (budget == null) {
            return null;
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        double usedAmount = budgetDAO.calculateUsedAmount(0, startDate, endDate);
        budget.setUsedAmount(usedAmount);
        
        return budget;
    }

    public Budget getBudgetByCategoryThisMonth(long categoryId) {
        String month = getCurrentMonth();
        Budget budget = budgetDAO.getByCategoryAndMonth(categoryId, month);
        
        if (budget == null) {
            return null;
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        long startDate = calendar.getTimeInMillis();
        
        calendar.add(Calendar.MONTH, 1);
        long endDate = calendar.getTimeInMillis();
        
        double usedAmount = budgetDAO.calculateUsedAmount(categoryId, startDate, endDate);
        budget.setUsedAmount(usedAmount);
        
        return budget;
    }

    public boolean checkBudgetWarning(long categoryId) {
        Budget budget = getBudgetByCategoryThisMonth(categoryId);
        if (budget == null) {
            return false;
        }
        return budget.isWarning();
    }

    public boolean checkBudgetExceeded(long categoryId) {
        Budget budget = getBudgetByCategoryThisMonth(categoryId);
        if (budget == null) {
            return false;
        }
        return budget.isExceeded();
    }

    private String getCurrentMonth() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        return sdf.format(Calendar.getInstance().getTime());
    }
}
