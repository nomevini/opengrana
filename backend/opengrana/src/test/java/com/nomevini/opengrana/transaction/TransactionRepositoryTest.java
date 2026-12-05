package com.nomevini.opengrana.transaction;

import com.nomevini.opengrana.account.Account;
import com.nomevini.opengrana.account.AccountStatus;
import com.nomevini.opengrana.account.AccountType;
import com.nomevini.opengrana.account.Money;
import com.nomevini.opengrana.user.Role;
import com.nomevini.opengrana.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
class TransactionRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private EntityManager entityManager;

    private User owner;
    private Account account;

    @BeforeEach
    void setUp() {
        owner = User.builder()
                .name("Owner")
                .email("owner@email.com")
                .password("hash")
                .role(Role.USER)
                .active(true)
                .build();
        entityManager.persist(owner);
        account = new Account(owner, "Conta", AccountType.CHECKING,
                new Money(new BigDecimal("1000.00"), "BRL"));
        entityManager.persist(account);
        entityManager.flush();
    }

    @Test
    void shouldSumOnlyPostedNonDeletedTransactions() {
        persistTx(new BigDecimal("200.0000"), ProviderStatus.POSTED, false, null);
        persistTx(new BigDecimal("50.0000"), ProviderStatus.POSTED, true, null); // ignored ainda soma
        persistTx(new BigDecimal("30.0000"), ProviderStatus.PENDING, false, null);
        persistTx(new BigDecimal("-10.0000"), ProviderStatus.REVERSED, false, null);
        persistTx(new BigDecimal("15.0000"), ProviderStatus.POSTED, false, LocalDateTime.now()); // soft-deleted, não soma

        entityManager.flush();
        entityManager.clear();

        BigDecimal sum = transactionRepository.sumPostedAmountByAccountId(account.getId());

        // 200 + 50 (ignored entra) = 250
        assertThat(sum).isEqualByComparingTo("250.0000");
    }

    @Test
    void shouldListByAccountOrderedByPostedAtDescIdDesc() {
        persistTx(new BigDecimal("10.0000"), ProviderStatus.POSTED, false, null, LocalDate.of(2026, 1, 1));
        persistTx(new BigDecimal("20.0000"), ProviderStatus.POSTED, false, null, LocalDate.of(2026, 1, 3));
        persistTx(new BigDecimal("30.0000"), ProviderStatus.POSTED, false, null, LocalDate.of(2026, 1, 2));

        entityManager.flush();
        entityManager.clear();

        var list = transactionRepository.findAllByAccountIdOrderByPostedAtDescIdDesc(account.getId());

        assertThat(list).hasSize(3);
        assertThat(list.get(0).getPostedAt()).isEqualTo(LocalDate.of(2026, 1, 3));
        assertThat(list.get(2).getPostedAt()).isEqualTo(LocalDate.of(2026, 1, 1));
    }

    private void persistTx(BigDecimal amount, ProviderStatus status, boolean ignored, LocalDateTime deletedAt) {
        persistTx(amount, status, ignored, deletedAt, LocalDate.of(2026, 2, 1));
    }

    private void persistTx(BigDecimal amount, ProviderStatus status, boolean ignored, LocalDateTime deletedAt, LocalDate postedAt) {
        Transaction tx = new Transaction(
                account,
                new Money(amount, "BRL"),
                postedAt,
                "Teste",
                TransactionSource.MANUAL,
                null,
                null,
                status,
                ignored
        );
        entityManager.persist(tx);
        if (deletedAt != null) {
            entityManager.flush();
            entityManager.createNativeQuery("UPDATE transactions SET deleted_at = ? WHERE id = ?")
                    .setParameter(1, deletedAt)
                    .setParameter(2, tx.getId())
                    .executeUpdate();
        }
    }
}
