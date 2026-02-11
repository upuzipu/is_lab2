package ru.ifmo.lab1.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import ru.ifmo.lab1.model.*;
import ru.ifmo.lab1.model.enums.*;
import ru.ifmo.lab1.service.DragonService;
import ru.ifmo.lab1.service.DragonCaveService;
import ru.ifmo.lab1.service.PersonService;
import ru.ifmo.lab1.websocket.DragonUpdateNotifier;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Named
@SessionScoped
public class DragonBean implements Serializable {
    @Inject
    private DragonService dragonService;

    @Inject
    private DragonCaveService caveService;

    @Inject
    private PersonService personService;


    private List<Dragon> dragons;
    private List<Dragon> filteredDragons;
    private Dragon selectedDragon;
    private Dragon newDragon;
    private int first = 0;
    private int pageSize = 10;
    private String nameFilter = "";
    private String sortColumn = "id";
    private boolean sortAscending = true;

    private List<DragonCave> availableCaves;
    private List<Person> availablePersons;

    private Integer viewDragonId;

    @PostConstruct
    public void init() {
        try {
            loadDragons();
        } catch (Exception e) {
            dragons = new ArrayList<>();
            filteredDragons = new ArrayList<>();
        }
        try {
            loadAvailableCaves();
        } catch (Exception e) {
            availableCaves = new ArrayList<>();
        }
        try {
            loadAvailablePersons();
        } catch (Exception e) {
            availablePersons = new ArrayList<>();
        }
        newDragon = new Dragon();
        initializeNewDragon();
    }

    private void initializeNewDragon() {
        newDragon.setCoordinates(new Coordinates(0, 0));
        newDragon.setCave(new DragonCave());
        newDragon.setHead(new DragonHead());
    }

    public void loadDragons() {
        dragons = dragonService.getAllDragons();
        applyFilters();
    }

    public void refreshDragonsOnView() {
        if (!FacesContext.getCurrentInstance().isPostback()) {
            loadDragons();
        }
    }

    public void loadAvailableCaves() {
        availableCaves = caveService.getAllCaves();
    }

    public void loadAvailablePersons() {
        availablePersons = personService.getAllPersons();
    }

    public void applyFilters() {
        if (nameFilter == null || nameFilter.trim().isEmpty()) {
            filteredDragons = new ArrayList<>(dragons);
        } else {
            filteredDragons = dragons.stream()
                .filter(d -> d.getName() != null && d.getName().equals(nameFilter))
                .collect(Collectors.toList());
        }
        sortDragons();
    }

    public void clearFilter() {
        nameFilter = "";
        applyFilters();
    }

    public void sortDragons() {
        if (filteredDragons == null) return;
        
        filteredDragons.sort((d1, d2) -> {
            int result = 0;
            switch (sortColumn) {
                case "id":
                    result = Integer.compare(d1.getId(), d2.getId());
                    break;
                case "name":
                    result = (d1.getName() != null && d2.getName() != null) 
                        ? d1.getName().compareTo(d2.getName()) : 0;
                    break;
                case "age":
                    result = Integer.compare(d1.getAge(), d2.getAge());
                    break;
                case "type":
                    result = (d1.getType() != null && d2.getType() != null)
                        ? d1.getType().compareTo(d2.getType()) : 0;
                    break;
                case "character":
                    result = d1.getCharacter().compareTo(d2.getCharacter());
                    break;
            }
            return sortAscending ? result : -result;
        });
    }

    public void sortBy(String column) {
        if (sortColumn.equals(column)) {
            sortAscending = !sortAscending;
        } else {
            sortColumn = column;
            sortAscending = true;
        }
        sortDragons();
    }

    public void createDragon() {
        try {
            if (newDragon.getHead() != null && newDragon.getHead().getSize() == null) {
                newDragon.setHead(null);
            }
            dragonService.createDragon(newDragon);
            loadDragons();
            initializeNewDragon();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Dragon created successfully"));
        } catch (Exception e) {
            String msg = getErrorMessage(e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
        }
    }

    private String getErrorMessage(Exception e) {
        if (e instanceof jakarta.validation.ConstraintViolationException) {
            jakarta.validation.ConstraintViolationException cve = (jakarta.validation.ConstraintViolationException) e;
            String violations = cve.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse(null);
            if (violations != null && !violations.isEmpty()) return violations;
        }
        Throwable t = e;
        while (t != null) {
            String m = t.getMessage();
            if (m != null && !m.isEmpty()) return m;
            m = t.getLocalizedMessage();
            if (m != null && !m.isEmpty()) return m;
            t = t.getCause();
        }
        return e.getClass().getSimpleName() + " (see server log for details)";
    }

    public void updateDragon() {
        try {
            dragonService.updateDragon(selectedDragon);
            loadDragons();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Dragon updated successfully"));
        } catch (Exception e) {
            String msg = getErrorMessage(e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
        }
    }

    public void deleteDragon(Integer id) {
        try {
            dragonService.deleteDragon(id, null);
            loadDragons();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Dragon deleted successfully"));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void selectDragon(Integer id) {
        if (id == null) return;
        selectedDragon = dragonService.getDragonById(id).orElse(null);
        if (selectedDragon == null) {
            selectedDragon = new Dragon();
            initializeNewDragon();
        }
    }

    public void loadDragonForView() {
        if (viewDragonId != null) {
            selectDragon(viewDragonId);
        } else if (selectedDragon == null || selectedDragon.getId() == null) {
            selectedDragon = new Dragon();
            initializeNewDragon();
        }
    }

    public List<Dragon> getPaginatedDragons() {
        int start = first;
        int end = Math.min(start + pageSize, filteredDragons.size());
        if (start >= filteredDragons.size()) {
            return new ArrayList<>();
        }
        return filteredDragons.subList(start, end);
    }

    public int getTotalPages() {
        return (int) Math.ceil((double) filteredDragons.size() / pageSize);
    }

    public void nextPage() {
        if (first + pageSize < filteredDragons.size()) {
            first += pageSize;
        }
    }

    public void previousPage() {
        if (first >= pageSize) {
            first -= pageSize;
        } else {
            first = 0;
        }
    }

    public void firstPage() {
        first = 0;
    }

    public void lastPage() {
        first = (getTotalPages() - 1) * pageSize;
    }

    public List<Dragon> getDragons() { return dragons; }
    public void setDragons(List<Dragon> dragons) { this.dragons = dragons; }

    public Dragon getSelectedDragon() { return selectedDragon; }
    public void setSelectedDragon(Dragon selectedDragon) { this.selectedDragon = selectedDragon; }

    public Dragon getNewDragon() { return newDragon; }
    public void setNewDragon(Dragon newDragon) { this.newDragon = newDragon; }

    public int getFirst() { return first; }
    public void setFirst(int first) { this.first = first; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public String getNameFilter() { return nameFilter; }
    public void setNameFilter(String nameFilter) { 
        this.nameFilter = nameFilter;
        applyFilters();
    }

    public List<DragonCave> getAvailableCaves() { return availableCaves; }
    public List<Person> getAvailablePersons() { return availablePersons; }

    public Color[] getColors() { return Color.values(); }
    public DragonType[] getDragonTypes() { return DragonType.values(); }
    public DragonCharacter[] getDragonCharacters() { return DragonCharacter.values(); }

    public Integer getViewDragonId() { return viewDragonId; }
    public void setViewDragonId(Integer viewDragonId) { this.viewDragonId = viewDragonId; }
}

