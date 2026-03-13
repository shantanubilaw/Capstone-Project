package com.atm.view;

import java.util.List;
import java.util.Scanner;

import com.atm.model.Transaction;

/**
 * Simple console-based view for user interaction.
 */
public class ConsoleView {
    private final Scanner scanner = new Scanner(System.in);

    public void welcome() {
        println("==============================");
        println("  ATM Simulation - Capstone   ");
        println("==============================\n");
    }

    public void showMainMenu() {
        println("Main Menu:");
        println("1) Login");
        println("2) Create new account");
        println("3) Exit\n");
    }

    public void showAccountMenu() {
        println("\nAccount Menu:");
        println("1) Check Balance");
        println("2) Deposit");
        println("3) Withdraw");
        println("4) Transaction History");
        println("5) Export Transaction History (CSV)");
        println("6) Import Transaction History (CSV)");
        println("7) Logout\n");
    }

    public String prompt(String message) {
        System.out.print(message + ": ");
        return scanner.nextLine().trim();
    }

    public int promptInt(String message) {
        while (true) {
            String raw = prompt(message);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                println("Please enter a valid number.");
            }
        }
    }

    public double promptDouble(String message) {
        while (true) {
            String raw = prompt(message);
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                println("Please enter a valid number.");
            }
        }
    }

    public void showMessage(String message) {
        println(message);
    }

    public void showError(String message) {
        println("[ERROR] " + message);
    }

    public void showTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            println("No transactions found.");
            return;
        }
        println("\nTransaction history (most recent first):");
        for (int i = transactions.size() - 1; i >= 0; i--) {
            Transaction t = transactions.get(i);
            println(t.toString());
        }
    }

    public void println(String message) {
        System.out.println(message);
    }
} 
    
