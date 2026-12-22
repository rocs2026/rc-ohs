package com.rocs.rc.ohs.app.facade.referral;

import com.rocs.rc.ohs.app.model.referral.Referral;

import java.util.List;

/**
 * Defines the referral operations used by the console menu.
 */
public interface ReferralFacade {

    /**
     * Retrieves the referrals of a student.
     *
     * @param patientId the ID of the student.
     * @return the referrals of the student, or an empty list if there is none.
     */
    List<Referral> viewReferrals(String patientId);
}
