# Console Bank Application

A beginner-friendly Java console banking application that manages bank accounts, deposits, and withdrawals in memory.

## Features

- **Open accounts** (`CURRENT` or `SAVINGS`) with auto-generated account numbers (`1001`, `1002`, ...) and optional initial deposits
- **Deposit** money with validation against non-positive or invalid amounts
- **Withdraw** money with validation against insufficient funds (no exceptions thrown on invalid withdrawals)
- **Savings minimum balance rule** (`SAVINGS` accounts enforce a `$100.00` minimum balance on withdrawals)
- **List accounts** in a formatted table showing account number, holder name, type, and balance
- **Interactive menu loop** using `Scanner` until the user selects Exit

## Project Structure

```text
.
├── src/
│   └── com/
│       └── bank/
│           ├── Account.java
│           ├── AccountType.java
│           ├── Bank.java
│           └── Main.java
├── test/
│   └── com/
│       └── bank/
│           └── BankTest.java
├── .gitignore
└── README.md
```

## Prerequisites

- Java Development Kit (JDK) 11 or newer (`javac` and `java` available on `PATH`)

## Compile and Run

From the project root directory:

```bash
javac -d out src/com/bank/*.java
java -cp out com.bank.Main
```

## Run Tests

```bash
javac -d out src/com/bank/*.java
javac -cp out -d out test/com/bank/*.java
java -cp out com.bank.BankTest
```

## Sample Usage

```text
=== Console Bank ===
1) Open account
2) Deposit
3) Withdraw
4) List accounts
5) Exit
Choose an option (1-5): 1
Enter holder name: Alice Johnson
Account type - 1) CURRENT  2) SAVINGS (min balance $100.00) [1]: 1
Initial deposit (press Enter for $0.00): 500
Account opened! Number: 1001 | Holder: Alice Johnson | Type: CURRENT | Balance: $500.00

=== Console Bank ===
1) Open account
2) Deposit
3) Withdraw
4) List accounts
5) Exit
Choose an option (1-5): 3
Enter account number: 1001
Selected: 1001 (Alice Johnson, CURRENT) | Balance: $500.00
Enter withdrawal amount: 600
Withdrawal rejected: Insufficient funds. Available balance: $500.00.
```
