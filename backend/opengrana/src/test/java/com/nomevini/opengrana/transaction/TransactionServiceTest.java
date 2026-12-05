package com.nomevini.opengrana.transaction;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldReturnZeroWhenSumIsNull() {
        when(transactionRepository.sumPostedAmountByAccountId(1L)).thenReturn(null);

        BigDecimal result = transactionService.computeDerivedPostedBalance(1L);

        assertThat(result).isEqualByComparingTo("0");
    }

    @Test
    void shouldReturnSumFromRepository() {
        when(transactionRepository.sumPostedAmountByAccountId(2L)).thenReturn(new BigDecimal("123.4500"));

        BigDecimal result = transactionService.computeDerivedPostedBalance(2L);

        assertThat(result).isEqualByComparingTo("123.4500");
    }
}
