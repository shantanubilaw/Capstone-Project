package com.atm;

import com.atm.controller.ATMController;
import com.atm.repository.AccountRepository;
import com.atm.repository.FileAccountRepository;
import com.atm.repository.JdbcAccountRepository;
import com.atm.view.ConsoleView;

/**
 * Entry point for the ATM Simulation Project.
 *
 * Supports multiple persistence backends: file serialization (default) or JDBC (MySQL/H2).
 */
public class Main {

    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        AccountRepository accountRepository;

        if (args.length > 0 && "--jdbc".equalsIgnoreCase(args[0])) {
            view.showMessage("Using JDBC storage mode. Enter database connection details.");
            String url = view.prompt("JDBC URL (e.g. jdbc:mysql://localhost:3306/atm)");
            String user = view.prompt("DB user");
            String password = view.prompt("DB password");
            accountRepository = new JdbcAccountRepository(url, user, password);
        } else {
            // Data directory is created automatically when accounts are persisted.
            accountRepository = new FileAccountRepository("data/accounts.dat");
        }

        ATMController controller = new ATMController(accountRepository, view);
        controller.start();
    }
}
