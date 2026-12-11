package com.rocs.rc.ohs.app.facade.referral.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the validation of the {@link ReferralFacadeImpl} class.
 */
public class ReferralFacadeImplTest {

    /** The ID of Jowan, the student who is given the referral. */
    private static final String JOWAN_ID =
            "f04cac48-889d-4a62-9a2b-a274406ece20";

    /** The full name of Jowan, the student who is given the referral.*/
    private static final String JOWAN_NAME =
            "Jowan Carl Quirona";

    /** The ID of the consultation of Jowan. */
    private static final String CONSULTATION_ID =
            "a451a504-a3d4-4721-bf8d-a18b8c199356";

    /** The ID of the clinic staff who issues the referral. */
    private static final String PERSONNEL_ID =
            "64ffaffe-79b5-4690-bbd4-587507b6859c";

    /** The facility the student is referred to. */
    private static final String REFERRED_TO =
            "City Health Clinic";

    private ReferralFacadeImpl facade;

    /** Creates the facade before each test. */
    @BeforeEach
    void setUp(){
        facade = new ReferralFacadeImpl();
    }

    // TC5 Cannot be issued when the reason for referral is blank.
    @Test
    void testIssueWithBlankReason(){
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> facade.issueReferral(JOWAN_ID, JOWAN_NAME, CONSULTATION_ID,
                        PERSONNEL_ID, REFERRED_TO, "")
        );

        assertEquals("Reason for referral is required.", error.getMessage());
    }
}
