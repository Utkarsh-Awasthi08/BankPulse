package com.bank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bank {
    private final List<Account> accounts = new ArrayList<>();
    private int nextAccountNumber = 1001;

    public Account openAccount(String holderName) {
        return openAccount(holderName, AccountType.CURRENT, 0.0);
    }

    public Account openAccount(String holderName, AccountType accountType) {
        return openAccount(holderName, accountType, 0.0);
    }

    public Account openAccount(String holderName, AccountType accountType, double initialDeposit) {
        String accountNumber = String.valueOf(nextAccountNumber);
        Account account = new Account(accountNumber, holderName, accountType, initialDeposit);
        nextAccountNumber++;
        accounts.add(account);
        return account;
    }

    public Account findAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return null;
        }
        String target = accountNumber.trim();
        for (Account account : accounts) {
            if (account.getAccountNumber().equalsIgnoreCase(target)) {
                return account;
            }
        }
        return null;
    }

    public List<Account> listAccounts() {
        return Collections.unmodifiableList(accounts);
    }
}
