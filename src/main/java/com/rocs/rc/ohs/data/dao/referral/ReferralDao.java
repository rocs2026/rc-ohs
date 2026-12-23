package com.rocs.rc.ohs.data.dao.referral;

import com.rocs.rc.ohs.app.model.referral.Referral;

import java.util.List;


/**
 * Define the data access for the referrals.
 */

public interface ReferralDao {

    /**
     * Retrieves the referrals of the student with the given student number.
     *
     * @param studentNumber The student number of the student.
     * @return The referrals of the student, or an empty list if there is none.
     * @throws IllegalArgumentException If the student number is null.
     */
    List<Referral> findByStudentNumber(String studentNumber)
            throws IllegalArgumentException;

}

