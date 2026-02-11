package ru.ifmo.lab1.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ru.ifmo.lab1.model.DragonCave;

import java.util.List;
import java.util.Optional;

@Stateless
public class DragonCaveDAO {
    @PersistenceContext(unitName = "dragonPU")
    private EntityManager em;

    public DragonCave create(DragonCave cave) {
        em.persist(cave);
        em.flush();
        return cave;
    }

    public Optional<DragonCave> findById(Long id) {
        return Optional.ofNullable(em.find(DragonCave.class, id));
    }

    public List<DragonCave> findAll() {
        TypedQuery<DragonCave> query = em.createQuery("SELECT c FROM DragonCave c", DragonCave.class);
        return query.getResultList();
    }

    public DragonCave update(DragonCave cave) {
        return em.merge(cave);
    }

    public void delete(DragonCave cave) {
        em.remove(em.contains(cave) ? cave : em.merge(cave));
    }
}

