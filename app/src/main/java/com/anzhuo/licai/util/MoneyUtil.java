package com.anzhuo.licai.util;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class MoneyUtil {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#0.00");
    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getCurrencyInstance(Locale.CHINA);

    static {
        NUMBER_FORMAT.setMaximumFractionDigits(2);
        NUMBER_FORMAT.setMinimumFractionDigits(2);
    }

    public static String format(double amount) {
        return DECIMAL_FORMAT.format(amount);
    }

    public static String formatWithSymbol(double amount) {
        return NUMBER_FORMAT.format(amount);
    }

    public static String formatIncome(double amount) {
        return "+" + format(amount);
    }

    public static String formatExpense(double amount) {
        return "-" + format(amount);
    }

    public static String formatTransfer(double amount) {
        return format(amount);
    }

    public static String formatWithColorPrefix(double amount, boolean isIncome) {
        if (isIncome) {
            return "+" + format(amount);
        } else {
            return "-" + format(amount);
        }
    }

    public static String formatPercent(double value) {
        return String.format(Locale.getDefault(), "%.1f%%", value);
    }

    public static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static String formatLargeNumber(double amount) {
        if (amount >= 100000000) {
            return String.format(Locale.getDefault(), "%.2f亿", amount / 100000000);
        } else if (amount >= 10000) {
            return String.format(Locale.getDefault(), "%.2f万", amount / 10000);
        } else {
            return format(amount);
        }
    }
}
