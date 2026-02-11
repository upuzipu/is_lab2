package ru.ifmo.lab1.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ru.ifmo.lab1.model.Person;

import java.util.List;
import java.util.Optional;

@Stateless
public class PersonDAO {
    @PersistenceContext(unitName = "dragonPU")
    private EntityManager em;

    public Person create(Person person) {
        em.persist(person);
        em.flush();
        return person;
    }

    public Optional<Person> findById(Long id) {
        return Optional.ofNullable(em.find(Person.class, id));
    }

    public Optional<Person> findByPassportId(String passportId) {
        if (passportId == null || passportId.isBlank()) return Optional.empty();
        TypedQuery<Person> q = em.createQuery("SELECT p FROM Person p WHERE p.passportID = :pid", Person.class);
        q.setParameter("pid", passportId);
        return q.getResultList().stream().findFirst();
    }

    public List<Person> findAll() {
        TypedQuery<Person> query = em.createQuery("SELECT p FROM Person p", Person.class);
        return query.getResultList();
    }

    public Person update(Person person) {
        return em.merge(person);
    }

    public void delete(Person person) {
        em.remove(em.contains(person) ? person : em.merge(person));
    }
}

