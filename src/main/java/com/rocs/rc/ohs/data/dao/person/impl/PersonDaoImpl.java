package com.rocs.rc.ohs.data.dao.person.impl;

import com.rocs.rc.ohs.app.model.enums.gender.Gender;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.person.PersonDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Handles database operations for person records.
 * JDBC implementation of {@link PersonDao}.
 */
public class PersonDaoImpl implements PersonDao {

    interface ConnectionProvider {
        Connection get() throws SQLException;
    }

    private final ConnectionProvider connections;

    /** Creates a DAO that uses the shared connection helper. */
    public PersonDaoImpl() {
        this(ConnectionHelper::getConnection);
    }

    PersonDaoImpl(ConnectionProvider connectionProvider) {
        this.connections = connectionProvider;
    }

    /**
     * Searches for persons using their name.
     *
     * @param firstName the name to search
     * @return a list of matching persons
     */
    @Override
    public List<Person> findPatientsByName(String firstName,
                                           String lastName) {
        List<Person> persons = new ArrayList<>();
        try (Connection connection = connections.get();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.FIND_PERSON_BY_NAME_STATEMENT)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Person person = new Person();
                    person.setId(resultSet.getString("id"));
                    person.setFirstName(resultSet.getString("first_name"));
                    person.setMiddleName(resultSet.getString("middle_name"));
                    person.setLastName(resultSet.getString("last_name"));
                    persons.add(person);
                }
            }
        } catch (SQLException ex) {
            System.out.println(
                    "Could not find the patient: " + ex.getMessage());
        }
        return persons;
    }

    @Override
    public List<Person> findByName(String name) {
        List<Person> matchingPersons = new ArrayList<>();

        if (name == null || name.trim().isEmpty()) {
            return matchingPersons;
        }

        String searchValue = createSearchPattern(name);

        try (Connection connection = connections.get();
             PreparedStatement statement =
                     connection.prepareStatement(
                             QueryConstants.SELECT_BY_NAME_SQL)) {

            applyNameSearch(statement, searchValue);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    matchingPersons.add(mapPerson(resultSet));
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to search for persons.");
            e.printStackTrace();
        }

        return matchingPersons;
    }

    private String createSearchPattern(String name) {
        return "%" + name.trim().toLowerCase(Locale.ROOT) + "%";
    }

    private void applyNameSearch(
            PreparedStatement statement, String searchValue)
            throws SQLException {

        statement.setString(1, searchValue);
        statement.setString(2, searchValue);
    }

    /**
     * Converts a database row into a Person object.
     *
     * @param resultSet the current database result
     * @return the mapped person
     * @throws SQLException if a column cannot be read
     */
    private Person mapPerson(ResultSet resultSet) throws SQLException {
        Person person = new Person();

        person.setId(resultSet.getString("id"));
        person.setFirstName(resultSet.getString("first_name"));
        person.setMiddleName(resultSet.getString("middle_name"));
        person.setLastName(resultSet.getString("last_name"));
        person.setEmail(resultSet.getString("email"));

        Timestamp birthDate = resultSet.getTimestamp("date_of_birth");

        if (birthDate != null) {
            person.setDateOfBirth(birthDate.toLocalDateTime());
        }

        person.setGender(mapGender(resultSet.getString("gender")));
        person.setAddress(resultSet.getString("address"));
        person.setContactNumber(resultSet.getString("contact_number"));

        return person;
    }

    /**
     * Converts a database gender value into its corresponding Gender enum.
     *
     * @param databaseValue the gender value retrieved from the database
     * @return the matching Gender enum, or null if no match exists
     */
    private Gender mapGender(String databaseValue) {
        if (databaseValue == null) {
            return null;
        }

        for (Gender gender : Gender.values()) {
            if (databaseValue.equals(gender.getValue())) {
                return gender;
            }
        }

        return null;
    }
}
