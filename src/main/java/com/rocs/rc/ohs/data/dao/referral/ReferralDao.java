package com.rocs.rc.ohs.data.dao.referral;

import com.rocs.rc.ohs.app.model.referral.Referral;

import java.util.List;


/**
 * Define the data access for the referrals.
 */

public interface ReferralDao {

    /**
     * Retrieves the referrals of a patient.
     *
     * @param patientId the unique ID of the patient.
     * @return the referrals of the patient. Empty if there are none.
     */
    List<Referral> findByPatientId(String patientId);

}

