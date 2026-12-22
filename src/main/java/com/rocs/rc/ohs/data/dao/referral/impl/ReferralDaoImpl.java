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


    /** {@inheritDoc} */
    @Override
    public List<Referral> findByPatientId(String patientId) {
        List<Referral> referrals = new ArrayList<>();
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.SELECT_REFERRALS_BY_PATIENT_ID_SQL)) {
            statement.setString(1, patientId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    referrals.add(mapReferral(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return referrals;
    }

    /**
     * Maps the current row of the result set to a referral.
     *
     * @param resultSet the result set positioned at a referral row.
     * @return the referral of the row.
     * @throws SQLException if a column cannot be read.
     */
    private Referral mapReferral(ResultSet resultSet) throws SQLException {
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


