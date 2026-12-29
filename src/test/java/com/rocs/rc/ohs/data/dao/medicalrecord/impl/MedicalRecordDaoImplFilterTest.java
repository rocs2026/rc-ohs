package com.rocs.rc.ohs.data.dao.medicalrecord.impl;

import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the record filtering in {@link MedicalRecordDaoImpl}.
 */
class MedicalRecordDaoImplFilterTest {

    private Connection connection;
    private PreparedStatement statement;
    private ResultSet resultSet;
    private MedicalRecordDaoImpl dao;

    @BeforeEach
    void setUp() throws SQLException {
        connection = Mockito.mock(Connection.class);
        statement = Mockito.mock(PreparedStatement.class);
        resultSet = Mockito.mock(ResultSet.class);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        dao = new MedicalRecordDaoImpl(connection);
    }

    @Test
    void skipsBlankCriteria() throws SQLException {
        dao.filterMedicalRecords("   ", "", null);

        String sql = capturedSql();
        assertFalse(sql.contains("where"));
        assertTrue(sql.endsWith("order by p.last_name, p.first_name"));
        verify(statement, never()).setString(anyInt(), anyString());
    }

    @Test
    void filtersByName() throws SQLException {
        dao.filterMedicalRecords("  JoWan  ", null, null);

        String sql = capturedSql();
        assertTrue(sql.contains("lower(p.first_name) like ?"));
        assertTrue(sql.contains("lower(p.last_name) like ?"));
        verify(statement).setString(1, "%jowan%");
        verify(statement).setString(2, "%jowan%");
    }

    @Test
    void combinesCriteria() throws SQLException {
        dao.filterMedicalRecords("jowan", "Asthma", "Rashes");

        String sql = capturedSql();
        assertTrue(sql.contains("where"));
        assertTrue(sql.contains(" and "));
        verify(statement).setString(1, "%jowan%");
        verify(statement).setString(2, "%jowan%");
        verify(statement).setString(6, "%asthma%");
        verify(statement).setString(7, "%rashes%");
    }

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
                dao.filterMedicalRecords("jowan", null, null);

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

    @Test
    void throwsOnSqlError() throws SQLException {
        when(connection.prepareStatement(anyString()))
                .thenThrow(new SQLException("Database error"));

        assertThrows(RuntimeException.class,
                () -> dao.filterMedicalRecords("jowan", null, null));
    }

    @Test
    void findsByStudentNumber() throws SQLException {
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getString("patient_id")).thenReturn("patient-1");

        List<MedicalRecord> records =
                dao.findByStudentNumber("CT22-0166");

        assertEquals(1, records.size());
        assertEquals("patient-1", records.get(0).getPatient().getId());
        assertTrue(capturedSql().contains("lower(s.student_number) like ?"));
        verify(statement).setString(1, "%ct22-0166%");
    }

    @Test
    void findsStudentNumber() throws SQLException {
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("student_number")).thenReturn("CT22-0166");

        assertEquals("CT22-0166", dao.findStudentNumber("patient-1"));
        verify(statement).setString(1, "patient-1");
    }

    @Test
    void returnsNullForNonStudent() throws SQLException {
        when(resultSet.next()).thenReturn(false);

        assertNull(dao.findStudentNumber("patient-1"));
    }

    private String capturedSql() throws SQLException {
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(connection).prepareStatement(captor.capture());
        return captor.getValue();
    }
}
