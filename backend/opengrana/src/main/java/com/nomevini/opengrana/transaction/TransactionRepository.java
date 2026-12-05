package com.nomevini.opengrana.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
            SELECT COALESCE(SUM(t.money.amount), 0)
            FROM Transaction t
            WHERE t.account.id = :accountId
              AND t.deletedAt IS NULL
              AND t.providerStatus = 'POSTED'
            """)
    BigDecimal sumPostedAmountByAccountId(@Param("accountId") Long accountId);

    List<Transaction> findAllByAccountIdOrderByPostedAtDescIdDesc(Long accountId);
}
