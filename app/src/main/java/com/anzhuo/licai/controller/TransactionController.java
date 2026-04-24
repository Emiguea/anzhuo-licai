package com.anzhuo.licai.controller;

import android.content.Context;

import com.anzhuo.licai.data.dao.TransactionDAO;
import com.anzhuo.licai.data.db.DatabaseHelper;
import com.anzhuo.licai.data.model.Transaction;
import com.anzhuo.licai.util.DateUtil;

import java.util.List;

public class TransactionController {
    private TransactionDAO transactionDAO;
    private AccountController accountController;

    public TransactionController(Context context) {
        transactionDAO = new TransactionDAO(context);
        accountController = new AccountController(context);
    }

    public boolean addTransaction(Transaction transaction) {
        boolean success = false;
        long transactionId = -1;
        
        try {
            transactionId = transactionDAO.insert(transaction);
            
            if (transactionId <= 0) {
                return false;
            }
            
            if (transaction.getType() == DatabaseHelper.TYPE_INCOME) {
                success = accountController.updateAccountBalance(
                        transaction.getAccountId(), 
                        transaction.getAmount(), 
                        true);
            } else if (transaction.getType() == DatabaseHelper.TYPE_EXPENSE) {
                success = accountController.updateAccountBalance(
                        transaction.getAccountId(), 
                        transaction.getAmount(), 
                        false);
            } else if (transaction.getType() == DatabaseHelper.TYPE_TRANSFER) {
                success = accountController.transfer(
                        transaction.getAccountId(),
                        transaction.getToAccountId(),
                        transaction.getAmount());
            }
            
            if (!success && transactionId > 0) {
                transactionDAO.delete(transactionId);
            }
            
            return success;
        } catch (Exception e) {
            if (transactionId > 0) {
                transactionDAO.delete(transactionId);
            }
            return false;
        }
    }

    public boolean updateTransaction(Transaction oldTransaction, Transaction newTransaction) {
        try {
            boolean reverseSuccess = reverseTransaction(oldTransaction);
            if (!reverseSuccess) {
                return false;
            }
            
            boolean updateSuccess = addTransaction(newTransaction);
            if (!updateSuccess) {
                addTransaction(oldTransaction);
                return false;
            }
            
            transactionDAO.delete(oldTransaction.getId());
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deleteTransaction(Transaction transaction) {
        boolean reverseSuccess = reverseTransaction(transaction);
        if (!reverseSuccess) {
            return false;
        }
        
        int result = transactionDAO.delete(transaction.getId());
        return result > 0;
    }

    private boolean reverseTransaction(Transaction transaction) {
        if (transaction.getType() == DatabaseHelper.TYPE_INCOME) {
            return accountController.updateAccountBalance(
                    transaction.getAccountId(),
                    transaction.getAmount(),
                    false);
        } else if (transaction.getType() == DatabaseHelper.TYPE_EXPENSE) {
            return accountController.updateAccountBalance(
                    transaction.getAccountId(),
                    transaction.getAmount(),
                    true);
        } else if (transaction.getType() == DatabaseHelper.TYPE_TRANSFER) {
            return accountController.reverseTransfer(
                    transaction.getAccountId(),
                    transaction.getToAccountId(),
                    transaction.getAmount());
        }
        return false;
    }

    public Transaction getTransactionById(long id) {
        return transactionDAO.getById(id);
    }

    public List<Transaction> getTransactionsByDateRange(long startDate, long endDate) {
        return transactionDAO.getByDateRange(startDate, endDate);
    }

    public List<Transaction> getTransactionsByDateRange(long startDate, long endDate, int type, long accountId, long categoryId) {
        return transactionDAO.getByDateRange(startDate, endDate, type, accountId, categoryId);
    }

    public List<Transaction> getTransactionsByAccount(long accountId) {
        return transactionDAO.getByAccount(accountId);
    }

    public List<Transaction> getThisMonthTransactions() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return transactionDAO.getByDateRange(startDate, endDate);
    }

    public List<Transaction> getTodayTransactions() {
        long startDate = DateUtil.getStartOfDay();
        long endDate = DateUtil.addDays(startDate, 1);
        return transactionDAO.getByDateRange(startDate, endDate);
    }

    public double getThisMonthIncome() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return transactionDAO.getTotalAmount(DatabaseHelper.TYPE_INCOME, startDate, endDate);
    }

    public double getThisMonthExpense() {
        long startDate = DateUtil.getStartOfMonth();
        long endDate = DateUtil.addMonths(startDate, 1);
        return transactionDAO.getTotalAmount(DatabaseHelper.TYPE_EXPENSE, startDate, endDate);
    }
}
