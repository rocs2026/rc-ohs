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

    private ReferralDao referralDao;

    @BeforeEach
    public void setUp() {
        referralDao = new ReferralDaoImpl();
    }

    @Test
    public void testFindByPatientIdSuccess() throws SQLException {

        try (MockedStatic<ConnectionHelper> mockedConnection =
                     Mockito.mockStatic(ConnectionHelper.class)) {

            mockedConnection.when(ConnectionHelper::getConnection)
                    .thenReturn(connection);

            when(connection.prepareStatement(
                    QueryConstants.SELECT_REFERRALS_BY_PATIENT_ID_SQL))
                    .thenReturn(statement);

            when(statement.executeQuery()).thenReturn(resultSet);

            when(resultSet.next()).thenReturn(true, false);

            when(resultSet.getString("id")).thenReturn("1");
            when(resultSet.getString("patient_id")).thenReturn("2");
            when(resultSet.getString("referred_to"))
                    .thenReturn("General Hospital");
            when(resultSet.getString("reason_for"))
                    .thenReturn("Further medical evaluation");

            List<Referral> referrals =
                    referralDao.findByPatientId("2");

            assertNotNull(referrals);
            assertEquals(1, referrals.size());

            Referral referral = referrals.get(0);

            assertEquals("1", referral.getId());
            assertEquals("2", referral.getPatient().getId());

            assertEquals("General Hospital",
                    referral.getReferredTo());

            assertEquals("Further medical evaluation",
                    referral.getReasonFor());

            verify(statement).setString(1, "2");
            verify(statement).executeQuery();
        }
    }

    @Test
    public void testFindByPatientIdNoReferrals() throws SQLException {

        try (MockedStatic<ConnectionHelper> mockedConnection =
                     Mockito.mockStatic(ConnectionHelper.class)) {

            mockedConnection.when(ConnectionHelper::getConnection)
                    .thenReturn(connection);

            when(connection.prepareStatement(
                    QueryConstants.SELECT_REFERRALS_BY_PATIENT_ID_SQL))
                    .thenReturn(statement);

            when(statement.executeQuery()).thenReturn(resultSet);

            when(resultSet.next()).thenReturn(false);

            List<Referral> referrals =
                    referralDao.findByPatientId("5");

            assertNotNull(referrals);
            assertTrue(referrals.isEmpty());

            verify(statement).setString(1, "5");
            verify(statement).executeQuery();
        }
    }

    @Test
    public void testFindByPatientIdSQLException() throws SQLException {

        try (MockedStatic<ConnectionHelper> mockedConnection =
                     Mockito.mockStatic(ConnectionHelper.class)) {

            mockedConnection.when(ConnectionHelper::getConnection)
                    .thenReturn(connection);

            when(connection.prepareStatement(
                    QueryConstants.SELECT_REFERRALS_BY_PATIENT_ID_SQL))
                    .thenThrow(new SQLException("Database error"));

            List<Referral> referrals =
                    referralDao.findByPatientId("2");

            assertNotNull(referrals);
            assertTrue(referrals.isEmpty());

            verify(connection).prepareStatement(
                    QueryConstants.SELECT_REFERRALS_BY_PATIENT_ID_SQL);
        }
    }
}
