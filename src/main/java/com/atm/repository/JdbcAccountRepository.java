package com.atm.repository;

import com.atm.model.Account;
import com.atm.model.Transaction;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * A simple JDBC repository implementation backed by a relational database.
 *
 * This implementation is designed to work with MySQL but can also operate with other
 * JDBC-compatible databases (e.g., H2 for tests) as long as the required tables exist.
 */
public class JdbcAccountRepository implements AccountRepository {
    private static final String CREATE_ACCOUNTS_SQL =
            "CREATE TABLE IF NOT EXISTS accounts (" +
                    "account_number VARCHAR(64) PRIMARY KEY, " +
                    "pin VARCHAR(64) NOT NULL, " +
                    "balance DOUBLE NOT NULL" +
                    ")";

    private static final String CREATE_TRANSACTIONS_SQL =
            "CREATE TABLE IF NOT EXISTS transactions (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "account_number VARCHAR(64) NOT NULL, " +
                    "timestamp VARCHAR(64) NOT NULL, " +
                    "type VARCHAR(32) NOT NULL, " +
                    "amount DOUBLE NOT NULL, " +
                    "balance_after DOUBLE NOT NULL, " +
                    "FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE" +
                    ")";

    private final String url;
    private final String user;
    private final String password;

    public JdbcAccountRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        ensureSchema();
    }

    @Override
    public Account findByAccountNumber(String accountNumber) {
        try (Connection conn = getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement("SELECT pin, balance FROM accounts WHERE account_number = ?")) {
                stmt.setString(1, accountNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    String pin = rs.getString("pin");
                    double balance = rs.getDouble("balance");
                    List<Transaction> transactions = loadTransactions(conn, accountNumber);
                    return createAccountWithTransactions(accountNumber, pin, balance, transactions);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load account from database", e);
        }
    }

    @Override
    public boolean exists(String accountNumber) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM accounts WHERE account_number = ?")) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check account existence", e);
        }
    }

    @Override
    public void saveAccount(Account account) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                upsertAccount(conn, account);
                deleteTransactions(conn, account.getAccountNumber());
                insertTransactions(conn, account);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save account to database", e);
        }
    }

    private void ensureSchema() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_ACCOUNTS_SQL);
            stmt.execute(CREATE_TRANSACTIONS_SQL);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database schema", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private List<Transaction> loadTransactions(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT timestamp, type, amount, balance_after FROM transactions WHERE account_number = ? ORDER BY id ASC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (rs.next()) {
                    String timestampText = rs.getString("timestamp");
                    Transaction.Type type = Transaction.Type.valueOf(rs.getString("type"));
                    double amount = rs.getDouble("amount");
                    double balanceAfter = rs.getDouble("balance_after");
                    LocalDateTime timestamp = LocalDateTime.parse(timestampText, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    transactions.add(new Transaction(type, amount, balanceAfter, timestamp));
                }
                return transactions;
            }
        }
    }

    private Account createAccountWithTransactions(String accountNumber, String pin, double balance, List<Transaction> transactions) {
        return new Account(accountNumber, pin, balance, transactions);
    }

    private void upsertAccount(Connection conn, Account account) throws SQLException {
        String sql;
        if (url.startsWith("jdbc:mysql")) {
            sql = "INSERT INTO accounts (account_number, pin, balance) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE pin = VALUES(pin), balance = VALUES(balance)";
        } else {
            // H2 or other databases with MERGE support
            sql = "MERGE INTO accounts (account_number, pin, balance) KEY(account_number) VALUES (?, ?, ?)";
        }
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, account.getAccountNumber());
            stmt.setString(2, account.getPin());
            stmt.setDouble(3, account.getBalance());
            stmt.executeUpdate();
        }
    }

    private void deleteTransactions(Connection conn, String accountNumber) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM transactions WHERE account_number = ?")) {
            stmt.setString(1, accountNumber);
            stmt.executeUpdate();
        }
    }

    private void insertTransactions(Connection conn, Account account) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, timestamp, type, amount, balance_after) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Transaction t : account.getTransactions()) {
                stmt.setString(1, account.getAccountNumber());
                stmt.setString(2, t.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                stmt.setString(3, t.getType().name());
                stmt.setDouble(4, t.getAmount());
                stmt.setDouble(5, t.getBalanceAfter());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }
}
