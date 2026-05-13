package com.example.ss14baithuchanh.repository;

import com.example.ss14baithuchanh.entity.Account;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

    private final SessionFactory sessionFactory;

    public AccountRepository(EntityManagerFactory entityManagerFactory) {
        this.sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    }

    public Account findById(Long id) {
        return sessionFactory.getCurrentSession().get(Account.class, id);
    }

    public List<Account> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Account order by id", Account.class)
                .getResultList();
    }

    public Account updateBalance(Account account) {
        return sessionFactory.getCurrentSession().merge(account);
    }

    public void save(Account account) {
        sessionFactory.getCurrentSession().persist(account);
    }

    public long count() {
        return sessionFactory.getCurrentSession()
                .createQuery("select count(a) from Account a", Long.class)
                .getSingleResult();
    }
}
