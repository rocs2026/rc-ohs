package com.rocs.rc.ohs.data.dao.filter.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FilterDaoImpl}.
 */
class FilterDaoImplTest {

    private Connection connection;
    private PreparedStatement statement;
    private ResultSet resultSet;
    private MockedStatic<ConnectionHelper> connectionHelper;
    private FilterDaoImpl filterDao;

    /** Creates the mocked database objects. */
    @BeforeEach
    void setUp() throws SQLException {
        connection = Mockito.mock(Connection.class);
        statement = Mockito.mock(PreparedStatement.class);
        resultSet = Mockito.mock(ResultSet.class);
        connectionHelper = mockStatic(ConnectionHelper.class);
        connectionHelper.when(ConnectionHelper::getConnection)
                .thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        filterDao = new FilterDaoImpl();
    }

    /** Releases the static mock. */
    @AfterEach
    void tearDown() {
        connectionHelper.close();
    }

    /** Blank criteria add no condition to the query. */
    @Test
    void skipsBlankCriteria() throws SQLException {
        filterDao.filterMedicalRecords("   ", "", null);

        String sql = capturedSql();
        assertFalse(sql.contains("where"));
        assertTrue(sql.endsWith("order by p.last_name, p.first_name"));
        verify(statement, never()).setString(anyInt(), anyString());
    }

    /** The name is trimmed and matched without case. */
    @Test
    void filtersByName() throws SQLException {
        filterDao.filterMedicalRecords("  JoWan  ", null, null);

        String sql = capturedSql();
        assertTrue(sql.contains("lower(p.first_name) like ?"));
        assertTrue(sql.contains("lower(p.last_name) like ?"));
        verify(statement).setString(1, "%jowan%");
        verify(statement).setString(2, "%jowan%");
    }

    /** All given criteria are applied together. */
    @Test
    void combinesCriteria() throws SQLException {
        filterDao.filterMedicalRecords("jowan", "Asthma", "Rashes");

        String sql = capturedSql();
        assertTrue(sql.contains("where"));
        assertTrue(sql.contains(" and "));
        verify(statement).setString(1, "%jowan%");
        verify(statement).setString(2, "%jowan%");
        verify(statement).setString(6, "%asthma%");
        verify(statement).setString(7, "%rashes%");
    }

    /** A result row is mapped to a medical record. */
    @Test
    void mapsRow() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("id")).thenReturn("record-1");
        when(resultSet.getString("patient_id")).thenReturn("patient-1");
        when(resultSet.getString("first_name")).thenReturn("Jowan");
        when(resultSet.getString("middle_name")).thenReturn("Carl");
        when(resultSet.getString("last_name")).thenReturn("Quirona");
        when(resultSet.getString("medical_conditions")).thenReturn("Asthma");
        when(resultSet.getString("allergies")).thenReturn("Rashes");

        List<MedicalRecord> records =
                filterDao.filterMedicalRecords("jowan", null, null);

        assertEquals(1, records.size());
        MedicalRecord record = records.get(0);
        assertEquals("record-1", record.getId());
        assertEquals("patient-1", record.getPatient().getId());
        assertEquals("Jowan", record.getPatient().getFirstName());
        assertEquals("Carl", record.getPatient().getMiddleName());
        assertEquals("Quirona", record.getPatient().getLastName());
        assertEquals("Asthma", record.getMedicalConditions());
        assertEquals("Rashes", record.getAllergies());
    }

    /** A database error while filtering is rethrown. */
    @Test
    void throwsOnSqlError() throws SQLException {
        when(connection.prepareStatement(anyString()))
                .thenThrow(new SQLException("Database error"));

        assertThrows(RuntimeException.class,
                () -> filterDao.filterMedicalRecords("jowan", null, null));
    }

    /** The record is looked up by exact student number. */
    @Test
    void findsByStudentNumber() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("patient_id")).thenReturn("patient-1");

        List<MedicalRecord> records =
                filterDao.findByStudentNumber("CT22-0166");

        assertEquals(1, records.size());
        assertEquals("patient-1", records.get(0).getPatient().getId());
        assertTrue(capturedSql().contains("s.student_number = ?"));
        verify(statement).setString(1, "CT22-0166");
    }

    /** A result row is mapped to a consultation. */
    @Test
    void mapsConsultation() throws SQLException {
        LocalDateTime date = LocalDateTime.of(2026, 10, 20, 9, 0);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getTimestamp("consultation_date"))
                .thenReturn(Timestamp.valueOf(date));
        when(resultSet.getString("complaint")).thenReturn("Cough");
        when(resultSet.getString("diagnosis")).thenReturn("Throat infection");

        List<Consultation> consultations =
                filterDao.findConsultationsByPatientId("patient-1");

        assertEquals(1, consultations.size());
        Consultation consultation = consultations.get(0);
        assertEquals(date, consultation.getConsultationDate());
        assertEquals("Cough", consultation.getComplaint());
        assertEquals("Throat infection", consultation.getDiagnosis());
        verify(statement).setString(1, "patient-1");
    }

    /** A database error on consultations is rethrown. */
    @Test
    void throwsOnConsultationSqlError() throws SQLException {
        when(connection.prepareStatement(anyString()))
                .thenThrow(new SQLException("Database error"));

        assertThrows(RuntimeException.class,
                () -> filterDao.findConsultationsByPatientId("patient-1"));
    }

    /** Returns the SQL passed to the connection. */
    private String capturedSql() throws SQLException {
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(connection).prepareStatement(captor.capture());
        return captor.getValue();
    }
}
