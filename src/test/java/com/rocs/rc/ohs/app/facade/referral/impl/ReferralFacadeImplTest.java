package com.rocs.rc.ohs.app.facade.referral.impl;

import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import com.rocs.rc.ohs.data.dao.referral.impl.ReferralDaoImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the validation of the {@link ReferralFacadeImpl} class.
 */
public class ReferralFacadeImplTest {

    /** The ID of Jowan, the student who is given the referral. */
    private static final String JOWAN_ID =
            "f04cac48-889d-4a62-9a2b-a274406ece20";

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
        Personnel personnel = new Personnel();
        personnel.setId(PERSONNEL_ID);

        Person patient = new Person();
        patient.setId(JOWAN_ID);
        patient.setFirstName("Jowan");
        patient.setMiddleName("Carl");
        patient.setLastName("Quirona");

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> facade.issueReferral(personnel, patient,
                        REFERRED_TO, "")
        );

        assertEquals("Reason for referral is required.", error.getMessage());
    }


    @Test
    void testViewReferrals() {
        ReferralFacadeImpl viewFacade = facadeWith(new Referral());

        assertEquals(1, viewFacade
                .viewReferrals(" Jowan ", null, " Quirona ").size());
        assertTrue(viewFacade
                .viewReferrals("Maria", "", "Santos").isEmpty());
    }

    @Test
    void testViewReferralsWithInvalidName() {
        ReferralFacadeImpl viewFacade = facadeWith(new Referral());

        assertThrows(IllegalArgumentException.class,
                () -> viewFacade.viewReferrals(null, "", "Quirona"));
        assertThrows(IllegalArgumentException.class,
                () -> viewFacade.viewReferrals("Jowan", "", "  "));
    }

    /**
     * Creates a facade with a fake DAO.
     *
     * @param referral The referral of Jowan Quirona.
     * @return The facade to test.
     */
    private ReferralFacadeImpl facadeWith(Referral referral) {
        ReferralDao dao = new ReferralDaoImpl() {
            @Override
            public List<Referral> findByPatientName(String firstName,
                                                    String middleName, String lastName) {
                if ("Jowan".equals(firstName) && "Quirona".equals(lastName)) {
                    return List.of(referral);
                }
                return List.of();
            }
        };
        return new ReferralFacadeImpl(dao);
    }
}
