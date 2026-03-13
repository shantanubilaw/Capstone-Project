package com.atm.util;

import com.atm.model.Transaction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilities for exporting and importing transaction history as CSV.
 */
public final class CsvTransactionIO {
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private CsvTransactionIO() {}

    public static void exportToCsv(List<Transaction> transactions, Path output) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("timestamp,type,amount,balanceAfter");
        for (Transaction t : transactions) {
            lines.add(String.format("%s,%s,%.2f,%.2f",
                    t.getTimestamp().format(TIMESTAMP_FORMAT),
                    t.getType(),
                    t.getAmount(),
                    t.getBalanceAfter()));
        }
        Files.createDirectories(output.getParent());
        Files.write(output, lines);
    }

    public static List<Transaction> importFromCsv(Path input) throws IOException {
        List<String> lines = Files.readAllLines(input);
        List<Transaction> transactions = new ArrayList<>();
        // Skip header if present
        int start = 0;
        if (!lines.isEmpty() && lines.get(0).toLowerCase().startsWith("timestamp")) {
            start = 1;
        }
        for (int i = start; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split(",");
            if (parts.length < 4) {
                continue;
            }
            LocalDateTime timestamp = LocalDateTime.parse(parts[0], TIMESTAMP_FORMAT);
            Transaction.Type type = Transaction.Type.valueOf(parts[1]);
            double amount = Double.parseDouble(parts[2]);
            double balanceAfter = Double.parseDouble(parts[3]);
            transactions.add(new Transaction(type, amount, balanceAfter, timestamp));
        }
        return transactions;
    }
}
