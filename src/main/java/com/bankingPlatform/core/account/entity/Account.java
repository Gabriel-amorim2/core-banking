package com.bankingPlatform.core.account.entity;

import com.bankingPlatform.core.common.InsufficientFundsException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounts")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false)
    private BigDecimal balance;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public void debit(BigDecimal amount) {

        validateActiveAccount();
        validateAmount(amount);

        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient account balance"
            );
        }

        this.balance = this.balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {

        validateActiveAccount();
        validateAmount(amount);

        this.balance = this.balance.add(amount);
    }

    public void suspend() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active accounts can be suspended"
            );
        }

        this.status = AccountStatus.SUSPENDED;
    }

    public void close() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active accounts can be closed"
            );
        }

        this.status = AccountStatus.CLOSED;
    }

    public void markInactive() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active accounts can become inactive"
            );
        }

        this.status = AccountStatus.INACTIVE;
    }

    public void reactivate() {
        if (this.status != AccountStatus.INACTIVE) {
            throw new IllegalStateException(
                    "Only inactive accounts can be reactivated"
            );
        }

        this.status = AccountStatus.ACTIVE;
    }

    private void validateActiveAccount() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Account is not active"
            );
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }
    }
}

