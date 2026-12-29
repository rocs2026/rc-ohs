package com.rocs.rc.ohs.data.dao.medicalrecord.impl;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the search and update operations of {@link MedicalRecordDaoImpl}.
 */
class MedicalRecordDaoImplTest {

    private MockedStatic<ConnectionHelper> helper;

    private Connection connection;

    private PreparedStatement statement;

    private ResultSet resultSet;

    private MedicalRecordDao dao;

    private MedicalRecordDaoImpl medicalRecordDao;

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

    @AfterEach
    void tearDown() {
        helper.close();
    }

    private MedicalRecord createMedicalRecord(String id, String conditions) {
        MedicalRecord record = new MedicalRecord();
        record.setId(id);
        record.setMedicalConditions(conditions);
        return record;
    }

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
        assertEquals("A", dto.getMiddleName());
        assertEquals("Quirona", dto.getLastName());
        assertEquals("mr1", dto.getMedicalRecordId());
        assertEquals("Asthma", dto.getMedicalConditions());
        assertEquals("Peanut allergy", dto.getAllergies());
        assertEquals("Cough", dto.getComplaint());
        assertEquals("Infection", dto.getDiagnosis());
        assertEquals("Antibiotics", dto.getTreatment());
        assertEquals(date, dto.getConsultationDate());
    }

    @Test
    void testSearchWithoutConsultation() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("p_id")).thenReturn("p1");
        when(resultSet.getString("mr_id")).thenReturn("mr1");

        List<MedicalRecordDTO> recordsWithoutConsultation =
                dao.search("Jowan");

        assertEquals(1, recordsWithoutConsultation.size());
        assertNull(recordsWithoutConsultation.get(0).getConsultationDate());
    }

    @Test
    void testSearchTrimsKeyword() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        dao.search("  Quirona  ");

        final int totalParams = 6;
        for (int i = 1; i <= totalParams; i++) {
            verify(statement).setString(i, "%Quirona%");
        }
    }

    @Test
    void testSearchNoResults() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        List<MedicalRecordDTO> emptySearchResults = dao.search("Unknown");

        assertTrue(emptySearchResults.isEmpty());
    }

    @Test
    void testSearchBlankKeyword() throws SQLException {
        List<MedicalRecordDTO> blankResults = dao.search("   ");

        assertTrue(blankResults.isEmpty());
        verify(connection, never()).prepareStatement(anyString());
    }

    @Test
    void testSearchSqlException() throws SQLException {
        when(statement.executeQuery())
                .thenThrow(new SQLException("Database error"));

        assertThrows(RuntimeException.class, () -> dao.search("Jowan"));
    }

    @Test
    void testUpdateNoId() throws SQLException {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
        String jowanConditions = "Hypertension";

        when(statement.executeUpdate()).thenReturn(0);

        boolean updateResultNoId = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(allisonId, jowanConditions));

        assertFalse(updateResultNoId);
    }

    @Test
    void testUpdateNoName() throws SQLException {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
        String jowanConditions = "Hypertension";

        when(statement.executeUpdate()).thenReturn(0);

        boolean updateResultNoName = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(allisonId, jowanConditions));

        assertFalse(updateResultNoName);
    }

    @Test
    void testUpdateIdSucceed() throws SQLException {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";

        when(statement.executeUpdate()).thenReturn(1);

        boolean updateResultSingle = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(jowanId, jowanConditions));

        assertTrue(updateResultSingle);
    }

    @Test
    void testUpdateNameSucceed() throws SQLException {
        String antonioId = "669ce09d-4086-4497-a76e-8cb9afe2b635";
        String antonioConditions = "Asthma";
        when(statement.executeUpdate()).thenReturn(1);
        boolean updateResultName = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(antonioId, antonioConditions));
        assertTrue(updateResultName);
    }

    @Test
    void testUpdateMultipleResults() throws SQLException {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        when(statement.executeUpdate()).thenReturn(1);
        boolean updateResultMultiple = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(jowanId, jowanConditions));
        assertTrue(updateResultMultiple);
    }

    @Test
    void testUpdateSqlException() throws SQLException {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        when(statement.executeUpdate())
                .thenThrow(new SQLException("Update failed"));
        boolean updateResultError = medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(jowanId, jowanConditions));
        assertFalse(updateResultError);
    }

    @Test
    void testUpdateStatementParameters() throws SQLException {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        when(statement.executeUpdate()).thenReturn(1);
        medicalRecordDao.updateMedicalRecord(
                createMedicalRecord(jowanId, jowanConditions));
        verify(statement).setString(1, jowanConditions);
        verify(statement).setString(2, null);
        verify(statement).setString(3, jowanId);
        verify(statement).executeUpdate();
    }
}
