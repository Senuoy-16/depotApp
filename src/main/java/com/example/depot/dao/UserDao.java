package com.example.depot.dao;

import com.example.depot.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UserDao {

    @PersistenceContext(unitName = "DepotDS")
    private EntityManager em;

    @Transactional
    public void save(User u) { em.persist(u); }

    public User findByEmail(String email) {
        return em.createQuery(
                        "SELECT u FROM User u WHERE u.email = :e", User.class)
                .setParameter("e", email)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public boolean emailExists(String email) {
        Long n = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.email = :e", Long.class)
                .setParameter("e", email).getSingleResult();
        return n > 0;
    }
}