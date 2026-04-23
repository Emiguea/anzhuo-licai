package com.anzhuo.licai.ui.activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.anzhuo.licai.R;
import com.anzhuo.licai.controller.BudgetController;
import com.anzhuo.licai.controller.CategoryController;
import com.anzhuo.licai.data.model.Budget;
import com.anzhuo.licai.data.model.Category;
import com.anzhuo.licai.ui.adapter.StatisticsAdapter;
import com.anzhuo.licai.util.MoneyUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private TextView tvTotalBudget;
    private ProgressBar progressBarTotal;
    private TextView tvUsedAmount;
    private TextView tvRemainingAmount;
    private RecyclerView rvBudgetList;
    private FloatingActionButton fabAddBudget;

    private BudgetController budgetController;
    private CategoryController categoryController;
    private StatisticsAdapter statisticsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        initViews();
        initControllers();
        setupRecyclerView();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBudgetData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.budget);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTotalBudget = findViewById(R.id.tv_total_budget);
        progressBarTotal = findViewById(R.id.progress_bar_total);
        tvUsedAmount = findViewById(R.id.tv_used_amount);
        tvRemainingAmount = findViewById(R.id.tv_remaining_amount);
        rvBudgetList = findViewById(R.id.rv_budget_list);
        fabAddBudget = findViewById(R.id.fab_add_budget);
    }

    private void initControllers() {
        budgetController = new BudgetController(this);
        categoryController = new CategoryController(this);
    }

    private void setupRecyclerView() {
        statisticsAdapter = new StatisticsAdapter(this);
        rvBudgetList.setLayoutManager(new LinearLayoutManager(this));
        rvBudgetList.setAdapter(statisticsAdapter);
    }

    private void setupClickListeners() {
        fabAddBudget.setOnClickListener(v -> showAddBudgetDialog());
    }

    private void loadBudgetData() {
        Budget totalBudget = budgetController.getTotalBudgetThisMonth();
        
        if (totalBudget != null) {
            tvTotalBudget.setText(MoneyUtil.formatWithSymbol(totalBudget.getAmount()));
            tvUsedAmount.setText(MoneyUtil.formatWithSymbol(totalBudget.getUsedAmount()));
            tvRemainingAmount.setText(MoneyUtil.formatWithSymbol(totalBudget.getRemainingAmount()));
            
            int progress = (int) Math.min(totalBudget.getUsagePercentage(), 100);
            progressBarTotal.setProgress(progress);
            
            if (totalBudget.isExceeded()) {
                progressBarTotal.setProgressTintList(getColorStateList(R.color.expense_color));
            } else if (totalBudget.isWarning()) {
                progressBarTotal.setProgressTintList(getColorStateList(R.color.accent));
            } else {
                progressBarTotal.setProgressTintList(getColorStateList(R.color.primary));
            }
        }

        List<Budget> categoryBudgets = budgetController.getBudgetsThisMonth();
        List<com.anzhuo.licai.data.model.StatisticsData> dataList = new ArrayList<>();
        double totalAmount = 0;

        for (Budget budget : categoryBudgets) {
            if (budget.getCategoryId() == 0) continue;
            
            com.anzhuo.licai.data.model.StatisticsData data = new com.anzhuo.licai.data.model.StatisticsData();
            data.setCategory(budget.getCategory());
            data.setLabel(budget.getCategory() != null ? budget.getCategory().getName() : "未知");
            data.setExpense(budget.getUsedAmount());
            dataList.add(data);
            totalAmount += budget.getUsedAmount();
        }

        statisticsAdapter.setData(dataList, totalAmount);
    }

    private void showAddBudgetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.budget_setting);

        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_add_budget, null);
        Spinner spinnerCategory = view.findViewById(R.id.spinner_category);
        EditText etBudgetAmount = view.findViewById(R.id.et_budget_amount);

        List<Category> expenseCategories = categoryController.getExpenseCategories();
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("总预算（全部分类）");
        for (Category category : expenseCategories) {
            categoryNames.add(category.getName());
        }

        android.widget.ArrayAdapter<String> categoryAdapter = new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        builder.setView(view);
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            int categoryIndex = spinnerCategory.getSelectedItemPosition();
            String amountStr = etBudgetAmount.getText().toString().trim();
            
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "请输入预算金额", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    Toast.makeText(this, "预算金额必须大于0", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "请输入有效的金额", Toast.LENGTH_SHORT).show();
                return;
            }

            long categoryId = 0;
            if (categoryIndex > 0 && categoryIndex <= expenseCategories.size()) {
                categoryId = expenseCategories.get(categoryIndex - 1).getId();
            }

            String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

            Budget existingBudget = budgetController.getBudgetByCategoryThisMonth(categoryId);
            if (existingBudget != null) {
                existingBudget.setAmount(amount);
                boolean success = budgetController.updateBudget(existingBudget);
                if (success) {
                    Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
                    loadBudgetData();
                } else {
                    Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
                }
            } else {
                Budget budget = new Budget();
                budget.setCategoryId(categoryId);
                budget.setAmount(amount);
                budget.setMonth(currentMonth);

                boolean success = budgetController.addBudget(budget);
                if (success) {
                    Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
                    loadBudgetData();
                } else {
                    Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }
}
