package com.atm.repository;

import com.atm.model.Account;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JdbcAccountRepositoryTest {

    @Test
    void saveAndLoadAccount_usingH2() {
        String url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1";
        JdbcAccountRepository repo = new JdbcAccountRepository(url, "sa", "");

        Account account = new Account("A2", "4321", 50);
        repo.saveAccount(account);

        Account loaded = repo.findByAccountNumber("A2");
        assertNotNull(loaded);
        assertEquals(50, loaded.getBalance());
        assertTrue(loaded.checkPin("4321"));
    }
}
