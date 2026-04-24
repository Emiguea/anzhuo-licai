package com.anzhuo.licai.ui.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.anzhuo.licai.R;
import com.anzhuo.licai.controller.AccountController;
import com.anzhuo.licai.controller.CategoryController;
import com.anzhuo.licai.controller.TransactionController;
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Account;
import com.anzhuo.licai.data.model.Category;
import com.anzhuo.licai.data.model.Transaction;
import com.anzhuo.licai.ui.adapter.CategoryAdapter;
import com.anzhuo.licai.util.DateUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddTransactionActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private EditText etAmount;
    private LinearLayout llCategory;
    private RecyclerView rvCategories;
    private Spinner spinnerAccount;
    private LinearLayout llToAccount;
    private Spinner spinnerToAccount;
    private TextView tvDate;
    private EditText etRemark;
    private Button btnCancel;
    private Button btnSave;

    private AccountController accountController;
    private CategoryController categoryController;
    private TransactionController transactionController;
    private CategoryAdapter categoryAdapter;

    private List<Account> accountList;
    private int currentType = DatabaseHelper.TYPE_EXPENSE;
    private long selectedDate;
    private Account selectedAccount;
    private Account selectedToAccount;
    private Category selectedCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        initViews();
        initControllers();
        setupClickListeners();
        
        selectedDate = DateUtil.getStartOfDay();
        updateDateDisplay();
        loadAccounts();
        loadCategories();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("记账");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rgType = findViewById(R.id.rg_type);
        etAmount = findViewById(R.id.et_amount);
        llCategory = findViewById(R.id.ll_category);
        rvCategories = findViewById(R.id.rv_categories);
        spinnerAccount = findViewById(R.id.spinner_account);
        llToAccount = findViewById(R.id.ll_to_account);
        spinnerToAccount = findViewById(R.id.spinner_to_account);
        tvDate = findViewById(R.id.tv_date);
        etRemark = findViewById(R.id.et_remark);
        btnCancel = findViewById(R.id.btn_cancel);
        btnSave = findViewById(R.id.btn_save);

        rvCategories.setLayoutManager(new GridLayoutManager(this, 4));
        categoryAdapter = new CategoryAdapter(this);
        rvCategories.setAdapter(categoryAdapter);

        categoryAdapter.setOnItemClickListener((category, position) -> {
            selectedCategory = category;
        });
    }

    private void initControllers() {
        accountController = new AccountController(this);
        categoryController = new CategoryController(this);
        transactionController = new TransactionController(this);
    }

    private void setupClickListeners() {
        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_income) {
                currentType = DatabaseHelper.TYPE_INCOME;
                llCategory.setVisibility(View.VISIBLE);
                llToAccount.setVisibility(View.GONE);
                loadCategories();
            } else if (checkedId == R.id.rb_expense) {
                currentType = DatabaseHelper.TYPE_EXPENSE;
                llCategory.setVisibility(View.VISIBLE);
                llToAccount.setVisibility(View.GONE);
                loadCategories();
            } else if (checkedId == R.id.rb_transfer) {
                currentType = DatabaseHelper.TYPE_TRANSFER;
                llCategory.setVisibility(View.GONE);
                llToAccount.setVisibility(View.VISIBLE);
            }
        });

        tvDate.setOnClickListener(v -> showDatePicker());

        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveTransaction());

        spinnerAccount.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < accountList.size()) {
                    selectedAccount = accountList.get(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinnerToAccount.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < accountList.size()) {
                    selectedToAccount = accountList.get(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadAccounts() {
        accountList = accountController.getAllAccounts();
        if (accountList.isEmpty()) {
            Toast.makeText(this, "请先添加账户", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        List<String> accountNames = new ArrayList<>();
        for (Account account : accountList) {
            accountNames.add(account.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, accountNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccount.setAdapter(adapter);
        spinnerToAccount.setAdapter(adapter);

        selectedAccount = accountList.get(0);
        if (accountList.size() > 1) {
            selectedToAccount = accountList.get(1);
            spinnerToAccount.setSelection(1);
        } else {
            selectedToAccount = accountList.get(0);
        }
    }

    private void loadCategories() {
        List<Category> categories;
        if (currentType == DatabaseHelper.TYPE_INCOME) {
            categories = categoryController.getIncomeCategories();
        } else {
            categories = categoryController.getExpenseCategories();
        }
        
        categoryAdapter.setCategories(categories);
        
        if (!categories.isEmpty()) {
            selectedCategory = categories.get(0);
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(selectedDate);
        
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            selectedDate = cal.getTimeInMillis();
            updateDateDisplay();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), 
           calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateDisplay() {
        tvDate.setText(DateUtil.formatDate(selectedDate));
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, R.string.please_input_amount, Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(this, R.string.please_input_amount, Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.please_input_amount, Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentType != DatabaseHelper.TYPE_TRANSFER && selectedCategory == null) {
            Toast.makeText(this, R.string.please_select_category, Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentType == DatabaseHelper.TYPE_TRANSFER) {
            if (selectedAccount == null || selectedToAccount == null) {
                Toast.makeText(this, R.string.please_select_account, Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedAccount.getId() == selectedToAccount.getId()) {
                Toast.makeText(this, "转出和转入账户不能相同", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Transaction transaction = new Transaction();
        transaction.setType(currentType);
        transaction.setAmount(amount);
        transaction.setAccountId(selectedAccount.getId());
        transaction.setDate(selectedDate);
        transaction.setRemark(etRemark.getText().toString().trim());

        if (currentType == DatabaseHelper.TYPE_TRANSFER) {
            transaction.setToAccountId(selectedToAccount.getId());
        } else {
            transaction.setCategoryId(selectedCategory.getId());
        }

        boolean success = transactionController.addTransaction(transaction);
        if (success) {
            Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }
}
