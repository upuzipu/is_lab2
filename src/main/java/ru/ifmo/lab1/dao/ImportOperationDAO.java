package ru.ifmo.lab1.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ru.ifmo.lab1.model.ImportOperation;

import java.util.List;

@Stateless
public class ImportOperationDAO {

    @PersistenceContext(unitName = "dragonPU")
    private EntityManager em;

    public ImportOperation create(ImportOperation op) {
        em.persist(op);
        em.flush();
        return op;
    }

    public ImportOperation update(ImportOperation op) {
        return em.merge(op);
    }

    public List<ImportOperation> findAll() {
        TypedQuery<ImportOperation> q = em.createQuery(
            "SELECT o FROM ImportOperation o ORDER BY o.startedAt DESC", ImportOperation.class);
        return q.getResultList();
    }

    public List<ImportOperation> findByUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return findAll();
        }
        TypedQuery<ImportOperation> q = em.createQuery(
            "SELECT o FROM ImportOperation o WHERE o.userId = :uid ORDER BY o.startedAt DESC",
            ImportOperation.class);
        q.setParameter("uid", userId);
        return q.getResultList();
    }

    public ImportOperation findById(Long id) {
        return em.find(ImportOperation.class, id);
    }
}
