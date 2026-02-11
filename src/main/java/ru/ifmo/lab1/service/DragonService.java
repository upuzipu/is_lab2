package ru.ifmo.lab1.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ru.ifmo.lab1.dao.DragonDAO;
import ru.ifmo.lab1.dao.DragonCaveDAO;
import ru.ifmo.lab1.dao.PersonDAO;
import ru.ifmo.lab1.exception.UniquenessException;
import ru.ifmo.lab1.model.Coordinates;
import ru.ifmo.lab1.model.Dragon;
import ru.ifmo.lab1.model.DragonCave;
import ru.ifmo.lab1.model.Person;
import ru.ifmo.lab1.model.enums.DragonCharacter;
import ru.ifmo.lab1.model.enums.DragonType;
import ru.ifmo.lab1.websocket.DragonUpdateNotifier;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class DragonService {
    private static final Logger LOG = Logger.getLogger(DragonService.class.getName());
    @Inject
    private DragonDAO dragonDAO;

    @Inject
    private DragonCaveDAO caveDAO;

    @Inject
    private PersonDAO personDAO;

    @Inject
    private DragonUpdateNotifier updateNotifier;

    public Dragon createDragon(Dragon dragon) {
        checkUniquenessConstraintsForCreate(dragon);
        Dragon created = dragonDAO.createWithRelations(dragon);
        updateNotifier.notifyDragonCreated(created);
        return created;
    }

    /** Ограничения уникальности на уровне приложения: имя в пещере, координаты. Проверка до создания пещеры. */
    private void checkUniquenessConstraintsForCreate(Dragon dragon) {
        DragonCave cave = dragon.getCave();
        String name = dragon.getName();
        if (name != null && cave != null) {
            if (cave.getId() != null) {
                if (dragonDAO.existsByNameAndCaveId(name, cave.getId())) {
                    throw new UniquenessException("В этой пещере уже есть дракон с именем \"" + name + "\". Выберите другое имя или другую пещеру.");
                }
            } else {
                if (dragonDAO.existsByNameAndCaveAttributes(name, cave.getDepth(), cave.getNumberOfTreasures())) {
                    throw new UniquenessException("Дракон с именем \"" + name + "\" уже есть в пещере с такой же глубиной и количеством сокровищ. Укажите другое имя или другие параметры пещеры.");
                }
            }
        }
        Coordinates c = dragon.getCoordinates();
        if (c != null && dragonDAO.existsByCoordinates(c.getX(), c.getY())) {
            throw new UniquenessException("В точке с координатами (" + c.getX() + ", " + c.getY() + ") уже находится дракон. Укажите другие координаты.");
        }
        if (cave != null && cave.getId() == null) {
            caveDAO.create(cave);
        }
    }

    public Optional<Dragon> getDragonById(Integer id) {
        return dragonDAO.findById(id);
    }

    public List<Dragon> getAllDragons() {
        return dragonDAO.findAll();
    }

    public List<Dragon> getDragonsPaginated(int first, int pageSize) {
        return dragonDAO.findAll(first, pageSize);
    }

    public long getDragonsCount() {
        return dragonDAO.count();
    }

    public List<Dragon> filterByName(String nameFilter) {
        if (nameFilter == null || nameFilter.trim().isEmpty()) {
            return getAllDragons();
        }
        return dragonDAO.filterByName(nameFilter);
    }

    public Dragon updateDragon(Dragon dragon) {
        if (dragon.getCave() != null && dragon.getCave().getId() == null) {
            caveDAO.create(dragon.getCave());
        }
        if (dragon.getKiller() != null && dragon.getKiller().getId() == null) {
            personDAO.create(dragon.getKiller());
        }
        checkUniquenessConstraintsForUpdate(dragon);
        Dragon updated = dragonDAO.update(dragon);
        updateNotifier.notifyDragonUpdated(updated);
        return updated;
    }

    private void checkUniquenessConstraintsForUpdate(Dragon dragon) {
        Integer id = dragon.getId();
        if (id == null) return;
        DragonCave cave = dragon.getCave();
        String name = dragon.getName();
        if (name != null && cave != null && cave.getId() != null) {
            if (dragonDAO.existsByNameAndCaveIdExcept(name, cave.getId(), id)) {
                throw new UniquenessException("В этой пещере уже есть дракон с именем \"" + name + "\". Выберите другое имя или другую пещеру.");
            }
        }
        Coordinates c = dragon.getCoordinates();
        if (c != null && dragonDAO.existsByCoordinatesExcept(c.getX(), c.getY(), id)) {
            throw new UniquenessException("В точке с координатами (" + c.getX() + ", " + c.getY() + ") уже находится другой дракон. Укажите другие координаты.");
        }
    }

    public void deleteDragon(Integer id, Integer reassignKillerId) {
        if (id == null) return;
        if (reassignKillerId != null) {
            Optional<Dragon> dragonOpt = dragonDAO.findById(id);
            if (dragonOpt.isPresent()) {
                Dragon dragon = dragonOpt.get();
                List<Dragon> relatedDragons = dragonDAO.findAll().stream()
                    .filter(d -> d.getKiller() != null && dragon.getKiller() != null && d.getKiller().getId().equals(dragon.getKiller().getId()))
                    .toList();
                Optional<Person> newKiller = personDAO.findById(Long.valueOf(reassignKillerId));
                if (newKiller.isPresent()) {
                    for (Dragon d : relatedDragons) {
                        d.setKiller(newKiller.get());
                        dragonDAO.update(d);
                    }
                }
            }
        }
        int deleted = dragonDAO.deleteByIdNative(id);
        if (deleted > 0) {
            updateNotifier.notifyDragonDeleted(id);
        }
    }

    public boolean deleteDragonByType(DragonType type) {
        if (type == null) return false;
        Integer deletedId = dragonDAO.deleteOneByTypeNative(type);
        if (deletedId == null) return false;
        updateNotifier.notifyDragonDeleted(deletedId);
        return true;
    }

    public List<Dragon> findDragonsByNamePrefix(String prefix) {
        return dragonDAO.findByNameStartingWith(prefix);
    }

    public List<DragonCharacter> getUniqueCharacters() {
        LOG.log(Level.INFO, "getUniqueCharacters: calling DAO");
        List<DragonCharacter> list = dragonDAO.findUniqueCharacters();
        LOG.log(Level.INFO, "getUniqueCharacters: got {0} items: {1}", new Object[]{list.size(), list});
        return list;
    }

    public void killDragon(Integer dragonId, Long killerId) {
        LOG.log(Level.INFO, "killDragon: dragonId={0}, killerId={1}", new Object[]{dragonId, killerId});
        if (dragonId == null) {
            throw new IllegalArgumentException("Укажите дракона для операции.");
        }
        if (killerId == null) {
            throw new IllegalArgumentException("Укажите персонажа (убийцу дракона).");
        }
        Optional<Dragon> dragonOpt = dragonDAO.findById(dragonId);
        if (dragonOpt.isEmpty()) {
            LOG.log(Level.WARNING, "killDragon: dragon not found for id={0}", dragonId);
            throw new IllegalArgumentException("Дракон с указанным номером не найден.");
        }
        Optional<Person> killerOpt = personDAO.findById(killerId);
        if (killerOpt.isEmpty()) {
            LOG.log(Level.WARNING, "killDragon: person not found for id={0}", killerId);
            throw new IllegalArgumentException("Персонаж с указанным номером не найден.");
        }
        int updated = dragonDAO.setKillerById(dragonId, killerId);
        if (updated == 0) {
            LOG.log(Level.WARNING, "killDragon: no row updated for dragonId={0}", dragonId);
        }
        Dragon updatedDragon = dragonDAO.findById(dragonId).orElse(null);
        if (updatedDragon != null) {
            updateNotifier.notifyDragonUpdated(updatedDragon);
        }
        LOG.log(Level.INFO, "killDragon: done");
    }

    public void killDragon(Integer dragonId, Person killer) {
        if (killer == null || killer.getId() == null) {
            throw new IllegalArgumentException("Укажите персонажа (убийцу дракона) с действующим номером.");
        }
        killDragon(dragonId, killer.getId());
    }
}

