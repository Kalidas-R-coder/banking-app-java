package banking.service;

import banking.exception.BankingException;
import banking.model.Account;
import banking.model.Transaction;
import banking.util.BankingUtil;

import java.util.List;
import java.util.Scanner;

public class BankingConsole {

    private final BankService bankService = new BankService();
    private final Scanner sc = new Scanner(System.in);

    // ─────────────── Entry Point ───────────────

    public void start() {
        BankingUtil.printHeader("  WELCOME TO JAVA NATIONAL BANK  ");
        System.out.println("         Your Trusted Banking Partner\n");

        while (true) {
            showMainMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> openAccount();
                case 2 -> customerMenu();
                case 3 -> adminMenu();
                case 0 -> { goodbye(); return; }
                default -> BankingUtil.printError("Invalid option. Please try again.");
            }
        }
    }

    // ─────────────── Main Menu ───────────────

    private void showMainMenu() {
        System.out.println();
        BankingUtil.printDivider();
        System.out.println("  MAIN MENU");
        BankingUtil.printDivider();
        System.out.println("  1. Open New Account");
        System.out.println("  2. Customer Login");
        System.out.println("  3. Admin Panel");
        System.out.println("  0. Exit");
        BankingUtil.printDivider();
    }

    // ─────────────── Open Account ───────────────

    private void openAccount() {
        BankingUtil.printHeader("OPEN NEW ACCOUNT");
        try {
            String name = readString("Full Name           : ");
            System.out.print("Account Type (SAVINGS/CHECKING): ");
            String type = sc.nextLine().trim();
            double deposit = readDouble("Initial Deposit (Rs.): ");
            String pin = readPin("Set 4-digit PIN     : ");
            String confirm = readPin("Confirm PIN         : ");
            if (!pin.equals(confirm)) { BankingUtil.printError("PINs do not match."); return; }

            Account acc = bankService.createAccount(name, type, deposit, pin);
            BankingUtil.printSuccess("Account created successfully!");
            System.out.println();
            System.out.println(acc);
            System.out.println("\n  ⚠  Please save your Account Number: " + acc.getAccountNumber());
        } catch (BankingException e) {
            BankingUtil.printError(e.getMessage());
        }
    }

    // ─────────────── Customer Menu ───────────────

    private void customerMenu() {
        BankingUtil.printHeader("CUSTOMER LOGIN");
        String accNo = readString("Account Number: ");
        String pin   = readPin("PIN           : ");

        try {
            Account acc = bankService.authenticateAccount(accNo, pin);
            BankingUtil.printSuccess("Login successful. Welcome, " + acc.getAccountHolder() + "!");
            customerDashboard(accNo, pin, acc.getAccountHolder());
        } catch (BankingException e) {
            BankingUtil.printError(e.getMessage());
        }
    }

    private void customerDashboard(String accNo, String pin, String name) {
        while (true) {
            System.out.println();
            BankingUtil.printDivider();
            System.out.println("  ACCOUNT MENU  —  " + name);
            BankingUtil.printDivider();
            System.out.println("  1. Check Balance");
            System.out.println("  2. Deposit");
            System.out.println("  3. Withdraw");
            System.out.println("  4. Fund Transfer");
            System.out.println("  5. Mini Statement (Last 5)");
            System.out.println("  6. Full Statement");
            System.out.println("  7. Change PIN");
            System.out.println("  8. Close Account");
            System.out.println("  0. Logout");
            BankingUtil.printDivider();

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> checkBalance(accNo, pin);
                case 2 -> deposit(accNo, pin);
                case 3 -> withdraw(accNo, pin);
                case 4 -> transfer(accNo, pin);
                case 5 -> miniStatement(accNo, pin);
                case 6 -> fullStatement(accNo, pin);
                case 7 -> { if (changePin(accNo, pin)) return; }  // force re-login
                case 8 -> { if (closeAccount(accNo, pin)) return; }
                case 0 -> { BankingUtil.printSuccess("Logged out successfully."); return; }
                default -> BankingUtil.printError("Invalid option.");
            }
        }
    }

    private void checkBalance(String accNo, String pin) {
        try {
            double bal = bankService.checkBalance(accNo, pin);
            BankingUtil.printDivider();
            System.out.printf("  Available Balance:  Rs. %.2f%n", bal);
            BankingUtil.printDivider();
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); }
    }

    private void deposit(String accNo, String pin) {
        BankingUtil.printHeader("DEPOSIT");
        try {
            double amount = readDouble("Amount to Deposit (Rs.): ");
            Transaction t = bankService.deposit(accNo, pin, amount);
            BankingUtil.printSuccess("Deposit successful!");
            printTransactionReceipt(t);
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); }
    }

    private void withdraw(String accNo, String pin) {
        BankingUtil.printHeader("WITHDRAWAL");
        try {
            double amount = readDouble("Amount to Withdraw (Rs.): ");
            Transaction t = bankService.withdraw(accNo, pin, amount);
            BankingUtil.printSuccess("Withdrawal successful!");
            printTransactionReceipt(t);
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); }
    }

    private void transfer(String accNo, String pin) {
        BankingUtil.printHeader("FUND TRANSFER");
        try {
            String toAcc  = readString("Recipient Account No: ");
            double amount = readDouble("Transfer Amount (Rs.): ");
            bankService.transfer(accNo, pin, toAcc, amount);
            BankingUtil.printSuccess("Transfer of Rs. " + String.format("%.2f", amount) + " to " + toAcc + " completed!");
            double newBal = bankService.checkBalance(accNo, pin);
            System.out.printf("  Remaining Balance: Rs. %.2f%n", newBal);
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); }
    }

    private void miniStatement(String accNo, String pin) {
        BankingUtil.printHeader("MINI STATEMENT  (Last 5 Transactions)");
        try {
            List<Transaction> txns = bankService.getMiniStatement(accNo, pin, 5);
            printStatement(txns);
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); }
    }

    private void fullStatement(String accNo, String pin) {
        BankingUtil.printHeader("FULL ACCOUNT STATEMENT");
        try {
            List<Transaction> txns = bankService.getFullStatement(accNo, pin);
            printStatement(txns);
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); }
    }

    private void printStatement(List<Transaction> txns) {
        if (txns.isEmpty()) { BankingUtil.printInfo("No transactions found."); return; }
        System.out.printf("%-22s  %-16s  %-12s  %-18s  %s%n",
            "Date & Time", "Type", "Amount", "Balance After", "Description");
        BankingUtil.printDivider();
        for (Transaction t : txns) System.out.println(t);
        BankingUtil.printDivider();
        System.out.println("  Total Transactions: " + txns.size());
    }

    private boolean changePin(String accNo, String pin) {
        BankingUtil.printHeader("CHANGE PIN");
        try {
            String oldPin = readPin("Current PIN  : ");
            String newPin = readPin("New PIN      : ");
            String confPin = readPin("Confirm PIN  : ");
            if (!newPin.equals(confPin)) { BankingUtil.printError("PINs do not match."); return false; }
            bankService.changePin(accNo, oldPin, newPin);
            BankingUtil.printSuccess("PIN changed successfully. Please login again.");
            return true;
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); return false; }
    }

    private boolean closeAccount(String accNo, String pin) {
        BankingUtil.printHeader("CLOSE ACCOUNT");
        System.out.println("  ⚠  WARNING: This action is irreversible!");
        String confirm = readString("Type YES to confirm: ");
        if (!confirm.equalsIgnoreCase("YES")) { BankingUtil.printInfo("Account closure cancelled."); return false; }
        try {
            bankService.closeAccount(accNo, pin);
            BankingUtil.printSuccess("Account closed successfully.");
            return true;
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); return false; }
    }

    // ─────────────── Admin Panel ───────────────

    private void adminMenu() {
        BankingUtil.printHeader("ADMIN PANEL");
        String pass = readPin("Admin Password: ");
        if (!pass.equals("0000")) { BankingUtil.printError("Invalid admin credentials."); return; }
        BankingUtil.printSuccess("Admin access granted.");

        while (true) {
            System.out.println();
            BankingUtil.printDivider();
            System.out.println("  ADMIN MENU");
            BankingUtil.printDivider();
            System.out.println("  1. View All Accounts");
            System.out.println("  2. Search Account");
            System.out.println("  0. Back to Main Menu");
            BankingUtil.printDivider();

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> viewAllAccounts();
                case 2 -> searchAccount();
                case 0 -> { return; }
                default -> BankingUtil.printError("Invalid option.");
            }
        }
    }

    private void viewAllAccounts() {
        BankingUtil.printHeader("ALL ACCOUNTS");
        List<Account> accounts = bankService.getAllAccounts();
        if (accounts.isEmpty()) { BankingUtil.printInfo("No accounts found."); return; }
        System.out.printf("%-14s  %-22s  %-10s  %12s  %s%n",
            "Account No", "Holder Name", "Type", "Balance", "Status");
        BankingUtil.printDivider();
        for (Account a : accounts) {
            System.out.printf("%-14s  %-22s  %-10s  Rs. %,9.2f  %s%n",
                a.getAccountNumber(), a.getAccountHolder(), a.getAccountType(),
                a.getBalance(), a.isActive() ? "Active" : "Inactive");
        }
        BankingUtil.printDivider();
        System.out.println("  Total accounts: " + accounts.size());
    }

    private void searchAccount() {
        String accNo = readString("Enter Account Number: ");
        try {
            Account acc = bankService.getAccount(accNo);
            BankingUtil.printDivider();
            System.out.println(acc);
            BankingUtil.printDivider();
        } catch (BankingException e) { BankingUtil.printError(e.getMessage()); }
    }

    // ─────────────── Receipt Printer ───────────────

    private void printTransactionReceipt(Transaction t) {
        System.out.println();
        BankingUtil.printDivider();
        System.out.println("  TRANSACTION RECEIPT");
        BankingUtil.printDivider();
        System.out.println("  Txn ID    : " + t.getTransactionId());
        System.out.println("  Type      : " + t.getType());
        System.out.printf("  Amount    : Rs. %.2f%n", t.getAmount());
        System.out.printf("  Balance   : Rs. %.2f%n", t.getBalanceAfter());
        System.out.println("  Date/Time : " + t.getTimestamp());
        BankingUtil.printDivider();
    }

    // ─────────────── Input Helpers ───────────────

    private String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private String readPin(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        try {
            int val = Integer.parseInt(sc.nextLine().trim());
            return val;
        } catch (NumberFormatException e) { return -1; }
    }

    private double readDouble(String prompt) {
        System.out.print(prompt);
        try {
            return Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new BankingException("Invalid amount entered.");
        }
    }

    private void goodbye() {
        System.out.println();
        BankingUtil.printDoubleDivider();
        System.out.println("   Thank you for banking with Java National Bank!");
        System.out.println("   Have a great day!  Goodbye.");
        BankingUtil.printDoubleDivider();
    }
}
