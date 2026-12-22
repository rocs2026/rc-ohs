package com.rocs.rc.ohs.app.facade.referral.impl;

import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReferralFacadeImplTest {

    @Test
    void viewReferralsReturnsTheReferralsOfTheStudent() {
        Referral referral = new Referral();
        referral.setReasonFor("Persistent fever");
        ReferralDao dao = patientId -> "P1".equals(patientId)
                ? Collections.singletonList(referral)
                : Collections.emptyList();
        ReferralFacadeImpl facade = new ReferralFacadeImpl(dao);

        List<Referral> result = facade.viewReferrals("P1");

        assertEquals(1, result.size());
        assertEquals("Persistent fever", result.get(0).getReasonFor());
    }

    @Test
    void viewReferralsReturnsAnEmptyListWhenThereIsNoReferral() {
        ReferralDao dao = patientId -> Collections.emptyList();
        ReferralFacadeImpl facade = new ReferralFacadeImpl(dao);

        assertTrue(facade.viewReferrals("P3").isEmpty());
    }
}
