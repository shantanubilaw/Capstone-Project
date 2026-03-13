package com.atm.controller;

import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.repository.AccountRepository;
import com.atm.util.CsvTransactionIO;
import com.atm.view.ConsoleView;

/**
 * Controller that orchestrates user input and model updates.
 */
public class ATMController {
    private final AccountRepository repository;
    private final ConsoleView view;

    public ATMController(AccountRepository repository, ConsoleView view) {
        this.repository = repository;
        this.view = view;
    }

    public void start() {
        view.welcome();

        while (true) {
            view.showMainMenu();
            int choice = view.promptInt("Select an option");
            switch (choice) {
                case 1:
                    loginFlow();
                    break;
                case 2:
                    createAccountFlow();
                    break;
                case 3:
                    view.showMessage("Thank you for using the ATM simulation. Goodbye!");
                    return;
                default:
                    view.showError("Invalid option. Please try again.");
            }
        }
    }

    private void loginFlow() {
        String accountNumber = view.prompt("Account Number");
        String pin = view.prompt("PIN");

        Account account = repository.findByAccountNumber(accountNumber);
        if (account == null || !account.checkPin(pin)) {
            view.showError("Invalid account number or PIN.");
            return;
        }

        view.showMessage("Login successful!\n");
        accountMenu(account);
    }

    private void createAccountFlow() {
        view.showMessage("Create a new account");

        String accountNumber;
        while (true) {
            accountNumber = view.prompt("Choose an account number");
            if (accountNumber.isEmpty()) {
                view.showError("Account number cannot be empty.");
                continue;
            }
            if (repository.exists(accountNumber)) {
                view.showError("Account number already exists. Pick another.");
                continue;
            }
            break;
        }

        String pin;
        while (true) {
            pin = view.prompt("Choose a 4-digit PIN");
            if (pin.length() < 4) {
                view.showError("PIN must be at least 4 digits.");
                continue;
            }
            break;
        }

        double initialDeposit = view.promptDouble("Initial deposit (0 for none)");
        if (initialDeposit < 0) {
            view.showError("Initial deposit cannot be negative. Setting to 0.");
            initialDeposit = 0;
        }

        Account account = new Account(accountNumber, pin, initialDeposit);
        repository.saveAccount(account);
        view.showMessage("Account created successfully! You can now log in.");
    }

    private void accountMenu(Account account) {
        while (true) {
            view.showAccountMenu();
            int choice = view.promptInt("Choose an action");
            switch (choice) {
                case 1:
                    view.showMessage(String.format("Current balance: %.2f", account.getBalance()));
                    break;
                case 2:
                    handleDeposit(account);
                    break;
                case 3:
                    handleWithdrawal(account);
                    break;
                case 4:
                    view.showTransactions(account.getTransactions());
                    break;
                case 5:
                    exportTransactionHistory(account);
                    break;
                case 6:
                    importTransactionHistory(account);
                    break;
                case 7:
                    view.showMessage("Logging out...\n");
                    repository.saveAccount(account);
                    return;
                default:
                    view.showError("Invalid option. Please try again.");
            }
        }
    }

    private void exportTransactionHistory(Account account) {
        String path = view.prompt("Enter output CSV file path");
        try {
            CsvTransactionIO.exportToCsv(account.getTransactions(), java.nio.file.Path.of(path));
            view.showMessage("Transaction history exported to " + path);
        } catch (Exception e) {
            view.showError("Failed to export CSV: " + e.getMessage());
        }
    }

    private void importTransactionHistory(Account account) {
        String path = view.prompt("Enter CSV file path to import");
        try {
            java.util.List<Transaction> imported = CsvTransactionIO.importFromCsv(java.nio.file.Path.of(path));
            for (Transaction t : imported) {
                if (t.getType() == Transaction.Type.DEPOSIT) {
                    account.deposit(t.getAmount());
                } else {
                    account.withdraw(t.getAmount());
                }
            }
            repository.saveAccount(account);
            view.showMessage("Imported " + imported.size() + " transactions from CSV.");
        } catch (Exception e) {
            view.showError("Failed to import CSV: " + e.getMessage());
        }
    }

    private void handleDeposit(Account account) {
        double amount = view.promptDouble("Enter deposit amount");
        try {
            account.deposit(amount);
            repository.saveAccount(account);
            view.showMessage(String.format("Deposited %.2f. New balance: %.2f", amount, account.getBalance()));
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void handleWithdrawal(Account account) {
        double amount = view.promptDouble("Enter withdrawal amount");
        try {
            account.withdraw(amount);
            repository.saveAccount(account);
            view.showMessage(String.format("Withdrew %.2f. New balance: %.2f", amount, account.getBalance()));
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        }
    }
}
