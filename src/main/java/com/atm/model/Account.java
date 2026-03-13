package com.atm.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a bank account in the ATM simulation.
 */
public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String accountNumber;
    private final String pin;
    private double balance;
    private final List<Transaction> transactions;

    public Account(String accountNumber, String pin, double initialBalance) {
        this(accountNumber, pin, initialBalance, new ArrayList<>());
        if (initialBalance > 0) {
            transactions.add(new Transaction(Transaction.Type.DEPOSIT, initialBalance, initialBalance));
        }
    }

    public Account(String accountNumber, String pin, double balance, List<Transaction> transactions) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
        this.transactions = new ArrayList<>(transactions);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public boolean checkPin(String candidatePin) {
        return pin.equals(candidatePin);
    }

    public String getPin() {
        return pin;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance += amount;
        transactions.add(new Transaction(Transaction.Type.DEPOSIT, amount, balance));
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        balance -= amount;
        transactions.add(new Transaction(Transaction.Type.WITHDRAWAL, amount, balance));
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }
}
