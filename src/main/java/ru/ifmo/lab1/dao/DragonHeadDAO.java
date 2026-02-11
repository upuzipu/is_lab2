package ru.ifmo.lab1.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ru.ifmo.lab1.model.DragonHead;

import java.util.List;
import java.util.Optional;

@Stateless
public class DragonHeadDAO {
    @PersistenceContext(unitName = "dragonPU")
    private EntityManager em;

    public DragonHead create(DragonHead head) {
        em.persist(head);
        em.flush();
        return head;
    }

    public Optional<DragonHead> findById(Long id) {
        return Optional.ofNullable(em.find(DragonHead.class, id));
    }

    public List<DragonHead> findAll() {
        TypedQuery<DragonHead> query = em.createQuery("SELECT h FROM DragonHead h", DragonHead.class);
        return query.getResultList();
    }

    public DragonHead update(DragonHead head) {
        return em.merge(head);
    }

    public void delete(DragonHead head) {
        em.remove(em.contains(head) ? head : em.merge(head));
    }
}

