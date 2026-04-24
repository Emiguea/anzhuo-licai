package com.anzhuo.licai.controller;

import android.content.Context;

import com.anzhuo.licai.data.dao.CategoryDAO;
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Category;

import java.util.List;

public class CategoryController {
    private CategoryDAO categoryDAO;

    public CategoryController(Context context) {
        categoryDAO = new CategoryDAO(context);
    }

    public boolean addCategory(Category category) {
        long id = categoryDAO.insert(category);
        return id > 0;
    }

    public boolean updateCategory(Category category) {
        int result = categoryDAO.update(category);
        return result > 0;
    }

    public boolean deleteCategory(long id) {
        int result = categoryDAO.delete(id);
        return result > 0;
    }

    public Category getCategoryById(long id) {
        return categoryDAO.getById(id);
    }

    public List<Category> getIncomeCategories() {
        return categoryDAO.getByType(DatabaseHelper.TYPE_INCOME);
    }

    public List<Category> getExpenseCategories() {
        return categoryDAO.getByType(DatabaseHelper.TYPE_EXPENSE);
    }

    public List<Category> getAllCategories() {
        return categoryDAO.getAll();
    }

    public Category getDefaultIncomeCategory() {
        return categoryDAO.getFirstByType(DatabaseHelper.TYPE_INCOME);
    }

    public Category getDefaultExpenseCategory() {
        return categoryDAO.getFirstByType(DatabaseHelper.TYPE_EXPENSE);
    }
}
