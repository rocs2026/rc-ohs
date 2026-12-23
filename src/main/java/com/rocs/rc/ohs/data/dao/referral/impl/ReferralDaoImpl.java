package com.rocs.rc.ohs.data.dao.referral.impl;

import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements the data access of the referrals.
 */

public class ReferralDaoImpl implements ReferralDao {


    /**
     * Retrieves the referrals of the student with the given student number.
     *
     * @param studentNumber The student number of the student.
     * @return The referrals of the student, or an empty list if there is none.
     * @throws IllegalArgumentException If the student number is null.
     */
    @Override
    public List<Referral> findByStudentNumber(String studentNumber)
            throws IllegalArgumentException {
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
