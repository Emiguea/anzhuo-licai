package com.anzhuo.licai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.anzhuo.licai.R;
import com.anzhuo.licai.controller.AccountController;
import com.anzhuo.licai.controller.StatisticsController;
import com.anzhuo.licai.controller.TransactionController;
import com.anzhuo.licai.data.model.Transaction;
import com.anzhuo.licai.ui.activity.AddTransactionActivity;
import com.anzhuo.licai.ui.adapter.TransactionAdapter;
import com.anzhuo.licai.util.DateUtil;
import com.anzhuo.licai.util.MoneyUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvTotalBalance;
    private TextView tvThisMonthIncome;
    private TextView tvThisMonthExpense;
    private TextView tvCurrentMonth;
    private Button btnPrevMonth;
    private Button btnNextMonth;
    private RecyclerView rvTransactions;
    private FloatingActionButton fabAdd;

    private AccountController accountController;
    private StatisticsController statisticsController;
    private TransactionController transactionController;
    private TransactionAdapter transactionAdapter;

    private Calendar currentMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initControllers();
        setupRecyclerView();
        setupClickListeners();
        
        currentMonth = Calendar.getInstance();
        updateMonthDisplay();
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
        }

        tvTotalBalance = findViewById(R.id.tv_total_balance);
        tvThisMonthIncome = findViewById(R.id.tv_this_month_income);
        tvThisMonthExpense = findViewById(R.id.tv_this_month_expense);
        tvCurrentMonth = findViewById(R.id.tv_current_month);
        btnPrevMonth = findViewById(R.id.btn_prev_month);
        btnNextMonth = findViewById(R.id.btn_next_month);
        rvTransactions = findViewById(R.id.rv_transactions);
        fabAdd = findViewById(R.id.fab_add);
    }

    private void initControllers() {
        accountController = new AccountController(this);
        statisticsController = new StatisticsController(this);
        transactionController = new TransactionController(this);
    }

    private void setupRecyclerView() {
        transactionAdapter = new TransactionAdapter(this);
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(transactionAdapter);

        transactionAdapter.setOnItemClickListener(new TransactionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Transaction transaction) {
                Toast.makeText(MainActivity.this, 
                        "点击了: " + (transaction.getCategory() != null ? transaction.getCategory().getName() : "转账"), 
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemLongClick(Transaction transaction) {
                Toast.makeText(MainActivity.this, "长按了交易记录", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddTransactionActivity.class));
        });

        btnPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            updateMonthDisplay();
            loadData();
        });

        btnNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            updateMonthDisplay();
            loadData();
        });
    }

    private void updateMonthDisplay() {
        int year = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH) + 1;
        tvCurrentMonth.setText(String.format("%d年%d月", year, month));
    }

    private void loadData() {
        double totalBalance = accountController.getTotalBalance();
        tvTotalBalance.setText(MoneyUtil.formatWithSymbol(totalBalance));

        double income = statisticsController.getThisMonthIncome();
        double expense = statisticsController.getThisMonthExpense();
        tvThisMonthIncome.setText("+" + MoneyUtil.formatWithSymbol(income));
        tvThisMonthExpense.setText("-" + MoneyUtil.formatWithSymbol(expense));

        loadTransactions();
    }

    private void loadTransactions() {
        int year = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH);
        
        long startDate = DateUtil.getStartOfMonth(year, month);
        long endDate = DateUtil.getEndOfMonth(year, month);

        List<Transaction> transactions = transactionController.getTransactionsByDateRange(startDate, endDate);
        transactionAdapter.setTransactions(transactions);
    }
}
