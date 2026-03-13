package com.atm.repository;

import com.atm.model.Account;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class FileAccountRepositoryTest {
    private final File storage = new File("target/test-data/accounts.dat");

    @AfterEach
    void cleanup() {
        if (storage.exists()) {
            storage.delete();
        }
    }

    @Test
    void saveAndLoadAccount() {
        FileAccountRepository repo = new FileAccountRepository(storage.getPath());
        Account account = new Account("A1", "1234", 10);
        repo.saveAccount(account);

        FileAccountRepository reloaded = new FileAccountRepository(storage.getPath());
        Account fetched = reloaded.findByAccountNumber("A1");
        assertNotNull(fetched);
        assertEquals(10, fetched.getBalance());
        assertTrue(fetched.checkPin("1234"));
    }
}
