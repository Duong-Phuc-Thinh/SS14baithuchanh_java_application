package com.example.ss14baithuchanh.repository;

import com.example.ss14baithuchanh.entity.TransactionLog;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class TransactionLogRepository {

    private final SessionFactory sessionFactory;

    public TransactionLogRepository(EntityManagerFactory entityManagerFactory) {
        this.sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    }

    public void saveLog(TransactionLog transactionLog) {
        sessionFactory.getCurrentSession().persist(transactionLog);
    }

    public List<TransactionLog> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from TransactionLog order by createdAt desc, id desc", TransactionLog.class)
                .getResultList();
    }
}
