package com.bankingPlatform.core.ledger.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@Table(name="ledger_entries")
@Immutable
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID transaction_id;
    @Column(nullable = false)
    private UUID accountId;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EntryType type; // DEBIT ou CREDIT
    @Column(nullable = false)
    private BigDecimal amount;
    @Column(nullable = false)
    private LocalDateTime createdAt;
}
