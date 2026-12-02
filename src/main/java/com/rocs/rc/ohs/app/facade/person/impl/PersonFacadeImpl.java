package com.rocs.rc.ohs.app.facade.person.impl;

import com.rocs.rc.ohs.app.facade.person.PersonFacade;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.dao.person.PersonDao;
import com.rocs.rc.ohs.data.dao.person.impl.PersonDaoImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Implements the person operations of the clinic system.
 */
public class PersonFacadeImpl implements PersonFacade {

    private final PersonDao personDao;

    /**
     * Creates a facade that uses the default data access object.
     */
    public PersonFacadeImpl() {
        this(new PersonDaoImpl());
    }

    /**
     * Creates a facade that uses the given data access object.
     *
     * @param newPersonDao The DAO of the persons.
     */
    public PersonFacadeImpl(PersonDao newPersonDao) {
        this.personDao = newPersonDao;
    }

    @Override
    public Person findPatientByName(String fullName)
            throws IllegalArgumentException {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Patient name is required.");
        }
        String[] words = fullName.trim().split("\\s+");
        if (words.length < 2) {
            throw new IllegalArgumentException(
                    "Type the first and last name of the patient.");
        }
        String middleName = null;
        if (words.length > 2) {
            middleName = String.join(" ",
                    Arrays.copyOfRange(words, 1, words.length - 1));
        }
        List<Person> matches = new ArrayList<>();
        for (Person person : personDao.findPatientsByName(
                words[0], words[words.length - 1])) {
            if (middleName == null
                    || middleName.equalsIgnoreCase(person.getMiddleName())) {
                matches.add(person);
            }
        }
        if (matches.isEmpty()) {
            throw new IllegalArgumentException("No patient has that name.");
        }
        if (matches.size() > 1) {
            throw new IllegalArgumentException(
                    "More than one patient has that name.");
        }
        return matches.get(0);
    }
}
