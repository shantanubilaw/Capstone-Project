package com.atm.repository;

import com.atm.model.Account;

/**
 * Repository interface for storing and retrieving accounts.
 */
public interface AccountRepository {
    Account findByAccountNumber(String accountNumber);

    boolean exists(String accountNumber);

    void saveAccount(Account account);
}
