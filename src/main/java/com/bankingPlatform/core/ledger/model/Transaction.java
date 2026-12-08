package com.bankingPlatform.core.ledger.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Data
@Table(name = "Ledger_transactions")
public class Transaction {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID initiator_user_id;

    @Column(unique = true, nullable = false)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column( nullable = false)
    private TransactionType type;
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column( nullable = false, length = 64)
    private String request_hash;

    @Enumerated(EnumType.STRING)
    @Column( nullable = false)
    private TransactionStatus status;

    @Column(updatable = false)
    private Instant createdAt;

    @Column(updatable = false)
    private Instant completedAt;
}
