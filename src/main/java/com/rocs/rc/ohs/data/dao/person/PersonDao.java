
package com.rocs.rc.ohs.data.dao.person;

import com.rocs.rc.ohs.app.model.person.Person;

import java.util.List;

/**
 * Defines the data access operations for persons.
 */
public interface PersonDao {

    /**
     * Retrieves persons whose names contain the given text.
     * The search is not case sensitive.
     *
     * @param name the full or partial name to look up.
     * @return the list of matching persons, or an empty list if there is no match.
     */
    List<Person> findByName(String name);

}
