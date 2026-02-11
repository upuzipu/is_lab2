package ru.ifmo.lab1.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ru.ifmo.lab1.dao.DragonCaveDAO;
import ru.ifmo.lab1.model.DragonCave;

import java.util.List;
import java.util.Optional;

@Stateless
public class DragonCaveService {
    @Inject
    private DragonCaveDAO caveDAO;

    public DragonCave createCave(DragonCave cave) {
        return caveDAO.create(cave);
    }

    public Optional<DragonCave> getCaveById(Long id) {
        return caveDAO.findById(id);
    }

    public List<DragonCave> getAllCaves() {
        return caveDAO.findAll();
    }

    public DragonCave updateCave(DragonCave cave) {
        return caveDAO.update(cave);
    }

    public void deleteCave(Long id) {
        Optional<DragonCave> cave = caveDAO.findById(id);
        if (cave.isPresent()) {
            caveDAO.delete(cave.get());
        }
    }
}

