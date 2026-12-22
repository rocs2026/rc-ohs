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
     * Creates a facade that uses the default referral DAO.
     */
    public ReferralFacadeImpl() {
        this(new ReferralDaoImpl());
    }

    /**
     * Creates a facade that uses the given referral DAO.
     *
     * @param newReferralDao the referral DAO.
     */
    public ReferralFacadeImpl(ReferralDao newReferralDao) {
        this.referralDao = newReferralDao;
    }

    @Override
    public List<Referral> viewReferrals(String patientId) {
        return referralDao.findByPatientId(patientId);
    }
}
