package com.rocs.rc.ohs.app.facade.referral.impl;

import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import com.rocs.rc.ohs.data.dao.referral.impl.ReferralDaoImpl;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReferralFacadeImplTest {

    private ReferralFacadeImpl facadeWith(Referral referral) {
        ReferralDao dao = new ReferralDaoImpl() {
            @Override
            public List<Referral> findByStudentNumber(String studentNumber) {
                return "2026-0001".equals(studentNumber)
                        ? Collections.singletonList(referral)
                        : Collections.emptyList();
            }
        };
        return new ReferralFacadeImpl(dao);
    }

    @Test
    void viewReferrals() {
        Referral referral = new Referral();
        referral.setReasonFor("Persistent fever");
        ReferralFacadeImpl facade = facadeWith(referral);

        List<Referral> result = facade.viewReferrals("  2026-0001  ");
        assertEquals(1, result.size());
        assertEquals("Persistent fever", result.get(0).getReasonFor());

        assertTrue(facade.viewReferrals("2026-0002").isEmpty());
    }

    @Test
    void viewReferralsRejectsInvalidStudentNumber() {
        ReferralFacadeImpl facade = facadeWith(new Referral());

        assertThrows(IllegalArgumentException.class,
                () -> facade.viewReferrals(null));
        assertThrows(IllegalArgumentException.class,
                () -> facade.viewReferrals(""));
        assertThrows(IllegalArgumentException.class,
                () -> facade.viewReferrals("   "));
    }
}
