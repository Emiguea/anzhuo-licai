package com.anzhuo.licai.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.anzhuo.licai.R;
import com.anzhuo.licai.controller.AccountController;
import com.anzhuo.licai.controller.StatisticsController;
import com.anzhuo.licai.data.model.Account;
import com.anzhuo.licai.data.model.StatisticsData;
import com.anzhuo.licai.ui.adapter.StatisticsAdapter;
import com.anzhuo.licai.util.DateUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ReportActivity extends AppCompatActivity {

    private TextView tvCurrentMonth;
    private Button btnPrevMonth;
    private Button btnNextMonth;
    private Spinner spinnerAccount;
    private Button btnFilter;
    private RecyclerView rvExpenseStats;
    private RecyclerView rvIncomeStats;

    private AccountController accountController;
    private StatisticsController statisticsController;
    private StatisticsAdapter expenseAdapter;
    private StatisticsAdapter incomeAdapter;

    private Calendar currentMonth;
    private List<Account> accountList;
    private long selectedAccountId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        initViews();
        initControllers();
        setupRecyclerViews();
        setupClickListeners();

        currentMonth = Calendar.getInstance();
        updateMonthDisplay();
        loadAccounts();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.report);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvCurrentMonth = findViewById(R.id.tv_current_month);
        btnPrevMonth = findViewById(R.id.btn_prev_month);
        btnNextMonth = findViewById(R.id.btn_next_month);
        spinnerAccount = findViewById(R.id.spinner_account);
        btnFilter = findViewById(R.id.btn_filter);
        rvExpenseStats = findViewById(R.id.rv_expense_stats);
        rvIncomeStats = findViewById(R.id.rv_income_stats);
    }

    private void initControllers() {
        accountController = new AccountController(this);
        statisticsController = new StatisticsController(this);
    }

    private void setupRecyclerViews() {
        expenseAdapter = new StatisticsAdapter(this);
        incomeAdapter = new StatisticsAdapter(this);

        rvExpenseStats.setLayoutManager(new LinearLayoutManager(this));
        rvIncomeStats.setLayoutManager(new LinearLayoutManager(this));

        rvExpenseStats.setAdapter(expenseAdapter);
        rvIncomeStats.setAdapter(incomeAdapter);
    }

    private void setupClickListeners() {
        btnPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            updateMonthDisplay();
            loadReportData();
        });

        btnNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            updateMonthDisplay();
            loadReportData();
        });

        btnFilter.setOnClickListener(v -> loadReportData());

        spinnerAccount.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    selectedAccountId = -1;
                } else if (position > 0 && position <= accountList.size()) {
                    selectedAccountId = accountList.get(position - 1).getId();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void updateMonthDisplay() {
        int year = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH) + 1;
        tvCurrentMonth.setText(String.format("%d年%d月", year, month));
    }

    private void loadAccounts() {
        accountList = accountController.getAllAccounts();
        
        List<String> accountNames = new ArrayList<>();
        accountNames.add("全部账户");
        for (Account account : accountList) {
            accountNames.add(account.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, accountNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccount.setAdapter(adapter);

        loadReportData();
    }

    private void loadReportData() {
        int year = currentMonth.get(Calendar.YEAR);
        int month = currentMonth.get(Calendar.MONTH);
        long startDate = DateUtil.getStartOfMonth(year, month);
        long endDate = DateUtil.getEndOfMonth(year, month);

        List<StatisticsData> expenseData;
        List<StatisticsData> incomeData;
        double totalExpense = 0;
        double totalIncome = 0;

        if (selectedAccountId > 0) {
            List<StatisticsData> accountData = statisticsController.getByAccount(startDate, endDate);
            expenseData = new ArrayList<>();
            incomeData = new ArrayList<>();
            
            for (StatisticsData data : accountData) {
                if (data.getAccount() != null && data.getAccount().getId() == selectedAccountId) {
                    if (data.getExpense() > 0) {
                        expenseData.add(data);
                        totalExpense += data.getExpense();
                    }
                    if (data.getIncome() > 0) {
                        incomeData.add(data);
                        totalIncome += data.getIncome();
                    }
                }
            }
        } else {
            expenseData = statisticsController.getExpenseByCategory(startDate, endDate);
            incomeData = statisticsController.getIncomeByCategory(startDate, endDate);
            
            for (StatisticsData data : expenseData) {
                totalExpense += data.getExpense();
            }
            for (StatisticsData data : incomeData) {
                totalIncome += data.getIncome();
            }
        }

        expenseAdapter.setData(expenseData, totalExpense);
        incomeAdapter.setData(incomeData, totalIncome);
    }
}
