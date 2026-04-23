package com.anzhuo.licai.ui.activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.anzhuo.licai.R;
import com.anzhuo.licai.controller.AccountController;
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Account;
import com.anzhuo.licai.ui.adapter.AccountAdapter;
import com.anzhuo.licai.util.MoneyUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class AccountManageActivity extends AppCompatActivity {

    private TextView tvTotalBalance;
    private RecyclerView rvAccounts;
    private FloatingActionButton fabAddAccount;

    private AccountController accountController;
    private AccountAdapter accountAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_manage);

        initViews();
        initControllers();
        setupRecyclerView();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAccounts();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.account_manage);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTotalBalance = findViewById(R.id.tv_total_balance);
        rvAccounts = findViewById(R.id.rv_accounts);
        fabAddAccount = findViewById(R.id.fab_add_account);
    }

    private void initControllers() {
        accountController = new AccountController(this);
    }

    private void setupRecyclerView() {
        accountAdapter = new AccountAdapter(this);
        rvAccounts.setLayoutManager(new LinearLayoutManager(this));
        rvAccounts.setAdapter(accountAdapter);

        accountAdapter.setOnItemClickListener(new AccountAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Account account, int position) {
                showEditDialog(account);
            }

            @Override
            public void onItemLongClick(Account account) {
                showDeleteDialog(account);
            }
        });
    }

    private void setupClickListeners() {
        fabAddAccount.setOnClickListener(v -> showAddDialog());
    }

    private void loadAccounts() {
        double totalBalance = accountController.getTotalBalance();
        tvTotalBalance.setText(MoneyUtil.formatWithSymbol(totalBalance));

        List<Account> accounts = accountController.getAllAccounts();
        accountAdapter.setAccounts(accounts);
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.add_account);

        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_add_account, null);
        EditText etAccountName = view.findViewById(R.id.et_account_name);
        EditText etInitialBalance = view.findViewById(R.id.et_initial_balance);
        Spinner spinnerAccountType = view.findViewById(R.id.spinner_account_type);

        String[] accountTypes = {
                getString(R.string.cash),
                getString(R.string.bank_card),
                getString(R.string.credit_card),
                getString(R.string.alipay),
                getString(R.string.wechat),
                getString(R.string.other)
        };

        android.widget.ArrayAdapter<String> typeAdapter = new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, accountTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccountType.setAdapter(typeAdapter);

        builder.setView(view);
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String name = etAccountName.getText().toString().trim();
            String balanceStr = etInitialBalance.getText().toString().trim();
            
            if (name.isEmpty()) {
                Toast.makeText(this, "请输入账户名称", Toast.LENGTH_SHORT).show();
                return;
            }

            double balance = 0;
            if (!balanceStr.isEmpty()) {
                try {
                    balance = Double.parseDouble(balanceStr);
                } catch (NumberFormatException e) {
                    balance = 0;
                }
            }

            int typeIndex = spinnerAccountType.getSelectedItemPosition();
            int accountType;
            switch (typeIndex) {
                case 0: accountType = DatabaseHelper.ACCOUNT_TYPE_CASH; break;
                case 1: accountType = DatabaseHelper.ACCOUNT_TYPE_BANK_CARD; break;
                case 2: accountType = DatabaseHelper.ACCOUNT_TYPE_CREDIT_CARD; break;
                case 3: accountType = DatabaseHelper.ACCOUNT_TYPE_ALIPAY; break;
                case 4: accountType = DatabaseHelper.ACCOUNT_TYPE_WECHAT; break;
                default: accountType = DatabaseHelper.ACCOUNT_TYPE_OTHER;
            }

            Account account = new Account();
            account.setName(name);
            account.setType(accountType);
            account.setBalance(balance);
            account.setInitialBalance(balance);

            boolean success = accountController.addAccount(account);
            if (success) {
                Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
                loadAccounts();
            } else {
                Toast.makeText(this, "添加失败", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void showEditDialog(Account account) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.edit_account);

        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_add_account, null);
        EditText etAccountName = view.findViewById(R.id.et_account_name);
        EditText etInitialBalance = view.findViewById(R.id.et_initial_balance);
        Spinner spinnerAccountType = view.findViewById(R.id.spinner_account_type);

        etAccountName.setText(account.getName());
        etInitialBalance.setText(MoneyUtil.format(account.getInitialBalance()));

        String[] accountTypes = {
                getString(R.string.cash),
                getString(R.string.bank_card),
                getString(R.string.credit_card),
                getString(R.string.alipay),
                getString(R.string.wechat),
                getString(R.string.other)
        };

        android.widget.ArrayAdapter<String> typeAdapter = new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, accountTypes);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccountType.setAdapter(typeAdapter);
        
        int typeIndex = 0;
        switch (account.getType()) {
            case DatabaseHelper.ACCOUNT_TYPE_CASH: typeIndex = 0; break;
            case DatabaseHelper.ACCOUNT_TYPE_BANK_CARD: typeIndex = 1; break;
            case DatabaseHelper.ACCOUNT_TYPE_CREDIT_CARD: typeIndex = 2; break;
            case DatabaseHelper.ACCOUNT_TYPE_ALIPAY: typeIndex = 3; break;
            case DatabaseHelper.ACCOUNT_TYPE_WECHAT: typeIndex = 4; break;
            default: typeIndex = 5;
        }
        spinnerAccountType.setSelection(typeIndex);

        builder.setView(view);
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String name = etAccountName.getText().toString().trim();
            String balanceStr = etInitialBalance.getText().toString().trim();
            
            if (name.isEmpty()) {
                Toast.makeText(this, "请输入账户名称", Toast.LENGTH_SHORT).show();
                return;
            }

            account.setName(name);
            
            if (!balanceStr.isEmpty()) {
                try {
                    double balance = Double.parseDouble(balanceStr);
                    account.setInitialBalance(balance);
                } catch (NumberFormatException e) {
                }
            }

            int typeIndexSelected = spinnerAccountType.getSelectedItemPosition();
            int accountType;
            switch (typeIndexSelected) {
                case 0: accountType = DatabaseHelper.ACCOUNT_TYPE_CASH; break;
                case 1: accountType = DatabaseHelper.ACCOUNT_TYPE_BANK_CARD; break;
                case 2: accountType = DatabaseHelper.ACCOUNT_TYPE_CREDIT_CARD; break;
                case 3: accountType = DatabaseHelper.ACCOUNT_TYPE_ALIPAY; break;
                case 4: accountType = DatabaseHelper.ACCOUNT_TYPE_WECHAT; break;
                default: accountType = DatabaseHelper.ACCOUNT_TYPE_OTHER;
            }
            account.setType(accountType);

            boolean success = accountController.updateAccount(account);
            if (success) {
                Toast.makeText(this, R.string.save_success, Toast.LENGTH_SHORT).show();
                loadAccounts();
            } else {
                Toast.makeText(this, "更新失败", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void showDeleteDialog(Account account) {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除账户 \"" + account.getName() + "\" 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    boolean success = accountController.deleteAccount(account.getId());
                    if (success) {
                        Toast.makeText(this, R.string.delete_success, Toast.LENGTH_SHORT).show();
                        loadAccounts();
                    } else {
                        Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
