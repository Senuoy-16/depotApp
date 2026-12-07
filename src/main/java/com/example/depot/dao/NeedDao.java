
package com.example.depot.dao;

import com.example.depot.model.Need;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

import java.util.List;
import java.util.Set;

@ApplicationScoped
public class NeedDao {

    @PersistenceContext(unitName = "DepotDS")
    private EntityManager em;

    @Inject
    private Validator validator;

    /** Validates the entity (Bean Validation) and throws ConstraintViolationException before any SQL. */
    @Transactional
    public void save(Need n) {
        validate(n);
        em.persist(n);
    }

    private void validate(Need n) {
        Set<ConstraintViolation<Need>> violations = validator.validate(n);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    public Need findById(Long id) {
        return em.find(Need.class, id);
    }

    public Need findByIdAndUserId(Long id, Long userId) {
        return em.createQuery(
                        "SELECT n FROM Need n WHERE n.id = :id AND n.user.id = :uid",
                        Need.class)
                .setParameter("id", id)
                .setParameter("uid", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public Need findByUserId(Long userId) {
        return em.createQuery(
                        "SELECT n FROM Need n WHERE n.user.id = :id",
                        Need.class)
                .setParameter("id", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
