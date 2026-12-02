package com.rocs.rc.ohs.app.facade.person;

import com.rocs.rc.ohs.app.model.person.Person;

/**
 * Defines the person operations of the clinic system.
 */
public interface PersonFacade {

    /**
     * Finds the patient with the given full name, so the staff can type
     * the name of the patient instead of an ID.
     *
     * @param fullName The first, middle (optional) and last name.
     * @return The {@link Person} with that name.
     * @throws IllegalArgumentException If the name is missing, no patient
     *         has it, or more than one patient has it.
     */
    Person findPatientByName(String fullName)
            throws IllegalArgumentException;
}
