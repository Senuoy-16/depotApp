
package com.example.depot.dao;

import com.example.depot.enums.SpaceType;
import com.example.depot.model.Offer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class OfferDao {

    @PersistenceContext(unitName = "DepotDS")
    private EntityManager em;

    @Inject
    private Validator validator;

    /** Validates the entity (Bean Validation) and throws ConstraintViolationException before any SQL. */
    @Transactional
    public void save(Offer o) {
        Set<ConstraintViolation<Offer>> violations = validator.validate(o);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        em.persist(o);
    }

    public Offer findById(Long id) {
        return em.createQuery(
                        "SELECT o FROM Offer o WHERE o.id = :id", Offer.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<Offer> findByUserId(Long userId) {
        return em.createQuery(
                        "SELECT o FROM Offer o WHERE o.user.id = :id",
                        Offer.class)
                .setParameter("id", userId)
                .getResultList();
    }


    public List<Offer> searchOffers(
            Double minArea,
            SpaceType spaceType,
            LocalDate searchStartDate,
            LocalDate searchEndDate,
            Double maxDailyPrice) {

        return em.createQuery(
                        "SELECT o FROM Offer o JOIN FETCH o.user " +
                                "WHERE o.offerSpaceType = :spaceType " +
                                "AND o.offerDailyPrice <= :maxPrice " +
                                "AND o.availableAreaSqm >= :minArea " +
                                "AND o.offerStartDate <= :searchEndDate " +
                                "AND o.offerEndDate >= :searchStartDate",
                        Offer.class
                )
                .setParameter("spaceType", spaceType)
                .setParameter("maxPrice", maxDailyPrice)
                .setParameter("minArea", minArea)
                .setParameter("searchStartDate", searchStartDate)
                .setParameter("searchEndDate", searchEndDate)
                .getResultList();
    }



}
