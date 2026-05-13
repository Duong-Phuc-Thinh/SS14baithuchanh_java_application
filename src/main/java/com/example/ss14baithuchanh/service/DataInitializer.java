package com.example.ss14baithuchanh.service;

import com.example.ss14baithuchanh.entity.Account;
import com.example.ss14baithuchanh.repository.AccountRepository;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SessionFactory sessionFactory;
    private final AccountRepository accountRepository;

    public DataInitializer(EntityManagerFactory entityManagerFactory, AccountRepository accountRepository) {
        this.sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
        this.accountRepository = accountRepository;
    }

    @Override
    public void run(String... args) {
        Session session = sessionFactory.getCurrentSession();
        Transaction transaction = session.beginTransaction();
        try {
            if (accountRepository.count() == 0) {
                accountRepository.save(new Account("Nguyen Van An", BigDecimal.valueOf(5000)));
                accountRepository.save(new Account("Tran Thi Binh", BigDecimal.valueOf(3000)));
                accountRepository.save(new Account("Le Minh Chau", BigDecimal.valueOf(7000)));
            }
            transaction.commit();
        } catch (RuntimeException exception) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw exception;
        }
    }
}
