package com.nomevini.opengrana.transaction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_matches")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manual_transaction_id", nullable = false, unique = true)
    private Transaction manualTransaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_transaction_id", nullable = false, unique = true)
    private Transaction externalTransaction;

    @Column(name = "confirmed_by", nullable = false, length = 255)
    private String confirmedBy;

    @Column(name = "confirmed_at", nullable = false, updatable = false)
    private LocalDateTime confirmedAt;

    public TransactionMatch(Transaction manualTransaction, Transaction externalTransaction, String confirmedBy) {
        this.manualTransaction = manualTransaction;
        this.externalTransaction = externalTransaction;
        this.confirmedBy = confirmedBy;
    }

    @PrePersist
    private void prePersist() {
        this.confirmedAt = LocalDateTime.now();
    }
}
