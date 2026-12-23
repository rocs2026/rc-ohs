package com.rocs.rc.ohs.app.facade.referral;

import com.rocs.rc.ohs.app.model.referral.Referral;

import java.util.List;

/**
 * Defines the referral operations used by the console menu.
 */
public interface ReferralFacade {

    /**
     * Retrieves the referrals of the student with the given student number.
     *
     * @param studentNumber The student number of the student.
     * @return The referrals of the student, or an empty list if there is none.
     * @throws IllegalArgumentException If the student number is blank.
     */
    List<Referral> viewReferrals(String studentNumber)
            throws IllegalArgumentException;
}
