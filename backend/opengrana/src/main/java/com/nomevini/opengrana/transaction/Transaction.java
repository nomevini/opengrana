package com.nomevini.opengrana.transaction;

import com.github.f4b6a3.uuid.UuidCreator;
import com.nomevini.opengrana.account.Account;
import com.nomevini.opengrana.account.Money;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, updatable = false)
    private UUID publicId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Embedded
    private Money money;

    @Column(name = "posted_at", nullable = false)
    private LocalDate postedAt;

    @Column(nullable = false, length = 255)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionSource source;

    @Column(name = "external_id", length = 255)
    private String externalId;

    @Column(name = "connection_id", length = 255)
    private String connectionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_status", nullable = false, length = 20)
    private ProviderStatus providerStatus = ProviderStatus.POSTED;

    @Column(nullable = false)
    private boolean ignored = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Transaction(Account account,
                       Money money,
                       LocalDate postedAt,
                       String description,
                       TransactionSource source,
                       String externalId,
                       String connectionId,
                       ProviderStatus providerStatus,
                       boolean ignored) {
        this.account = account;
        this.money = money;
        this.postedAt = postedAt;
        this.description = description;
        this.source = source;
        this.externalId = externalId;
        this.connectionId = connectionId;
        this.providerStatus = providerStatus != null ? providerStatus : ProviderStatus.POSTED;
        this.ignored = ignored;
    }

    @PrePersist
    private void prePersist() {
        this.publicId = UuidCreator.getTimeOrderedEpoch();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        if (this.providerStatus == null) {
            this.providerStatus = ProviderStatus.POSTED;
        }
    }

    public UUID getPublicId() {
        return publicId;
    }

    public Money getMoney() {
        return money;
    }
}
