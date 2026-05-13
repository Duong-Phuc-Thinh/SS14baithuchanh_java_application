package com.example.ss14baithuchanh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.ss14baithuchanh.entity.Account;
import com.example.ss14baithuchanh.service.BankingService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BankingServiceTests {

    @Autowired
    private BankingService bankingService;

    @Test
    void transferMoneyCommitsAllChanges() {
        Account fromBefore = findAccount(1L);
        Account toBefore = findAccount(2L);

        bankingService.transferMoney(1L, 2L, 100);

        Account fromAfter = findAccount(1L);
        Account toAfter = findAccount(2L);

        assertThat(fromAfter.getBalance()).isEqualByComparingTo(fromBefore.getBalance().subtract(BigDecimal.valueOf(100)));
        assertThat(toAfter.getBalance()).isEqualByComparingTo(toBefore.getBalance().add(BigDecimal.valueOf(100)));
    }

    @Test
    void transferMoneyRollsBackWhenErrorOccursAfterDebit() {
        Account fromBefore = findAccount(1L);
        Account toBefore = findAccount(2L);

        assertThatThrownBy(() -> bankingService.transferMoneyWithFailure(1L, 2L, 50))
                .isInstanceOf(IllegalStateException.class);

        Account fromAfter = findAccount(1L);
        Account toAfter = findAccount(2L);

        assertThat(fromAfter.getBalance()).isEqualByComparingTo(fromBefore.getBalance());
        assertThat(toAfter.getBalance()).isEqualByComparingTo(toBefore.getBalance());
    }

    @Test
    void firstLevelCacheReturnsSameInstanceInsideOneSession() {
        assertThat(bankingService.demonstrateFirstLevelCache(1L)).isTrue();
    }

    private Account findAccount(Long id) {
        List<Account> accounts = bankingService.getAccounts();
        return accounts.stream()
                .filter(account -> account.getId().equals(id))
                .findFirst()
                .orElseThrow();
    }
}
