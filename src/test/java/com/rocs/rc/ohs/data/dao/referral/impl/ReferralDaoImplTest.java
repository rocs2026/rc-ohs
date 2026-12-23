package com.rocs.rc.ohs.data.dao.referral.impl;

import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReferralDaoImplTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    private final ReferralDao referralDao = new ReferralDaoImpl();

    @Test
    public void testFindByStudentNumber() throws SQLException {
        try (MockedStatic<ConnectionHelper> mockedConnection =
                     Mockito.mockStatic(ConnectionHelper.class)) {

            mockedConnection.when(ConnectionHelper::getConnection)
                    .thenReturn(connection);
            when(connection.prepareStatement(
                    QueryConstants.GET_REFERRALS_BY_STUDENT_NUMBER_STATEMENT))
                    .thenReturn(statement);
            when(statement.executeQuery()).thenReturn(resultSet);


            when(resultSet.next()).thenReturn(true, true, false, false);
            when(resultSet.getString("id")).thenReturn("1", "2");
            when(resultSet.getString("patient_id")).thenReturn("10");
            when(resultSet.getString("reason_for")).thenReturn("Fever");
            when(resultSet.getString("referred_to"))
                    .thenReturn("General Hospital", (String) null);

            List<Referral> referrals =
                    referralDao.findByStudentNumber("2026-0001");

            assertEquals(2, referrals.size());
            assertEquals("1", referrals.get(0).getId());
            assertEquals("10", referrals.get(0).getPatient().getId());
            assertEquals("Fever", referrals.get(0).getReasonFor());
            assertEquals("General Hospital",
                    referrals.get(0).getReferredTo());
            assertEquals("2", referrals.get(1).getId());
            assertNull(referrals.get(1).getReferredTo());

            assertTrue(referralDao.findByStudentNumber("2026-0002")
                    .isEmpty());

            verify(statement).setString(1, "2026-0001");
            verify(statement).setString(1, "2026-0002");
        }
    }

    @Test
    public void testFindByStudentNumberErrors() throws SQLException {

        assertThrows(IllegalArgumentException.class,
                () -> referralDao.findByStudentNumber(null));


        try (MockedStatic<ConnectionHelper> mockedConnection =
                     Mockito.mockStatic(ConnectionHelper.class)) {

            mockedConnection.when(ConnectionHelper::getConnection)
                    .thenReturn(connection);
            when(connection.prepareStatement(
                    QueryConstants.GET_REFERRALS_BY_STUDENT_NUMBER_STATEMENT))
                    .thenThrow(new SQLException("Database error"));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> referralDao.findByStudentNumber("2026-0001"));

            assertEquals("Could not read referrals.", ex.getMessage());
            assertTrue(ex.getCause() instanceof SQLException);
        }
    }
}
