package com.bank;

public class Account {
    public static final double SAVINGS_MIN_BALANCE = 100.00;
    // Tolerance avoids false rejections from binary floating-point rounding drift.
    private static final double EPSILON = 1e-9;

    private final String accountNumber;
    private final String holderName;
    private final AccountType accountType;
    private double balance;

    public Account(String accountNumber, String holderName) {
        this(accountNumber, holderName, AccountType.CURRENT, 0.0);
    }

    public Account(String accountNumber, String holderName, AccountType accountType) {
        this(accountNumber, holderName, accountType, 0.0);
    }

    public Account(String accountNumber, String holderName, AccountType accountType, double initialBalance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number cannot be blank.");
        }
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Holder name cannot be blank.");
        }
        if (accountType == null) {
            throw new IllegalArgumentException("Account type cannot be null.");
        }
        if (!Double.isFinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.accountNumber = accountNumber.trim();
        this.holderName = holderName.trim();
        this.accountType = accountType;
        this.balance = initialBalance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public double getBalance() {
        return balance;
    }

    public String validateDeposit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return "Deposit amount must be greater than $0.00.";
        }
        if (!Double.isFinite(balance + amount)) {
            return "Deposit amount is too large.";
        }
        return null;
    }

    public boolean deposit(double amount) {
        if (validateDeposit(amount) != null) {
            return false;
        }
        balance += amount;
        return true;
    }

    public String validateWithdrawal(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return "Withdrawal amount must be greater than $0.00.";
        }
        if (amount - balance > EPSILON) {
            return String.format("Insufficient funds. Available balance: $%.2f.", balance);
        }
        if (accountType == AccountType.SAVINGS && (balance - amount) < SAVINGS_MIN_BALANCE - EPSILON) {
            double maxWithdrawable = Math.max(0.0, balance - SAVINGS_MIN_BALANCE);
            return String.format(
                "SAVINGS accounts require a minimum balance of $%.2f. Max withdrawable: $%.2f.",
                SAVINGS_MIN_BALANCE, maxWithdrawable);
        }
        return null;
    }

    public boolean withdraw(double amount) {
        if (validateWithdrawal(amount) != null) {
            return false;
        }
        balance -= amount;
        if (Math.abs(balance) < EPSILON) {
            balance = 0.0;
        }
        return true;
    }

    @Override
    public String toString() {
        String formattedBalance = String.format("$%.2f", balance);
        return String.format("%-8s | %-20s | %-7s | %s",
            accountNumber, holderName, accountType, formattedBalance);
    }
}
