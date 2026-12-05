package com.nomevini.opengrana.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public BigDecimal computeDerivedPostedBalance(Long accountId) {
        BigDecimal sum = transactionRepository.sumPostedAmountByAccountId(accountId);
        return sum == null ? BigDecimal.ZERO : sum;
    }
}
