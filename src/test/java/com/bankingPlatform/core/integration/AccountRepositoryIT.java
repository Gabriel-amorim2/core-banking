package com.bankingPlatform.core.integration;

import com.bankingPlatform.core.account.entity.Account;
import com.bankingPlatform.core.account.entity.AccountStatus;
import com.bankingPlatform.core.account.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class AccountRepositoryIT extends ItegrationTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    @Transactional
    void shouldPersistAndFindAccountByUserId() {
        UUID userId = UUID.randomUUID();

        Account account = createdAccount(userId);
        Account savedAccount = accountRepository.saveAndFlush(account);

        Optional<Account> result = accountRepository.findByUserId(userId);


        assertNotNull(savedAccount.getId());
        assertTrue(result.isPresent());

        Account foundAccount = result.get();

        assertEquals(userId, foundAccount.getUserId());
        assertEquals("BRL", foundAccount.getCurrency());
        assertEquals(
                0, foundAccount.getBalance().compareTo(new BigDecimal("500.00"))
        );
        assertEquals(AccountStatus.ACTIVE, foundAccount.getStatus());
    }


    @Test
    @Transactional
    void shouldReturnEmptyWhenAccountDoesNotExist() {

        UUID userId = UUID.randomUUID();

        Optional<Account> savedAccount = accountRepository.findByUserId(userId);

        assertTrue(savedAccount.isEmpty());

    }

    @Test
    @Transactional
    void shouldDeleteAccountByUserId() {

        UUID userId = UUID.randomUUID();

        Account account = createdAccount(userId);
        accountRepository.saveAndFlush(account);

        accountRepository.deleteByUserId(userId);
        accountRepository.flush();

        Optional<Account> result =
                accountRepository.findByUserId(userId);

        assertTrue(result.isEmpty());
    }

    @Test
    @Transactional
    void shouldFindAccountsByIdsForUpdate(){

        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();

        Account account1 = createdAccount(userId1);
        Account account2 = createdAccount(userId2);

        accountRepository.saveAllAndFlush(List.of(account1,account2));

        List<Account> allByIdForUpdate = accountRepository.findAllByIdForUpdate(List.of(account1.getId(), account2.getId()));

        assertTrue(allByIdForUpdate.stream().anyMatch(account -> account.getId().equals(account2.getId())));
        assertTrue(allByIdForUpdate.stream().anyMatch(account -> account.getId().equals(account2.getId())));

    }

    public Account createdAccount(UUID userId){
        Account account = new Account();
        account.setUserId(userId);
        account.setBalance(new BigDecimal("500")); // validar saldo. tem que ser = 0
        account.setCurrency("BRL");
        account.setStatus(AccountStatus.ACTIVE);
        account.setCreatedAt(Instant.now());
        return account;
    }



}



