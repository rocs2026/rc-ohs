package com.rocs.rc.ohs.data.dao.person.impl;

import com.rocs.rc.ohs.app.model.enums.gender.Gender;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the {@link PersonDaoImpl} class without a real database.
 * Tests the {@link PersonDaoImpl} class.
 */
class PersonDaoImplTest {

    private static final String JOWAN_ID =
            "f04cac48-889d-4a62-9a2b-a274406ece20";

    /**
     * Tester ID.
     */
    private static final String PERSON_ID = JOWAN_ID;

    /**
     * Test connection provider.
     */
    private PersonDaoImpl.ConnectionProvider connections;
    private MockedStatic<ConnectionHelper> connectionHelper;

    private Connection connection;

    /**
     * Find-persons statement.
     */
    private PreparedStatement findPersons;
    private PreparedStatement statement;

    private ResultSet resultSet;
    /**
     * Person result set.
     */
    private ResultSet personResult;

    /**
     * DAO instance being tested.
     */
    private PersonDaoImpl dao;

    @BeforeEach
    void setUp() throws SQLException {
        connection = mock(Connection.class);
        findPersons = mock(PreparedStatement.class);
        personResult = mock(ResultSet.class);
        connections = mock(PersonDaoImpl.ConnectionProvider.class);

        when(connection.prepareStatement(anyString()))
                .thenReturn(findPersons);
        when(findPersons.executeQuery()).thenReturn(personResult);
        when(connections.get()).thenReturn(connection);

        dao = new PersonDaoImpl(connections);
    }

    @Test
    void findByNameMatch() throws SQLException {
        when(personResult.next()).thenReturn(true, true, false);
        stubPersonRow();

        List<Person> persons = dao.findByName(" Jowan ");

        assertEquals(2, persons.size());
        assertEquals(PERSON_ID, persons.getFirst().getId());
        assertEquals("Jowan", persons.getFirst().getFirstName());
        assertEquals("Carl", persons.getFirst().getMiddleName());
        assertEquals("Quirona", persons.getFirst().getLastName());
        assertEquals(Gender.MALE, persons.getFirst().getGender());
        assertEquals(
                LocalDateTime.of(2005, 3, 14, 0, 0),
                persons.getFirst().getDateOfBirth());
        assertEquals("09171234501",
                persons.getFirst().getContactNumber());

        verify(findPersons).setString(1, "%jowan%");
        verify(findPersons).setString(2, "%jowan%");
    }

    @Test
    void findByNameNull() throws SQLException {
        when(personResult.next()).thenReturn(true, false);
        stubPersonRow();

        when(personResult.getTimestamp("date_of_birth"))
                .thenReturn((Timestamp) null);
        when(personResult.getString("gender"))
                .thenReturn((String) null);
        // Moved to testFindPatient:
        // statement = mock(PreparedStatement.class);
        // resultSet = mock(ResultSet.class);
        // when(connection.prepareStatement(anyString())).thenReturn(statement);
        // when(statement.executeQuery()).thenReturn(resultSet);

        // Not needed with the injected ConnectionProvider:
        // connectionHelper = mockStatic(ConnectionHelper.class);
        // connectionHelper.when(ConnectionHelper::getConnection)
        //         .thenReturn(connection);
        List<Person> persons = dao.findByName("Jowan");

        // dao = new PersonDaoImpl();
        assertEquals(1, persons.size());
        assertNull(persons.getFirst().getDateOfBirth());
        assertNull(persons.getFirst().getGender());
    }

    @AfterEach
    void tearDown() {
        if (connectionHelper != null) {
            connectionHelper.close();
        }
    }

    @Test
    void findByNameMiss() throws SQLException {
        when(personResult.next()).thenReturn(false);

        List<Person> persons = dao.findByName("Nobody");

        assertTrue(persons.isEmpty());
    }

    /**
     * Test find patient by name.
     * @throws SQLException
     */
    @Test
    void testFindPatient() throws SQLException {
        statement = mock(PreparedStatement.class);
        resultSet = mock(ResultSet.class);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("id")).thenReturn(JOWAN_ID);
        when(resultSet.getString("first_name")).thenReturn("Jowan");
        when(resultSet.getString("last_name")).thenReturn("Quirona");

        List<Person> result = dao.findPatientsByName("Jowan", "Quirona");

        verify(statement).setString(1, "Jowan");
        verify(statement).setString(2, "Quirona");
        assertEquals(JOWAN_ID, result.getFirst().getId());
    }

    @Test
    void findByNameFail() throws SQLException {
        doThrow(new SQLException("failed"))
                .when(findPersons).executeQuery();

        assertTrue(dao.findByName("Jowan").isEmpty());
    }

    @Test
    void findByNameBlank() throws SQLException {
        assertTrue(dao.findByName(null).isEmpty());
        assertTrue(dao.findByName("   ").isEmpty());
        verify(connections, never()).get();
    }

    private void stubPersonRow() throws SQLException {
        when(personResult.getString("id")).thenReturn(PERSON_ID);
        when(personResult.getString("first_name")).thenReturn("Jowan");
        when(personResult.getString("middle_name")).thenReturn("Carl");
        when(personResult.getString("last_name")).thenReturn("Quirona");
        when(personResult.getString("email"))
                .thenReturn("jowan123@rocs.edu.ph");
        when(personResult.getTimestamp("date_of_birth"))
                .thenReturn(Timestamp.valueOf(
                        LocalDateTime.of(2005, 3, 14, 0, 0)));
        when(personResult.getString("gender")).thenReturn("Male");
        when(personResult.getString("address")).thenReturn("Langkaan");
        when(personResult.getString("contact_number"))
                .thenReturn("09171234501");
    }
}