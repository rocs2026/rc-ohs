package com.rocs.rc.ohs.app.facade.referral;

import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.app.model.student.Student;

import java.util.List;

/**
 * Defines the referral operations of the clinic system.
 */
public interface ReferralFacade {
    /**
     * Issues a referral after checking the given information. The patient,
     * consultation, and referred to are not required, if the referral is
     * being issued during the pre-enrollment.
     *
     * @param patient The patient given the referral. The id is null for
     *                pre-enrollee.
     * @param personnel The clinic staff.
     * @param referredTo The facility, hospital, or null.
     * @param reasonFor The reason for the referral.
     * @return The issued {@link Referral}
     * @throws IllegalArgumentException If a required value is missing.
     */
    Referral issueReferral(Personnel personnel, Person patient,
                           String referredTo, String reasonFor)
                           throws IllegalArgumentException;
    /**
     * Retrieves the student with the given student number.
     * @param studentNumber The student number of the student.
     * @return The {@link Student}
     * @throws IllegalArgumentException
     */
    Student findStudentByStudentNumber(String studentNumber)
        throws IllegalArgumentException;


    /**
     * Retrieves the referrals of the patient with the given name.
     *
     * @param firstName The first name of the patient.
     * @param middleName The middle name, can be blank.
     * @param lastName The last name of the patient.
     * @return The referrals of the patient, or an empty list if there is none.
     * @throws IllegalArgumentException If the first or last name is blank.
     */
    List<Referral> viewReferrals(String firstName, String middleName,
                                 String lastName) throws IllegalArgumentException;
}
