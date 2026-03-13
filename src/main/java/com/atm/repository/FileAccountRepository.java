package com.atm.repository;

import com.atm.model.Account;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple file-backed repository for accounts.
 *
 * Uses Java serialization to persist a map of account number -> Account.
 */
public class FileAccountRepository implements AccountRepository {
    private final File storageFile;
    private final Map<String, Account> accounts;

    public FileAccountRepository(String pathToStorage) {
        this.storageFile = new File(pathToStorage);
        this.accounts = loadAccounts();
    }

    @Override
    public synchronized Account findByAccountNumber(String accountNumber) {
        return accounts.get(accountNumber);
    }

    @Override
    public synchronized boolean exists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    @Override
    public synchronized void saveAccount(Account account) {
        accounts.put(account.getAccountNumber(), account);
        persist();
    }

    private synchronized void persist() {
        try {
            File parent = storageFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileOutputStream fos = new FileOutputStream(storageFile);
                 ObjectOutputStream oos = new ObjectOutputStream(fos)) {
                oos.writeObject(accounts);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save accounts to disk", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Account> loadAccounts() {
        if (!storageFile.exists()) {
            return new HashMap<>();
        }

        try (FileInputStream fis = new FileInputStream(storageFile);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            Object object = ois.readObject();
            if (object instanceof Map) {
                return (Map<String, Account>) object;
            }
            throw new RuntimeException("Unexpected data in storage file: " + object.getClass());
        } catch (IOException | ClassNotFoundException e) {
            // If loading fails, start fresh. Existing file may be corrupted.
            return new HashMap<>();
        }
    }
}
