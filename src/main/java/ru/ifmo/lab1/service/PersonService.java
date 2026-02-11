package ru.ifmo.lab1.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ru.ifmo.lab1.dao.PersonDAO;
import ru.ifmo.lab1.model.Person;

import java.util.List;
import java.util.Optional;

@Stateless
public class PersonService {
    @Inject
    private PersonDAO personDAO;

    public Person createPerson(Person person) {
        return personDAO.create(person);
    }

    public Optional<Person> getPersonById(Long id) {
        return personDAO.findById(id);
    }

    public List<Person> getAllPersons() {
        return personDAO.findAll();
    }

    public Person updatePerson(Person person) {
        return personDAO.update(person);
    }

    public void deletePerson(Long id) {
        Optional<Person> person = personDAO.findById(id);
        if (person.isPresent()) {
            personDAO.delete(person.get());
        }
    }
}

