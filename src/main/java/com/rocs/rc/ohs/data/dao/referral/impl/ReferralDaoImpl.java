package com.rocs.rc.ohs.data.dao.referral.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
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
                || referral.getReasonFor() == null) {
            throw new IllegalArgumentException(
                    "Personnel and reason for are required.");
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
            if (referral.getConsultation() == null) {
                statement.setNull(3, Types.VARCHAR);
            } else {
                statement.setString(3,
                        referral.getConsultation().getId());
            }
            statement.setString(4, referral.getPersonnel().getId());
            statement.setString(5, referral.getReferredTo());
            statement.setString(6, referral.getReasonFor());
            if (statement.executeUpdate() != 1) {
                throw new RuntimeException("No referral row was saved.");
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Could not save referral: ", ex);
        }
        return referral;
    }

    /**
     * Retrieves the referrals of a patient using a student number.
     *
     * @param studentNumber The student number of the patient.
     * @return The referrals of the student. Empty list if the
     * student has none.
     * @throws IllegalArgumentException If the student number is null.
     */
    @Override
    public List<Referral> findByStudentNumber(String studentNumber)
        throws  IllegalArgumentException {
        if (studentNumber == null) {
            throw new IllegalArgumentException("Student number is required.");
        }

        List<Referral> referrals = new ArrayList<>();
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.GET_REFERRALS_BY_STUDENT_NUMBER_STATEMENT)) {
             statement.setString(1, studentNumber);
             try (ResultSet resultSet = statement.executeQuery()) {
                 while (resultSet.next()) {
                     referrals.add(createReferral(resultSet));
                 }
             }
            } catch (SQLException ex) {
            throw new RuntimeException("Unable to read referrals:", ex);
        }
        return referrals;
    }

    /**
     * Retrieves the referrals that have no patient, issued during pre-enrollment.
     *
     * @return List of referrals that have no patient.
     *
     */
    @Override
    public List<Referral> findWithoutPatient() {
        List<Referral> referrals = new ArrayList<>();
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.GET_REFERRALS_WITHOUT_PATIENT_STATEMENT);
             ResultSet resultSet = statement.executeQuery()) {
             while (resultSet.next()) {
                 referrals.add(createReferral(resultSet));
             }
        } catch (SQLException ex) {
            throw new RuntimeException("Could not read referrals: ", ex);
        }
        return referrals;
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
     * Maps one referral row to a {@link Referral}.
     *
     * @param resultSet The query result holding the referral.
     * @return The {@link Referral} built from the row.
     * @throws SQLException If a column cannot be read.
     */
    private Referral createReferral(ResultSet resultSet) throws SQLException {
        Referral referral = new Referral();
        referral.setId(resultSet.getString("id"));
        String patientId = resultSet.getString("patient_id");
        if (patientId != null) {
            Person patient = new Person();
            patient.setId(patientId);
            referral.setPatient(patient);
        }
        String consultationId = resultSet.getString("consultation_id");
        if (consultationId != null) {
            Consultation consultation = new Consultation();
            consultation.setId(consultationId);
            referral.setConsultation(consultation);
        }
        Personnel personnel = new Personnel();
        personnel.setId(resultSet.getString("personnel_id"));
        referral.setPersonnel(personnel);
        referral.setReferredTo(resultSet.getString("referred_to"));
        referral.setReasonFor(resultSet.getString("reason_for"));
        return referral;
    }
}
