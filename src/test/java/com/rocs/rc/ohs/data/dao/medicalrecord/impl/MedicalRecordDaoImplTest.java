
package com.rocs.rc.ohs.data.dao.medicalrecord.impl;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Verifies the search and update operations provided by the medical record DAO.
 * These tests use mocked database objects instead of an actual database.
 */
class MedicalRecordDaoImplTest {

    /**
     * Holds the static mock used to control database connection creation.
     */
    private MockedStatic<ConnectionHelper> helper;

    /**
     * Represents the database connection used during DAO operations.
     */
    @Mock
    private Connection connection;

    /**
     * Simulates the prepared SQL statement sent to the database.
     */
    @Mock
    private PreparedStatement statement;

    /**
     * Supplies the mocked rows returned by a database query.
     */
    private ResultSet resultSet;

    /**
     * Provides access to the search functionality being tested.
     */
    private MedicalRecordDao dao;

    /**
     * Provides access to the medical record update implementation.
     */
    private MedicalRecordDaoImpl medicalRecordDao;

    /**
     * Prepares the mocked JDBC objects and connects them to the DAO
     * before each individual test is executed.
     *
     * @throws SQLException if preparing the mocked database objects fails
     */
    @BeforeEach
    void setUp() throws SQLException {
        connection = mock(Connection.class);
        statement = mock(PreparedStatement.class);
        resultSet = mock(ResultSet.class);

        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);

        helper = mockStatic(ConnectionHelper.class);
        helper.when(ConnectionHelper::getConnection).thenReturn(connection);

