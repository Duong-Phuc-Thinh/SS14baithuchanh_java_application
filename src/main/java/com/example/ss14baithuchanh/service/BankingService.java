package com.example.ss14baithuchanh.service;

import com.example.ss14baithuchanh.entity.Account;
import com.example.ss14baithuchanh.entity.TransactionLog;
import com.example.ss14baithuchanh.entity.TransactionStatus;
import com.example.ss14baithuchanh.repository.AccountRepository;
import com.example.ss14baithuchanh.repository.TransactionLogRepository;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

@Service
public class BankingService {

    private final SessionFactory sessionFactory;
    private final AccountRepository accountRepository;
    private final TransactionLogRepository transactionLogRepository;

    public BankingService(EntityManagerFactory entityManagerFactory,
                          AccountRepository accountRepository,
                          TransactionLogRepository transactionLogRepository) {
        this.sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
        this.accountRepository = accountRepository;
        this.transactionLogRepository = transactionLogRepository;
    }

    public List<Account> getAccounts() {
        return executeRead(accountRepository::findAll);
    }

    public List<TransactionLog> getLogs() {
        return executeRead(transactionLogRepository::findAll);
    }

    public void transferMoney(Long fromId, Long toId, double amount) {
        transferMoney(fromId, toId, amount, false);
    }

    public void transferMoneyWithFailure(Long fromId, Long toId, double amount) {
        transferMoney(fromId, toId, amount, true);
    }

    public boolean demonstrateFirstLevelCache(Long accountId) {
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = session.beginTransaction();
        try {
            Account firstLoad = session.get(Account.class, accountId);
            Account secondLoad = session.get(Account.class, accountId);
            boolean sameInstance = firstLoad == secondLoad;
            transaction.commit();
            return sameInstance;
        } catch (RuntimeException exception) {
            rollback(transaction);
            throw exception;
        }
    }

    private void transferMoney(Long fromId, Long toId, double amount, boolean simulateFailure) {
        BigDecimal transferAmount = validateTransferInput(fromId, toId, amount);
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = session.beginTransaction();
        try {
            Account fromAccount = accountRepository.findById(fromId);
            Account toAccount = accountRepository.findById(toId);

            if (fromAccount == null || toAccount == null) {
                throw new IllegalArgumentException("Tai khoan nguon hoac dich khong ton tai.");
            }
            if (fromAccount.getBalance().compareTo(transferAmount) < 0) {
                throw new IllegalArgumentException("So du tai khoan nguon khong du.");
            }

            fromAccount.setBalance(fromAccount.getBalance().subtract(transferAmount));
            accountRepository.updateBalance(fromAccount);

            if (simulateFailure) {
                throw new IllegalStateException("Loi gia lap sau khi tru tien tai khoan nguon.");
            }

            toAccount.setBalance(toAccount.getBalance().add(transferAmount));
            accountRepository.updateBalance(toAccount);
            transactionLogRepository.saveLog(new TransactionLog(fromId, toId, transferAmount, TransactionStatus.SUCCESS));

            transaction.commit();
        } catch (RuntimeException exception) {
            rollback(transaction);
            saveFailureLog(fromId, toId, transferAmount);
            throw exception;
        }
    }

    private BigDecimal validateTransferInput(Long fromId, Long toId, double amount) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Vui long chon tai khoan nguon va tai khoan dich.");
        }
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Tai khoan nguon va tai khoan dich phai khac nhau.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("So tien chuyen phai lon hon 0.");
        }
        return BigDecimal.valueOf(amount);
    }

    private void saveFailureLog(Long fromId, Long toId, BigDecimal amount) {
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = session.beginTransaction();
        try {
            transactionLogRepository.saveLog(new TransactionLog(fromId, toId, amount, TransactionStatus.FAILED));
            transaction.commit();
        } catch (RuntimeException logException) {
            rollback(transaction);
        }
    }

    private <T> T executeRead(ReadOperation<T> readOperation) {
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = session.beginTransaction();
        try {
            T result = readOperation.execute();
            transaction.commit();
            return result;
        } catch (RuntimeException exception) {
            rollback(transaction);
            throw exception;
        }
    }

    private void rollback(Transaction transaction) {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }
    }

    @FunctionalInterface
    private interface ReadOperation<T> {
        T execute();
    }
}
