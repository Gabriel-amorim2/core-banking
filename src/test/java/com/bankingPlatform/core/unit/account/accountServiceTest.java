package com.bankingPlatform.core.unit.account;

import com.bankingPlatform.core.account.dto.AccountRequest;
import com.bankingPlatform.core.account.dto.AccountResponse;
import com.bankingPlatform.core.account.entity.Account;
import com.bankingPlatform.core.account.infra.exepition.ExistentAccount;
import com.bankingPlatform.core.account.infra.exepition.NonExistentAccount;
import com.bankingPlatform.core.account.repository.AccountRepository;
import com.bankingPlatform.core.account.service.AccountServiceImp;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class accountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImp accountServiceImp;

    @Test
    void getMyAccountTest(){
        UUID userId = UUID.randomUUID();

        Account account = new Account();
        account.setUserId(userId);
        account.setBalance(new BigDecimal("500.00"));

        when(accountRepository.findByUserId(userId))
                .thenReturn(Optional.of(account));

        AccountResponse myAccounts = accountServiceImp.getMyAccounts(userId);

        assertNotNull(myAccounts);
        assertEquals(userId,myAccounts.getUserId());
        assertEquals(0, myAccounts.getBalance().compareTo(new BigDecimal("500.00")) );

        verify(accountRepository).findByUserId(userId);

    }
    @Test
    void AccountDoesNotExistTest(){
        UUID userId = UUID.randomUUID();

        when(accountRepository.findByUserId(userId)).thenReturn(Optional.empty());

        NonExistentAccount accountException = assertThrows(NonExistentAccount.class, ()-> accountServiceImp.getMyAccounts(userId));
        assertEquals("conta inexistente", accountException.getMessage());

        verify(accountRepository).findByUserId(userId);
    }


    @Test
    void createAccountTest(){

        UUID userId = UUID.randomUUID();

        AccountRequest request = new AccountRequest();
        request.setUserId(userId);

        when(accountRepository.findByUserId(userId)).thenReturn(Optional.empty());

        AccountResponse account = accountServiceImp.createAccount(request);

        assertNotNull(account);
        assertEquals(userId, account.getUserId());
        assertEquals("conta criada", account.getMessage());


        verify(accountRepository).findByUserId(userId);

        verify(accountRepository).save(any(Account.class));

    }


    @Test
    void shouldThrowWhenUserAlreadyHasAccount() {

        UUID userId = UUID.randomUUID();

        AccountRequest request = new AccountRequest();
        request.setUserId(userId);

        Account existingAccount = new Account();
        existingAccount.setUserId(userId);
        existingAccount.setBalance(new BigDecimal("500.00"));

        when(accountRepository.findByUserId(userId))
                .thenReturn(Optional.of(existingAccount));

        ExistentAccount exception = assertThrows(
                ExistentAccount.class,
                () -> accountServiceImp.createAccount(request)
        );

        assertEquals(
                "the account with this userId already exists",
                exception.getMessage()
        );


        verify(accountRepository, never())
                .save(any(Account.class));
    }


}
