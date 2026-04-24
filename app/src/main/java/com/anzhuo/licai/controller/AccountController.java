package com.anzhuo.licai.controller;

import android.content.Context;

import com.anzhuo.licai.data.dao.AccountDAO;
import com.anzhuo.licai.data.model.Account;

import java.util.List;

public class AccountController {
    private AccountDAO accountDAO;

    public AccountController(Context context) {
        accountDAO = new AccountDAO(context);
    }

    public boolean addAccount(Account account) {
        long id = accountDAO.insert(account);
        return id > 0;
    }

    public boolean updateAccount(Account account) {
        int result = accountDAO.update(account);
        return result > 0;
    }

    public boolean deleteAccount(long id) {
        int result = accountDAO.delete(id);
        return result > 0;
    }

    public Account getAccountById(long id) {
        return accountDAO.getById(id);
    }

    public List<Account> getAllAccounts() {
        return accountDAO.getAll();
    }

    public double getTotalBalance() {
        return accountDAO.getTotalBalance();
    }

    public int getAccountCount() {
        return accountDAO.getCount();
    }

    public boolean updateAccountBalance(long accountId, double amount, boolean isIncome) {
        Account account = accountDAO.getById(accountId);
        if (account == null) {
            return false;
        }
        
        double newBalance;
        if (isIncome) {
            newBalance = account.getBalance() + amount;
        } else {
            newBalance = account.getBalance() - amount;
        }
        
        account.setBalance(newBalance);
        return accountDAO.update(account) > 0;
    }

    public boolean transfer(long fromAccountId, long toAccountId, double amount) {
        Account fromAccount = accountDAO.getById(fromAccountId);
        Account toAccount = accountDAO.getById(toAccountId);
        
        if (fromAccount == null || toAccount == null) {
            return false;
        }
        
        if (fromAccount.getBalance() < amount) {
            return false;
        }
        
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);
        
        accountDAO.update(fromAccount);
        accountDAO.update(toAccount);
        
        return true;
    }

    public boolean reverseTransfer(long fromAccountId, long toAccountId, double amount) {
        Account fromAccount = accountDAO.getById(fromAccountId);
        Account toAccount = accountDAO.getById(toAccountId);
        
        if (fromAccount == null || toAccount == null) {
            return false;
        }
        
        if (toAccount.getBalance() < amount) {
            return false;
        }
        
        fromAccount.setBalance(fromAccount.getBalance() + amount);
        toAccount.setBalance(toAccount.getBalance() - amount);
        
        accountDAO.update(fromAccount);
        accountDAO.update(toAccount);
        
        return true;
    }
}
