package com.rocs.rc.ohs.app.facade.referral.impl;

import com.rocs.rc.ohs.app.facade.referral.ReferralFacade;
import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import com.rocs.rc.ohs.data.dao.referral.impl.ReferralDaoImpl;

import java.util.List;

/**
 * Implements the referral operations used by the console menu.
 */
public class ReferralFacadeImpl implements ReferralFacade {

    private final ReferralDao referralDao;

    /**
     * Creates the facade that uses the default referral DAO.
     */
    public ReferralFacadeImpl() {
        this(new ReferralDaoImpl());
    }

    /**
     * Creates the facade that uses the given referral DAO.
     *
     * @param dao The DAO used to read the referrals.
     */
    public ReferralFacadeImpl(ReferralDao dao) {
        this.referralDao = dao;
    }

    /**
     * Retrieves the referrals of the student with the given student number.
     *
     * @param studentNumber The student number of the student.
     * @return The referrals of the student, or an empty list if there is none.
     * @throws IllegalArgumentException If the student number is blank.
     */
    @Override
    public List<Referral> viewReferrals(String studentNumber)
            throws IllegalArgumentException {

        if (studentNumber == null || studentNumber.isBlank()) {
            throw new IllegalArgumentException("Student number is required.");
        }

        return referralDao.findByStudentNumber(studentNumber.trim());
    }
}
