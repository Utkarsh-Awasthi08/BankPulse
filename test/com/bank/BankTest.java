package com.bank;

import java.util.List;

public class BankTest {
    private static int passed = 0;

    public static void main(String[] args) {
        testOpenAndListMultipleAccounts();
        testFindAccount();
        testValidDepositsAndWithdrawals();
        testRejectInvalidDeposits();
        testRejectOverdrawWithoutException();
        testSavingsMinimumBalanceRule();
        testFloatingPointPrecisionEdgeCase();
        System.out.println("All " + passed + " tests passed.");
    }

    private static void testOpenAndListMultipleAccounts() {
        Bank bank = new Bank();
        Account first = bank.openAccount("Alice");
        Account second = bank.openAccount("Bob", AccountType.SAVINGS);

        List<Account> accounts = bank.listAccounts();
        assertEquals(2, accounts.size(), "Expected two accounts in list");
        assertEquals("1001", first.getAccountNumber(), "First account number");
        assertEquals("1002", second.getAccountNumber(), "Second account number");
        assertEquals(AccountType.CURRENT, first.getAccountType(), "Default account type");
        assertEquals(AccountType.SAVINGS, second.getAccountType(), "Explicit savings type");
        passed++;
    }

    private static void testFindAccount() {
        Bank bank = new Bank();
        Account alice = bank.openAccount("Alice");

        assertTrue(bank.findAccount("1001") == alice, "Should find existing account");
        assertTrue(bank.findAccount(" 1001 ") == alice, "Should trim search input");
        assertTrue(bank.findAccount("9999") == null, "Missing account should return null");
        assertTrue(bank.findAccount(null) == null, "Null lookup should return null");
        passed++;
    }

    private static void testValidDepositsAndWithdrawals() {
        Bank bank = new Bank();
        Account account = bank.openAccount("Alice");

        assertTrue(account.deposit(250.50), "Valid deposit should succeed");
        assertClose(250.50, account.getBalance(), "Balance after deposit");

        assertTrue(account.withdraw(100.25), "Valid withdrawal should succeed");
        assertClose(150.25, account.getBalance(), "Balance after withdrawal");

        assertTrue(account.withdraw(150.25), "CURRENT account can withdraw full balance");
        assertClose(0.0, account.getBalance(), "Balance after full withdrawal");
        passed++;
    }

    private static void testRejectInvalidDeposits() {
        Account account = new Account("1001", "Alice");
        assertTrue(!account.deposit(0.0), "Zero deposit rejected");
        assertTrue(!account.deposit(-25.0), "Negative deposit rejected");
        assertTrue(!account.deposit(Double.NaN), "NaN deposit rejected");
        assertTrue(!account.deposit(Double.POSITIVE_INFINITY), "Infinite deposit rejected");
        assertTrue(account.deposit(Double.MAX_VALUE), "Finite max deposit accepted");
        assertTrue(!account.deposit(Double.MAX_VALUE), "Overflowing deposit rejected");
        assertClose(Double.MAX_VALUE, account.getBalance(), "Balance unaffected by invalid deposits");
        passed++;
    }

    private static void testRejectOverdrawWithoutException() {
        Account account = new Account("1001", "Alice", AccountType.CURRENT, 100.0);

        assertTrue(!account.withdraw(150.0), "Overdraw should return false");
        assertTrue(!account.withdraw(-10.0), "Negative withdrawal should return false");
        assertTrue(!account.withdraw(0.0), "Zero withdrawal should return false");
        assertTrue(account.validateWithdrawal(150.0) != null, "Overdraw should provide clear message");
        assertClose(100.0, account.getBalance(), "Balance must remain unchanged");
        passed++;
    }

    private static void testSavingsMinimumBalanceRule() {
        Account savings = new Account("1001", "Bob", AccountType.SAVINGS, 250.0);

        assertTrue(savings.withdraw(100.0), "Withdrawal staying above min balance should succeed");
        assertClose(150.0, savings.getBalance(), "Savings balance after valid withdrawal");

        assertTrue(!savings.withdraw(60.0), "Withdrawal dipping below min balance should fail");
        assertTrue(savings.validateWithdrawal(60.0).contains("minimum balance"),
            "Rejection message should mention minimum balance");
        assertClose(150.0, savings.getBalance(), "Savings balance should not change on rejection");

        assertTrue(savings.withdraw(50.0), "Withdrawal reaching exact min balance should succeed");
        assertClose(100.0, savings.getBalance(), "Savings balance should equal minimum balance");
        passed++;
    }

    private static void testFloatingPointPrecisionEdgeCase() {
        Account savings = new Account("1001", "Cara", AccountType.SAVINGS, 100.30);
        assertTrue(savings.withdraw(0.10), "First fractional savings withdrawal");
        assertTrue(savings.withdraw(0.20), "Savings withdrawal reaching 100.00 despite float drift");
        assertClose(100.0, savings.getBalance(), "Savings balance at minimum");

        Account current = new Account("1002", "Dan", AccountType.CURRENT, 100.30);
        assertTrue(current.withdraw(0.10), "First fractional withdrawal");
        assertTrue(current.withdraw(0.20), "Second fractional withdrawal");
        assertTrue(current.withdraw(100.00), "Exact remaining balance withdrawal after drift");
        assertClose(0.0, current.getBalance(), "Clamped zero balance");
        passed++;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " - expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertClose(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 1e-9) {
            throw new AssertionError(message + " - expected: " + expected + ", actual: " + actual);
        }
    }
}
