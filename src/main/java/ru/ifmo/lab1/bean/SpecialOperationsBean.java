package ru.ifmo.lab1.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import ru.ifmo.lab1.model.Dragon;
import ru.ifmo.lab1.model.Person;
import ru.ifmo.lab1.model.enums.DragonCharacter;
import ru.ifmo.lab1.model.enums.DragonType;
import ru.ifmo.lab1.service.DragonService;
import ru.ifmo.lab1.service.PersonService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named
@SessionScoped
public class SpecialOperationsBean implements Serializable {
    private static final Logger LOG = Logger.getLogger(SpecialOperationsBean.class.getName());
    @Inject
    private DragonService dragonService;

    @Inject
    private PersonService personService;

    private DragonType selectedType;
    private String namePrefix = "";
    private List<Dragon> namePrefixResults = new ArrayList<>();
    private List<DragonCharacter> uniqueCharacters = new ArrayList<>();
    private Integer dragonToKillId;
    private String teamName = "";
    private List<Person> teamMembers = new ArrayList<>();
    private Person newTeamMember;
    private List<Person> allPersons = new ArrayList<>();
    
    @PostConstruct
    public void init() {
        newTeamMember = new Person();
        newTeamMember.setLocation(new ru.ifmo.lab1.model.Location(0, 0, 0));
        newTeamMember.setWeight(1.0f);
    }

    public void deleteDragonByType() {
        LOG.log(Level.INFO, "deleteDragonByType: selectedType={0}", selectedType);
        try {
            if (selectedType == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Warning", "Please select a dragon type"));
                return;
            }
            boolean deleted = dragonService.deleteDragonByType(selectedType);
            LOG.log(Level.INFO, "deleteDragonByType: service returned deleted={0}", deleted);
            if (deleted) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", 
                        "Dragon with type " + selectedType + " deleted"));
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", 
                        "No dragon with type " + selectedType + " in the database. Add dragons of this type first or choose another type."));
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "deleteDragonByType failed", e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void findByNamePrefix() {
        try {
            namePrefixResults = dragonService.findDragonsByNamePrefix(namePrefix);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", 
                    "Found " + namePrefixResults.size() + " dragons"));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void loadUniqueCharacters() {
        LOG.log(Level.INFO, "loadUniqueCharacters: calling service");
        try {
            uniqueCharacters = dragonService.getUniqueCharacters();
            LOG.log(Level.INFO, "loadUniqueCharacters: got {0} characters: {1}", new Object[]{uniqueCharacters.size(), uniqueCharacters});
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", 
                    "Found " + uniqueCharacters.size() + " unique characters"));
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "loadUniqueCharacters failed", e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void killDragon() {
        try {
            if (dragonToKillId == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Warning", "Please enter Dragon ID"));
                return;
            }
            dragonService.deleteDragon(dragonToKillId, null);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", 
                    "Dragon deleted successfully"));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void addTeamMember() {
        teamMembers.add(newTeamMember);
        newTeamMember = new Person();
        newTeamMember.setLocation(new ru.ifmo.lab1.model.Location(0, 0, 0));
        newTeamMember.setWeight(1.0f);
    }

    public void createKillerTeam() {
        try {
            if (teamMembers.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Warning", "Add at least one member before creating the team"));
                return;
            }
            for (Person member : teamMembers) {
                member.setTeamName(teamName != null ? teamName.trim() : null);
                personService.createPerson(member);
            }
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", 
                    "Killer team created with " + teamMembers.size() + " members"));
            teamMembers.clear();
            teamName = "";
        } catch (Exception e) {
            String msg = getErrorMessage(e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Create team failed: " + msg, null));
        }
    }

    public void loadAllPersons() {
        try {
            allPersons = personService.getAllPersons();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Info", "Loaded " + allPersons.size() + " persons from database"));
        } catch (Exception e) {
            allPersons = new ArrayList<>();
            String msg = getErrorMessage(e);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Load list failed: " + msg, null));
        }
    }

    private String getErrorMessage(Exception e) {
        if (e == null) return "Unknown error";
        if (e instanceof jakarta.validation.ConstraintViolationException) {
            jakarta.validation.ConstraintViolationException cve = (jakarta.validation.ConstraintViolationException) e;
            String violations = cve.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse(null);
            if (violations != null && !violations.isEmpty()) return "Validation: " + violations;
        }
        StringBuilder sb = new StringBuilder();
        Throwable t = e;
        int level = 0;
        while (t != null && level < 10) {
            if (level > 0) sb.append(" | ");
            sb.append(t.getClass().getSimpleName());
            String m = t.getMessage();
            if (m != null && !m.isEmpty()) {
                sb.append(": ").append(m);
                if ((m.contains("team_name") || m.contains("does not exist")) && level == 0)
                    sb.append(". Fix: run in DB: ALTER TABLE persons ADD COLUMN team_name VARCHAR(255);");
            }
            t = t.getCause();
            level++;
        }
        if (sb.length() == 0) sb.append(e.getClass().getSimpleName()).append(" (no message, see server log)");
        return sb.toString();
    }

    public DragonType getSelectedType() { return selectedType; }
    public void setSelectedType(DragonType selectedType) { this.selectedType = selectedType; }

    public String getNamePrefix() { return namePrefix; }
    public void setNamePrefix(String namePrefix) { this.namePrefix = namePrefix; }

    public List<Dragon> getNamePrefixResults() { return namePrefixResults; }

    public List<DragonCharacter> getUniqueCharacters() { return uniqueCharacters; }

    public Integer getDragonToKillId() { return dragonToKillId; }
    public void setDragonToKillId(Integer dragonToKillId) { this.dragonToKillId = dragonToKillId; }


    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public List<Person> getTeamMembers() { return teamMembers; }
    public void setTeamMembers(List<Person> teamMembers) { this.teamMembers = teamMembers; }

    public List<Person> getAllPersons() { return allPersons; }

    public Person getNewTeamMember() { return newTeamMember; }
    public void setNewTeamMember(Person newTeamMember) { this.newTeamMember = newTeamMember; }

    public DragonType[] getDragonTypes() { return DragonType.values(); }
}

