package com.atm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void deposit_increasesBalanceAndAddsTransaction() {
        Account account = new Account("123", "0000", 0);
        account.deposit(50);

        assertEquals(50, account.getBalance());
        assertFalse(account.getTransactions().isEmpty());
        assertEquals(Transaction.Type.DEPOSIT, account.getTransactions().get(0).getType());
    }

    @Test
    void withdraw_decreasesBalanceAndAddsTransaction() {
        Account account = new Account("123", "0000", 100);
        account.withdraw(40);

        assertEquals(60, account.getBalance());
        assertEquals(2, account.getTransactions().size());
        assertEquals(Transaction.Type.WITHDRAWAL, account.getTransactions().get(1).getType());
    }

    @Test
    void withdraw_moreThanBalance_throws() {
        Account account = new Account("123", "0000", 10);
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(20));
    }

    @Test
    void checkPin_works() {
        Account account = new Account("123", "9999", 0);
        assertTrue(account.checkPin("9999"));
        assertFalse(account.checkPin("0000"));
    }
}
