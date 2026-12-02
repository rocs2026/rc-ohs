package com.rocs.rc.ohs.app.facade.person.impl;

import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.dao.person.PersonDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests the {@link PersonFacadeImpl} class without a real database.
 */
class PersonFacadeImplTest {

    private static final String JOWAN_ID =
            "f04cac48-889d-4a62-9a2b-a274406ece20";

    private PersonDao personDao;

    private PersonFacadeImpl facade;

    @BeforeEach
    void setUp() {
        personDao = mock(PersonDao.class);

        facade = new PersonFacadeImpl(personDao);
    }

    /**
     * Test find patient by full name.
     */
    @Test
    void testFindPatient() {
        Person person = new Person();
        person.setId(JOWAN_ID);
        person.setMiddleName("Carl");
        when(personDao.findPatientsByName("Jowan", "Quirona"))
                .thenReturn(List.of(person));

        Person patient = facade.findPatientByName("Jowan Carl Quirona");

        assertEquals(JOWAN_ID, patient.getId());
    }

    /**
     * Test find patient with an unknown name.
     */
    @Test
    void testFindUnknown() {
        when(personDao.findPatientsByName("Maria", "Santos"))
                .thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> facade.findPatientByName("Maria Santos"));
    }
}
