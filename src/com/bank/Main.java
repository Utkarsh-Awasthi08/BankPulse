package com.bank;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        try (Scanner scanner = new Scanner(System.in)) {
            runMenu(bank, scanner);
        }
    }

    private static void runMenu(Bank bank, Scanner scanner) {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine(scanner, "Choose an option (1-5): ");
            if (choice == null) {
                break;
            }

            switch (choice) {
                case "1":
                    handleOpenAccount(bank, scanner);
                    break;
                case "2":
                    handleDeposit(bank, scanner);
                    break;
                case "3":
                    handleWithdraw(bank, scanner);
                    break;
                case "4":
                    handleListAccounts(bank);
                    break;
                case "5":
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please enter a number between 1 and 5.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Console Bank ===");
        System.out.println("1) Open account");
        System.out.println("2) Deposit");
        System.out.println("3) Withdraw");
        System.out.println("4) List accounts");
        System.out.println("5) Exit");
    }

    private static void handleOpenAccount(Bank bank, Scanner scanner) {
        String name = readNonEmptyLine(scanner, "Enter holder name: ");
        if (name == null) {
            return;
        }

        AccountType type = readAccountType(scanner);
        if (type == null) {
            return;
        }

        Double initialDeposit = readOptionalInitialDeposit(scanner);
        if (initialDeposit == null) {
            return;
        }

        Account account = bank.openAccount(name, type, initialDeposit);
        System.out.printf("Account opened! Number: %s | Holder: %s | Type: %s | Balance: $%.2f%n",
            account.getAccountNumber(), account.getHolderName(), account.getAccountType(), account.getBalance());
    }

    private static void handleDeposit(Bank bank, Scanner scanner) {
        Account account = promptForAccount(bank, scanner);
        if (account == null) {
            return;
        }

        System.out.printf("Selected: %s (%s, %s) | Current balance: $%.2f%n",
            account.getAccountNumber(), account.getHolderName(), account.getAccountType(), account.getBalance());
        Double amount = readDouble(scanner, "Enter deposit amount: ");
        if (amount == null) {
            return;
        }

        if (account.deposit(amount)) {
            System.out.printf("Deposited $%.2f. New balance: $%.2f%n", amount, account.getBalance());
        } else {
            System.out.println("Deposit rejected: " + account.validateDeposit(amount));
        }
    }

    private static void handleWithdraw(Bank bank, Scanner scanner) {
        Account account = promptForAccount(bank, scanner);
        if (account == null) {
            return;
        }

        if (account.getAccountType() == AccountType.SAVINGS) {
            System.out.printf("Selected: %s (%s, %s) | Balance: $%.2f (Min balance: $%.2f)%n",
                account.getAccountNumber(), account.getHolderName(), account.getAccountType(),
                account.getBalance(), Account.SAVINGS_MIN_BALANCE);
        } else {
            System.out.printf("Selected: %s (%s, %s) | Balance: $%.2f%n",
                account.getAccountNumber(), account.getHolderName(), account.getAccountType(), account.getBalance());
        }

        Double amount = readDouble(scanner, "Enter withdrawal amount: ");
        if (amount == null) {
            return;
        }

        if (account.withdraw(amount)) {
            System.out.printf("Withdrew $%.2f. New balance: $%.2f%n", amount, account.getBalance());
        } else {
            System.out.println("Withdrawal rejected: " + account.validateWithdrawal(amount));
        }
    }

    private static void handleListAccounts(Bank bank) {
        List<Account> accounts = bank.listAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        System.out.println("--------------------------------------------------------");
        System.out.printf("%-8s | %-20s | %-7s | %s%n", "Acct #", "Holder Name", "Type", "Balance");
        System.out.println("--------------------------------------------------------");
        for (Account account : accounts) {
            System.out.println(account);
        }
        System.out.println("--------------------------------------------------------");
        System.out.println("Total accounts: " + accounts.size());
    }

    private static Account promptForAccount(Bank bank, Scanner scanner) {
        String accountNumber = readNonEmptyLine(scanner, "Enter account number: ");
        if (accountNumber == null) {
            return null;
        }

        Account account = bank.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found: " + accountNumber);
        }
        return account;
    }

    private static AccountType readAccountType(Scanner scanner) {
        String prompt = String.format(
            "Account type - 1) CURRENT  2) SAVINGS (min balance $%.2f) [1]: ",
            Account.SAVINGS_MIN_BALANCE);
        while (true) {
            String input = readLine(scanner, prompt);
            if (input == null) {
                return null;
            }
            if (input.isEmpty() || input.equals("1") || input.equalsIgnoreCase("CURRENT")) {
                return AccountType.CURRENT;
            }
            if (input.equals("2") || input.equalsIgnoreCase("SAVINGS")) {
                return AccountType.SAVINGS;
            }
            System.out.println("Invalid account type. Enter 1 for CURRENT or 2 for SAVINGS.");
        }
    }

    private static Double readOptionalInitialDeposit(Scanner scanner) {
        while (true) {
            String input = readLine(scanner, "Initial deposit (press Enter for $0.00): ");
            if (input == null) {
                return null;
            }
            if (input.isEmpty()) {
                return 0.0;
            }
            try {
                double amount = Double.parseDouble(input);
                if (!Double.isFinite(amount)) {
                    System.out.println("Invalid number. Please enter a finite amount.");
                    continue;
                }
                if (amount < 0) {
                    System.out.println("Initial deposit cannot be negative.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid amount.");
            }
        }
    }

    // Read full lines and parse manually so leftover newlines never skip prompts.
    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static String readNonEmptyLine(Scanner scanner, String prompt) {
        while (true) {
            String input = readLine(scanner, prompt);
            if (input == null) {
                return null;
            }
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static Double readDouble(Scanner scanner, String prompt) {
        while (true) {
            String input = readLine(scanner, prompt);
            if (input == null) {
                return null;
            }
            try {
                double value = Double.parseDouble(input);
                if (!Double.isFinite(value)) {
                    System.out.println("Invalid number. Please enter a finite amount.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid amount.");
            }
        }
    }
}
