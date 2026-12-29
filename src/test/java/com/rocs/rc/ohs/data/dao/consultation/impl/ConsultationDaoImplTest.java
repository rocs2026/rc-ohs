package com.rocs.rc.ohs.data.dao.consultation.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import org.junit.jupiter.api.AfterEach;
import org.mockito.MockedStatic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the filtering in {@link ConsultationDaoImpl}.
 */
class ConsultationDaoImplFilterTest {

    private Connection connection;
    private PreparedStatement statement;
    private ResultSet resultSet;
    private MockedStatic<ConnectionHelper> connectionHelper;
    private ConsultationDaoImpl dao;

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
        dao = new ConsultationDaoImpl();
    }

    @AfterEach
    void tearDown() {
        connectionHelper.close();
    }

    @Test
    void mapsConsultation() throws SQLException {
        LocalDateTime date = LocalDateTime.of(2026, 10, 20, 9, 0);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getTimestamp("consultation_date"))
                .thenReturn(Timestamp.valueOf(date));
        when(resultSet.getString("complaint")).thenReturn("Cough");
        when(resultSet.getString("diagnosis")).thenReturn("Throat infection");

        List<Consultation> consultations =
                dao.findConsultationsByPatientId("patient-1");

        assertEquals(1, consultations.size());
        Consultation consultation = consultations.get(0);
        assertEquals(date, consultation.getConsultationDate());
        assertEquals("Cough", consultation.getComplaint());
        assertEquals("Throat infection", consultation.getDiagnosis());
        verify(statement).setString(1, "patient-1");
    }

    @Test
    void throwsOnConsultationSqlError() throws SQLException {
        when(connection.prepareStatement(anyString()))
                .thenThrow(new SQLException("Database error"));

        assertThrows(RuntimeException.class,
                () -> dao.findConsultationsByPatientId("patient-1"));
    }
}
