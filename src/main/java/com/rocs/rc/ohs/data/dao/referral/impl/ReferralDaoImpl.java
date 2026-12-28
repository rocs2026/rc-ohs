package com.rocs.rc.ohs.data.dao.referral.impl;

import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.app.model.student.Student;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link ReferralDao}.
 */
public class ReferralDaoImpl implements ReferralDao {

    /**
     * Saves a new referral. Patient, consultation, and referred to
     * may be null for a referral that is issued during pre-enrollment.
     *
     * @param referral The referral to save.
     * @return The saved {@link Referral}
     * @throws IllegalArgumentException If required value is null.
     * @throws RuntimeException If the referral cannot be saved.
     */
    @Override
    public Referral add(Referral referral)
        throws IllegalArgumentException {
        if (referral == null
                || referral.getPersonnel() == null
                || referral.getPatientFirstName() == null
                || referral.getPatientLastName() == null
                || referral.getReasonFor() == null) {
            throw new IllegalArgumentException(
                    "Personnel, first name, last name, and reason for are required.");
        }
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.ADD_REFERRAL_STATEMENT)) {
            statement.setString(1, referral.getId());
            if (referral.getPatient() == null) {
                statement.setNull(2, Types.VARCHAR);
            } else {
                statement.setString(2, referral.getPatient().getId());
            }
            statement.setString(3, referral.getPatientFirstName());
            if (referral.getPatientMiddleName() == null) {
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(4,
                        referral.getPatientMiddleName());
            }
            statement.setString(5, referral.getPatientLastName());
            if (referral.getConsultation() == null) {
                statement.setNull(6, Types.VARCHAR);
            } else {
                statement.setString(6, referral.getConsultation().getId());
            }
            statement.setString(7, referral.getPersonnel().getId());
            statement.setString(8, referral.getReferredTo());
            statement.setString(9, referral.getReasonFor());
            if (statement.executeUpdate() != 1) {
                throw new RuntimeException("No referral row was saved.");
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Could not save referral: ", ex);
        }
        return referral;
    }

    /**
     * Retrieves the student with the given student number.
     *
     * @param studentNumber The student number of the student.
     * @return The {@link Student}.
     * @throws IllegalArgumentException If the student number is null.
     */
    @Override
    public Student findStudentByStudentNumber(String studentNumber)
        throws IllegalArgumentException {
        if (studentNumber == null) {
            throw new IllegalArgumentException(
                    "Student number is required.");
        }
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.GET_STUDENT_BY_STUDENT_NUMBER_STATEMENT)) {
            statement.setString(1, studentNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return studentRow(resultSet);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Could not read student.", ex);
        }
        return null;
    }

    @Override
    public String findConsultationByPatientId(String patientId)
        throws IllegalArgumentException {
        if (patientId == null) {
            throw new IllegalArgumentException("Patient ID is required.");
        }
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.GET_CONSULTATION_BY_PATIENT_STATEMENT)) {
            statement.setString(1, patientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("id");
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Could not read consultation", ex);
        }
        return null;
    }

    private Student studentRow(ResultSet resultSet) throws SQLException {
        Person person = new Person();
        person.setId(resultSet.getString("person_id"));
        person.setFirstName(resultSet.getString("first_name"));
        person.setMiddleName(resultSet.getString("middle_name"));
        person.setLastName(resultSet.getString("last_name"));
        Student student = new Student();
        student.setId(resultSet.getString("student_id"));
        student.setStudentNumber(resultSet.getString("student_number"));
        student.setPerson(person);
        return student;
    }


    /**
     * Retrieves the referrals of the patient with the given name.
     *
     * @param firstName The first name of the patient.
     * @param middleName The middle name, or an empty text if none.
     * @param lastName The last name of the patient.
     * @return The referrals of the patient, or an empty list if there is none.
     * @throws IllegalArgumentException If a name value is null.
     */
    @Override
    public List<Referral> findByPatientName(String firstName, String middleName,
                                            String lastName) throws IllegalArgumentException {
        if (firstName == null || middleName == null || lastName == null) {
            throw new IllegalArgumentException("Patient name is required.");
        }
        List<Referral> referrals = new ArrayList<>();
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.GET_REFERRALS_BY_PATIENT_NAME_STATEMENT)) {
            statement.setString(1, firstName);
//            statement.setString(2, middleName);
            statement.setString(2, middleName.isEmpty() ? "%" : middleName);
            statement.setString(3, lastName);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    referrals.add(referralRow(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Could not read referrals.", ex);
        }
        return referrals;
    }

    private Referral referralRow(ResultSet resultSet) throws SQLException {
        Referral referral = new Referral();
        referral.setId(resultSet.getString("id"));
        Person patient = new Person();
        patient.setId(resultSet.getString("patient_id"));
        referral.setPatient(patient);
        referral.setReferredTo(resultSet.getString("referred_to"));
        referral.setReasonFor(resultSet.getString("reason_for"));
        return referral;
    }

}
