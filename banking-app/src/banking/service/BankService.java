package banking.service;

import banking.exception.BankingException;
import banking.model.Account;
import banking.model.Transaction;
import banking.util.BankingUtil;

import java.util.*;

public class BankService {

    private final Map<String, Account> accounts = new HashMap<>();

    // ─────────────────── Account Operations ───────────────────

    public Account createAccount(String holderName, String accountType, double initialDeposit, String pin) {
        if (holderName == null || holderName.trim().isEmpty())
            throw new BankingException("Account holder name cannot be empty.");
        if (!accountType.equalsIgnoreCase("SAVINGS") && !accountType.equalsIgnoreCase("CHECKING"))
            throw new BankingException("Account type must be SAVINGS or CHECKING.");
        if (initialDeposit < 500)
            throw new BankingException("Minimum initial deposit is Rs. 500.");
        if (pin.length() != 4 || !pin.matches("\\d+"))
            throw new BankingException("PIN must be exactly 4 digits.");

        String accNo = BankingUtil.generateAccountNumber();
        Account acc = new Account(accNo, holderName.trim(), accountType.toUpperCase(), initialDeposit, pin);

        // Record the opening deposit as a transaction
        Transaction t = new Transaction(
            BankingUtil.generateTransactionId(),
            Transaction.Type.DEPOSIT,
            initialDeposit,
            initialDeposit,
            "Account Opening Deposit"
        );
        acc.addTransaction(t);
        accounts.put(accNo, acc);
        return acc;
    }

    public Account getAccount(String accountNumber) {
        Account acc = accounts.get(accountNumber);
        if (acc == null) throw new BankingException("Account not found: " + accountNumber);
        if (!acc.isActive()) throw new BankingException("Account " + accountNumber + " is inactive.");
        return acc;
    }

    public Account authenticateAccount(String accountNumber, String pin) {
        Account acc = getAccount(accountNumber);
        if (!acc.validatePin(pin)) throw new BankingException("Invalid PIN. Access denied.");
        return acc;
    }

    // ─────────────────── Financial Operations ───────────────────

    public Transaction deposit(String accountNumber, String pin, double amount) {
        Account acc = authenticateAccount(accountNumber, pin);
        if (amount <= 0) throw new BankingException("Deposit amount must be positive.");
        if (amount > 1_000_000) throw new BankingException("Maximum single deposit is Rs. 10,00,000.");

        acc.setBalance(acc.getBalance() + amount);
        Transaction t = new Transaction(
            BankingUtil.generateTransactionId(),
            Transaction.Type.DEPOSIT,
            amount,
            acc.getBalance(),
            "Cash Deposit"
        );
        acc.addTransaction(t);
        return t;
    }

    public Transaction withdraw(String accountNumber, String pin, double amount) {
        Account acc = authenticateAccount(accountNumber, pin);
        if (amount <= 0) throw new BankingException("Withdrawal amount must be positive.");
        if (amount > acc.getBalance()) throw new BankingException("Insufficient funds. Available: Rs. " + String.format("%.2f", acc.getBalance()));
        if (amount > 50_000) throw new BankingException("Maximum single withdrawal is Rs. 50,000.");
        double remaining = acc.getBalance() - amount;
        if (remaining < 100) throw new BankingException("Withdrawal would breach minimum balance of Rs. 100.");

        acc.setBalance(remaining);
        Transaction t = new Transaction(
            BankingUtil.generateTransactionId(),
            Transaction.Type.WITHDRAWAL,
            amount,
            acc.getBalance(),
            "Cash Withdrawal"
        );
        acc.addTransaction(t);
        return t;
    }

    public void transfer(String fromAccNo, String pin, String toAccNo, double amount) {
        Account from = authenticateAccount(fromAccNo, pin);
        Account to   = getAccount(toAccNo);  // no PIN needed for recipient

        if (fromAccNo.equals(toAccNo)) throw new BankingException("Cannot transfer to the same account.");
        if (amount <= 0) throw new BankingException("Transfer amount must be positive.");
        if (amount > from.getBalance()) throw new BankingException("Insufficient funds.");
        if (from.getBalance() - amount < 100) throw new BankingException("Transfer would breach minimum balance.");

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        String txnId = BankingUtil.generateTransactionId();
        from.addTransaction(new Transaction(txnId, Transaction.Type.TRANSFER_OUT, amount, from.getBalance(),
            "Transfer to " + toAccNo + " (" + to.getAccountHolder() + ")"));
        to.addTransaction(new Transaction(BankingUtil.generateTransactionId(), Transaction.Type.TRANSFER_IN, amount, to.getBalance(),
            "Transfer from " + fromAccNo + " (" + from.getAccountHolder() + ")"));
    }

    // ─────────────────── Account Management ───────────────────

    public void changePin(String accountNumber, String oldPin, String newPin) {
        Account acc = authenticateAccount(accountNumber, oldPin);
        if (newPin.length() != 4 || !newPin.matches("\\d+"))
            throw new BankingException("New PIN must be exactly 4 digits.");
        if (newPin.equals(oldPin)) throw new BankingException("New PIN cannot be the same as the old PIN.");
        acc.setPin(newPin);
    }

    public void closeAccount(String accountNumber, String pin) {
        Account acc = authenticateAccount(accountNumber, pin);
        acc.setActive(false);
    }

    public double checkBalance(String accountNumber, String pin) {
        return authenticateAccount(accountNumber, pin).getBalance();
    }

    public List<Transaction> getMiniStatement(String accountNumber, String pin, int count) {
        Account acc = authenticateAccount(accountNumber, pin);
        List<Transaction> all = acc.getTransactions();
        int from = Math.max(0, all.size() - count);
        return all.subList(from, all.size());
    }

    public List<Transaction> getFullStatement(String accountNumber, String pin) {
        Account acc = authenticateAccount(accountNumber, pin);
        return acc.getTransactions();
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }
}
