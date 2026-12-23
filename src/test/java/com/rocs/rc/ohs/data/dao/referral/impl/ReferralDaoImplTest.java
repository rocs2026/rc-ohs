package com.rocs.rc.ohs.data.dao.referral.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.app.model.student.Student;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.utils.QueryConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * Tests the {@link ReferralDaoImpl} class without a real database.
 */
public class ReferralDaoImplTest {

    /** The ID of Jowan, the student who has a consultation.*/
    private static final String JOWAN_ID =
            "f04cac48-889d-4a62-9a2b-a274406ece20";

    /** The ID of student record of Jowan. */
    private static final String JOWAN_STUDENT_ID =
            "bc62f3b3-0d73-4253-8e2b-b35e1ba87c00";

    /** The ID of Allison, the student who has no consultation. */
    private static final String ALLISON_ID =
            "ea67a306-d343-4847-b204-c92f2d4cc9e0";

    /** The student number of Jowan. */
    private static final String JOWAN_NUMBER =
            "CT22-0166";

    /** The ID of the consultation of Jowan.*/
    private static final String CONSULTATION_ID =
            "a451a504-a3d4-4721-bf8d-a18b8c199356";

    /** The clinic staff who logs in. */
    private static final String STAFF_ID =
            "b74de6ca-b83f-4c55-b896-9f517bbeac2f";

    /** The ID of the new referral.*/
    private static final String NEW_ID =
            "e72e373a-dfce-4718-b2b7-de3c38c4f17";

    /** The facility the student is referred to. */
    private static final String REFERRED_TO =
            "City Health Clinic";

    /** The reason for the referral of Jowan. */
    private static final String REASON =
            "Persistent cough and fever";

    /** The reason for the referral of Allison. */
    private static final String ALLISON_REASON =
            "Follow-up check-up";

    private MockedStatic<ConnectionHelper> connectionHelper;
    private Connection connection;
    private PreparedStatement statement;
    private ResultSet resultSet;
    private ReferralDaoImpl dao;

    @BeforeEach
    void setup() throws SQLException {
        connection = mock(Connection.class);
        statement = mock(PreparedStatement.class);
        resultSet = mock(ResultSet.class);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(statement.executeUpdate()).thenReturn(1);

        connectionHelper = mockStatic(ConnectionHelper.class);
        connectionHelper.when(ConnectionHelper::getConnection)
                .thenReturn(connection);

        dao = new ReferralDaoImpl();
    }

    @AfterEach
    void tearDown() {
        connectionHelper.close();
    }

    // TC-1
    @Test
    void testSaveReferral() throws SQLException {
        Referral saved = dao.add(newReferral());

        assertEquals(NEW_ID, saved.getId());
        verify(statement).setString(1, NEW_ID);
        verify(statement).setString(2, JOWAN_ID);
        verify(statement).setString(3, "Jowan");
        verify(statement).setString(4, "Carl");
        verify(statement).setString(5, "Quirona");
        verify(statement).setString(6, CONSULTATION_ID);
        verify(statement).setString(7, STAFF_ID);
        verify(statement).setString(8, REFERRED_TO);
        verify(statement).setString(9, REASON);
        verify(statement).executeUpdate();
    }

    // TC-2
    @Test
    void testFindStudent() throws SQLException {
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("student_id")).thenReturn(JOWAN_STUDENT_ID);
        when(resultSet.getString("student_number")).thenReturn(JOWAN_NUMBER);
        when(resultSet.getString("person_id")).thenReturn(JOWAN_ID);
        when(resultSet.getString("first_name")).thenReturn("Jowan");
        when(resultSet.getString("middle_name")).thenReturn("Carl");
        when(resultSet.getString("last_name")).thenReturn("Quirona");

        Student student = dao.findStudentByStudentNumber(JOWAN_NUMBER);

        assertEquals(JOWAN_NUMBER, student.getStudentNumber());
        assertEquals(JOWAN_ID, student.getPerson().getId());
        assertEquals("Jowan", student.getPerson().getFirstName());
        assertEquals("Quirona", student.getPerson().getLastName());
        verify(statement).setString(1, JOWAN_NUMBER);
    }

    // TC-3
    @Test
    void testSaveCorrectRecord()
            throws SQLException{
        Referral referral = newReferral();
        referral.setPatient(person(ALLISON_ID));
        referral.setConsultation(null);
        referral.setReasonFor(ALLISON_REASON);

        dao.add(referral);
        verify(statement).setString(2, ALLISON_ID);
        verify(statement, never()).setString(2, JOWAN_ID);
        verify(statement).setNull(6, Types.VARCHAR);
        verify(statement).setString(9, ALLISON_REASON);
        verify(statement).executeUpdate();
    }

    // TC-5
    @Test
    void testSaveFailedWithoutReason() {
        Referral referral = newReferral();
        referral.setReasonFor(null);

        assertThrows(IllegalArgumentException.class,
                () -> dao.add(referral));
    }


    @Test
    void testFindByStudentNumber() throws SQLException {

        when(resultSet.next()).thenReturn(true, true, false, false);
        when(resultSet.getString("id")).thenReturn("1", "2");
        when(resultSet.getString("patient_id")).thenReturn(JOWAN_ID);
        when(resultSet.getString("reason_for")).thenReturn(REASON);
        when(resultSet.getString("referred_to"))
                .thenReturn(REFERRED_TO, (String) null);

        List<Referral> referrals = dao.findByStudentNumber(JOWAN_NUMBER);

        assertEquals(2, referrals.size());
        assertEquals("1", referrals.get(0).getId());
        assertEquals(JOWAN_ID, referrals.get(0).getPatient().getId());
        assertEquals(REASON, referrals.get(0).getReasonFor());
        assertEquals(REFERRED_TO, referrals.get(0).getReferredTo());
        assertNull(referrals.get(1).getReferredTo());

        assertTrue(dao.findByStudentNumber("2026-0002").isEmpty());

        verify(statement).setString(1, JOWAN_NUMBER);
        verify(statement).setString(1, "2026-0002");
        verify(connection, times(2)).prepareStatement(
                QueryConstants.GET_REFERRALS_BY_STUDENT_NUMBER_STATEMENT);
    }

    @Test
    void testFindByStudentNumberErrors() throws SQLException {
        assertThrows(IllegalArgumentException.class,
                () -> dao.findByStudentNumber(null));

        when(connection.prepareStatement(anyString()))
                .thenThrow(new SQLException("Database error"));

        assertThrows(RuntimeException.class,
                () -> dao.findByStudentNumber(JOWAN_NUMBER));
    }


    private Person person(String id){
        Person patient = new Person();
        patient.setId(id);
        return patient;
    }

    /**
     * Returns a referral of Jowan for the tests.
     *
     * @return The referral of Jowan.
     */
    private Referral newReferral() {
        Consultation consultation = new Consultation();
        consultation.setId(CONSULTATION_ID);
        Personnel personnel = new Personnel();
        personnel.setId(STAFF_ID);
        Referral referral = new Referral();
        referral.setId(NEW_ID);

        referral.setPatient(person(JOWAN_ID));
        referral.setPatientFirstName("Jowan");
        referral.setPatientMiddleName("Carl");
        referral.setPatientLastName("Quirona");
        referral.setConsultation(consultation);
        referral.setPersonnel(personnel);
        referral.setReferredTo(REFERRED_TO);
        referral.setReasonFor(REASON);
        return referral;



    }
}
