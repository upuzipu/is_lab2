package ru.ifmo.lab1.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ru.ifmo.lab1.model.Dragon;
import ru.ifmo.lab1.model.DragonCave;
import ru.ifmo.lab1.model.Person;
import ru.ifmo.lab1.model.enums.DragonCharacter;
import ru.ifmo.lab1.model.enums.DragonType;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class DragonDAO {
    private static final Logger LOG = Logger.getLogger(DragonDAO.class.getName());

    @PersistenceContext(unitName = "dragonPU")
    private EntityManager em;

    public Dragon create(Dragon dragon) {
        em.persist(dragon);
        em.flush();
        return dragon;
    }

    public Dragon createWithRelations(Dragon dragon) {
        if (dragon.getCave() != null && dragon.getCave().getId() == null) {
            em.persist(dragon.getCave());
            em.flush();
        }
        if (dragon.getKiller() != null && dragon.getKiller().getId() == null) {
            em.persist(dragon.getKiller());
            em.flush();
        }
        em.persist(dragon);
        em.flush();
        return dragon;
    }

    public Optional<Dragon> findById(Integer id) {
        return Optional.ofNullable(em.find(Dragon.class, id));
    }

    public int setKillerById(Integer dragonId, Long killerId) {
        jakarta.persistence.Query q = em.createNativeQuery("UPDATE dragons SET killer_id = ?1 WHERE id = ?2");
        q.setParameter(1, killerId);
        q.setParameter(2, dragonId);
        int updated = q.executeUpdate();
        em.flush();
        return updated;
    }

    public Integer deleteOneByTypeNative(DragonType type) {
        if (type == null) return null;
        jakarta.persistence.Query sel = em.createNativeQuery("SELECT id FROM dragons WHERE type = ?1 LIMIT 1");
        sel.setParameter(1, type.name());
        List<?> rows = sel.getResultList();
        if (rows.isEmpty()) return null;
        Object row0 = rows.get(0);
        Number idNum = row0 instanceof Object[] ? (Number) ((Object[]) row0)[0] : (Number) row0;
        Integer id = idNum.intValue();
        jakarta.persistence.Query del = em.createNativeQuery("DELETE FROM dragons WHERE id = ?1");
        del.setParameter(1, id);
        del.executeUpdate();
        em.flush();
        return id;
    }

    public List<Dragon> findAll() {
        TypedQuery<Dragon> query = em.createQuery("SELECT d FROM Dragon d", Dragon.class);
        return query.getResultList();
    }

    public List<Dragon> findAll(int first, int pageSize) {
        TypedQuery<Dragon> query = em.createQuery("SELECT d FROM Dragon d ORDER BY d.id", Dragon.class);
        query.setFirstResult(first);
        query.setMaxResults(pageSize);
        return query.getResultList();
    }

    public long count() {
        TypedQuery<Long> query = em.createQuery("SELECT COUNT(d) FROM Dragon d", Long.class);
        return query.getSingleResult();
    }

    public List<Dragon> findByNameStartingWith(String prefix) {
        TypedQuery<Dragon> query = em.createQuery(
            "SELECT d FROM Dragon d WHERE d.name LIKE :prefix ORDER BY d.id", Dragon.class);
        query.setParameter("prefix", prefix + "%");
        return query.getResultList();
    }
    
    public boolean deleteByTypeUsingFunction(DragonType type) {
        jakarta.persistence.Query query = em.createNativeQuery(
            "SELECT delete_dragon_by_type(:type)");
        query.setParameter("type", type.toString());
        Object result = query.getSingleResult();
        return result != null && (Boolean) result;
    }

    public List<Dragon> findByType(DragonType type) {
        LOG.log(Level.INFO, "findByType: type={0}", type);
        TypedQuery<Dragon> query = em.createQuery(
            "SELECT d FROM Dragon d WHERE d.type = :type ORDER BY d.id", Dragon.class);
        query.setParameter("type", type);
        List<Dragon> list = query.getResultList();
        LOG.log(Level.INFO, "findByType: found {0} dragons, ids={1}", new Object[]{list.size(), list.stream().map(Dragon::getId).toList()});
        return list;
    }

    public List<Dragon> filterByName(String nameFilter) {
        TypedQuery<Dragon> query = em.createQuery(
            "SELECT d FROM Dragon d WHERE d.name = :name ORDER BY d.id", Dragon.class);
        query.setParameter("name", nameFilter);
        return query.getResultList();
    }

    public Dragon update(Dragon dragon) {
        LOG.log(Level.INFO, "update: dragonId={0}, killerId={1}", new Object[]{dragon.getId(), dragon.getKiller() != null ? dragon.getKiller().getId() : null});
        Dragon merged = em.merge(dragon);
        em.flush();
        LOG.log(Level.INFO, "update: merged and flushed");
        return merged;
    }

    public void delete(Dragon dragon) {
        Integer id = dragon != null ? dragon.getId() : null;
        boolean contained = em.contains(dragon);
        LOG.log(Level.INFO, "delete(Dragon): id={0}, contained={1}", new Object[]{id, contained});
        Dragon managed = contained ? dragon : em.merge(dragon);
        em.remove(managed);
        em.flush();
        LOG.log(Level.INFO, "delete(Dragon): removed and flushed");
    }

    public void deleteById(Integer id) {
        Dragon dragon = em.find(Dragon.class, id);
        if (dragon != null) {
            em.remove(dragon);
            em.flush();
        }
    }

    public int deleteByIdNative(Integer id) {
        if (id == null) return 0;
        jakarta.persistence.Query q = em.createNativeQuery("DELETE FROM dragons WHERE id = ?1");
        q.setParameter(1, id);
        int n = q.executeUpdate();
        em.flush();
        return n;
    }

    public List<DragonCharacter> findUniqueCharacters() {
        LOG.log(Level.INFO, "findUniqueCharacters: executing native query");
        List<?> rows = em.createNativeQuery("SELECT DISTINCT \"character\" FROM dragons WHERE \"character\" IS NOT NULL").getResultList();
        List<DragonCharacter> list = rows.stream()
            .map(row -> row instanceof Object[] ? ((Object[]) row)[0] : row)
            .map(obj -> obj == null ? null : DragonCharacter.valueOf(String.valueOf(obj).trim()))
            .filter(c -> c != null)
            .distinct()
            .toList();
        LOG.log(Level.INFO, "findUniqueCharacters: result size={0}, values={1}", new Object[]{list.size(), list});
        return list;
    }

    public List<DragonCharacter> findUniqueCharactersJpql() {
        LOG.log(Level.INFO, "findUniqueCharactersJpql: executing JPQL");
        TypedQuery<DragonCharacter> query = em.createQuery(
            "SELECT DISTINCT d.character FROM Dragon d WHERE d.character IS NOT NULL", DragonCharacter.class);
        List<DragonCharacter> list = query.getResultList();
        LOG.log(Level.INFO, "findUniqueCharactersJpql: result size={0}, values={1}", new Object[]{list.size(), list});
        return list;
    }
    
    public boolean existsByNameAndCaveId(String name, Long caveId) {
        if (name == null || caveId == null) return false;
        TypedQuery<Long> q = em.createQuery(
            "SELECT COUNT(d) FROM Dragon d WHERE d.name = :name AND d.cave.id = :caveId", Long.class);
        q.setParameter("name", name.trim());
        q.setParameter("caveId", caveId);
        return q.getSingleResult() > 0;
    }

    public boolean existsByNameAndCaveAttributes(String name, Double depth, int numberOfTreasures) {
        if (name == null || depth == null) return false;
        TypedQuery<Long> q = em.createQuery(
            "SELECT COUNT(d) FROM Dragon d WHERE d.name = :name AND d.cave.depth = :depth AND d.cave.numberOfTreasures = :num", Long.class);
        q.setParameter("name", name.trim());
        q.setParameter("depth", depth);
        q.setParameter("num", numberOfTreasures);
        return q.getSingleResult() > 0;
    }

    public boolean existsByNameAndCaveIdExcept(String name, Long caveId, Integer excludeDragonId) {
        if (name == null || caveId == null) return false;
        TypedQuery<Long> q = em.createQuery(
            "SELECT COUNT(d) FROM Dragon d WHERE d.name = :name AND d.cave.id = :caveId AND d.id <> :excludeId", Long.class);
        q.setParameter("name", name.trim());
        q.setParameter("caveId", caveId);
        q.setParameter("excludeId", excludeDragonId);
        return q.getSingleResult() > 0;
    }

    public boolean existsByCoordinates(float x, int y) {
        TypedQuery<Long> q = em.createQuery(
            "SELECT COUNT(d) FROM Dragon d WHERE d.coordinates.x = :x AND d.coordinates.y = :y", Long.class);
        q.setParameter("x", x);
        q.setParameter("y", y);
        return q.getSingleResult() > 0;
    }

    public boolean existsByCoordinatesExcept(float x, int y, Integer excludeDragonId) {
        TypedQuery<Long> q = em.createQuery(
            "SELECT COUNT(d) FROM Dragon d WHERE d.coordinates.x = :x AND d.coordinates.y = :y AND d.id <> :excludeId", Long.class);
        q.setParameter("x", x);
        q.setParameter("y", y);
        q.setParameter("excludeId", excludeDragonId);
        return q.getSingleResult() > 0;
    }

    public List<DragonCharacter> findUniqueCharactersUsingFunction() {
        jakarta.persistence.Query query = em.createNativeQuery(
            "SELECT character FROM get_unique_characters()");
        List<?> rows = query.getResultList();
        return rows.stream()
            .map(row -> row instanceof Object[] ? ((Object[]) row)[0] : row)
            .map(obj -> DragonCharacter.valueOf(String.valueOf(obj)))
            .toList();
    }
}

