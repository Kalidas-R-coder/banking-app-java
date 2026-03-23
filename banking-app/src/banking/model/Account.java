package banking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountNumber;
    private String accountHolder;
    private String accountType;  // SAVINGS, CHECKING
    private double balance;
    private String pin;
    private boolean active;
    private LocalDateTime createdAt;
    private List<Transaction> transactions;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public Account(String accountNumber, String accountHolder, String accountType, double initialBalance, String pin) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.accountType = accountType;
        this.balance = initialBalance;
        this.pin = pin;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.transactions = new ArrayList<>();
    }

    public boolean validatePin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    // Getters & Setters
    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder() { return accountHolder; }
    public void setAccountHolder(String accountHolder) { this.accountHolder = accountHolder; }
    public String getAccountType() { return accountType; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<Transaction> getTransactions() { return transactions; }
    public String getCreatedAt() { return createdAt.format(FORMATTER); }

    @Override
    public String toString() {
        return String.format(
            "Account No : %s\nHolder    : %s\nType      : %s\nBalance   : Rs. %.2f\nStatus    : %s\nOpened On : %s",
            accountNumber, accountHolder, accountType, balance,
            active ? "Active" : "Inactive", createdAt.format(FORMATTER)
        );
    }
}