        dao = new MedicalRecordDaoImpl();
        medicalRecordDao = new MedicalRecordDaoImpl(connection);
    }

    /**
     * Releases the static ConnectionHelper mock after a test finishes
     * to prevent it from affecting other tests.
     */
    @AfterEach
    void tearDown() {
        helper.close();
    }

    /**
     * Builds a sample medical record containing the information
     * needed by the update test cases.
     *
     * @param id the identifier assigned to the medical record
     * @param conditions the medical conditions to store in the record
     * @return a MedicalRecord object populated with the supplied values
     */
    private MedicalRecord createMedicalRecord(String id, String conditions) {
        MedicalRecord record = new MedicalRecord();
        record.setId(id);
        record.setMedicalConditions(conditions);
        return record;
    }

    /**
     * Checks whether patient and medical record details are correctly
     * retrieved and converted into a MedicalRecordDTO.
     *
     * @throws SQLException if a mocked result set operation fails
     */
    @Test
    void testSearchValidRecord() throws SQLException {
        LocalDateTime date = LocalDateTime.of(2026, 10, 20, 9, 30);

        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("p_id")).thenReturn("p1");
        when(resultSet.getString("first_name")).thenReturn("Jowan");
        when(resultSet.getString("middle_name")).thenReturn("A");
        when(resultSet.getString("last_name")).thenReturn("Quirona");
        when(resultSet.getString("mr_id")).thenReturn("mr1");
        when(resultSet.getString("medical_conditions")).thenReturn("Asthma");
        when(resultSet.getString("allergies")).thenReturn("Peanut allergy");
        when(resultSet.getString("c_id")).thenReturn("c1");
        when(resultSet.getTimestamp("consultation_date"))
                .thenReturn(Timestamp.valueOf(date));
        when(resultSet.getString("complaint")).thenReturn("Cough");
        when(resultSet.getString("diagnosis")).thenReturn("Infection");
        when(resultSet.getString("treatment")).thenReturn("Antibiotics");

        List<MedicalRecordDTO> searchResults = dao.search("Jowan");

        assertEquals(1, searchResults.size());

        MedicalRecordDTO dto = searchResults.get(0);
        assertEquals("p1", dto.getPatientId());
        assertEquals("Jowan", dto.getFirstName());
        assertEquals("Quirona", dto.getLastName());
        assertEquals("mr1", dto.getMedicalRecordId());
        assertEquals("Asthma", dto.getMedicalConditions());
        assertEquals("Peanut allergy", dto.getAllergies());
        assertEquals("Cough", dto.getComplaint());
        assertEquals("Infection", dto.getDiagnosis());
        assertEquals("Antibiotics", dto.getTreatment());
        assertEquals(date, dto.getConsultationDate());
    }

    /**
     * Ensures that updating a medical record returns false
     * when the database reports that no row was changed.
     *
     * @throws SQLException if the mocked update operation fails
     */
    @Test
    void testUpdateNoId() throws SQLException {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc90";
        String jowanConditions = "Hypertension";

        when(statement.executeUpdate()).thenReturn(0);

        boolean updateResultNoId = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(allisonId, jowanConditions));

        assertFalse(updateResultNoId);
    }

    /**
     * Confirms that a medical record can still be retrieved
     * when its patient does not have an associated consultation.
     *
     * @throws SQLException if reading the mocked query result fails
     */
    @Test
    void testSearchWithoutConsultation() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("p_id")).thenReturn("p1");
        when(resultSet.getString("mr_id")).thenReturn("mr1");
        when(resultSet.getString("c_id")).thenReturn(null);

        List<MedicalRecordDTO> recordsWithoutConsultation =
                dao.search("Jowan");

        assertEquals(1, recordsWithoutConsultation.size());
        assertNull(recordsWithoutConsultation.get(0).getConsultationDate());
    }

    /**
     * Verifies that the update operation reports failure
     * when no matching medical record is updated.
     *
     * @throws SQLException if executing the mocked update fails
     */
    @Test
    void testUpdateWithNullName() throws SQLException {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
        String jowanConditions = "Hypertension";

        when(statement.executeUpdate()).thenReturn(0);

        boolean updateResultNoMatch = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(allisonId, jowanConditions));

        assertFalse(updateResultNoMatch);
    }

    /**
     * Checks whether leading and trailing spaces are removed
     * before the search keyword is used in the SQL parameters.
     *
     * @throws SQLException if the mocked SQL parameter operation fails
     */
    @Test
    void testSearchTrimsKeyword() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        dao.search("  Quirona  ");

        for (int i = 1; i <= 6; i++) {
            verify(statement).setString(i, "%Quirona%");
        }
    }

    /**
     * Tests the successful update scenario by simulating
     * a database response indicating that one row was modified.
     *
     * @throws SQLException if the mocked update statement fails
     */
    @Test
    void testUpdateWithSingleResult() throws SQLException {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";

        when(statement.executeUpdate()).thenReturn(1);

        boolean updateResultSingle = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(jowanId, jowanConditions));

        assertTrue(updateResultSingle);
    }

    /**
     * Makes sure the search method returns an empty collection
     * when the query does not find any matching patient records.
     *
     * @throws SQLException if the mocked query execution fails
     */
    @Test
    void testSearchNoResults() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        List<MedicalRecordDTO> emptySearchResults = dao.search("Unknown");

        assertTrue(emptySearchResults.isEmpty());
    }

    /**
     * Checks that a medical record can be updated using
     * the supplied patient record identifier.
     *
     * @throws SQLException if the database update simulation fails
     */
    @Test
    void testUpdateUsingName() throws SQLException {
        String antonioId = "669ce09d-4086-4497-a76e-8cb9afe2b635";
        String antonioConditions = "Asthma";

        when(statement.executeUpdate()).thenReturn(1);

        boolean updateResultById = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(antonioId, antonioConditions));

        assertTrue(updateResultById);
    }

    /**
     * Validates that null and whitespace-only search inputs
     * produce empty results without preparing a database query.
     */
    @Test
    void testSearchBlankInput() {
        assertTrue(dao.search(null).isEmpty());
        assertTrue(dao.search("   ").isEmpty());

        try {
            verify(connection, never()).prepareStatement(anyString());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that a database failure during searching
     * is converted into a RuntimeException by the DAO.
     *
     * @throws SQLException if configuring the mocked exception fails
     */
    @Test
    void testSearchSqlException() throws SQLException {
        when(statement.executeQuery())
                .thenThrow(new SQLException("Database error"));

        assertThrows(RuntimeException.class,
                () -> dao.search("Jowan"));
    }

    /**
     * Tests the update method when the mocked database confirms
     * that the requested record modification was successful.
     *
     * @throws SQLException if the simulated update encounters an error
     */
    @Test
    void testUpdateMultipleResults() throws SQLException {
        String jowanId = "4e49b71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";

        when(statement.executeUpdate()).thenReturn(1);

        boolean updateResultMultiple = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(jowanId, jowanConditions));

        assertTrue(updateResultMultiple);
    }
}
