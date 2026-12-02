package com.rocs.rc.ohs.app.facade.referral;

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
     * @param patientId The UUID of the patient, null if none.
     * @param consultationId The UUID of the consultation, null if none.
     * @param personnelId The UUID of the clinic staff.
     * @param referredTo The facility, hospital, or null.
     * @param reasonFor The reason for the referral.
     * @return The issued {@link Referral}
     * @throws IllegalArgumentException If a required value is missing.
     */
    Referral issueReferral(String patientId, String consultationId,
                           String personnelId, String referredTo,
                           String reasonFor) throws IllegalArgumentException;

    /**
     * Retrieves the referrals of a patient using the student number.
     *
     * @param studentNumber The student number of a patient.
     * @return List of referrals of the patient.
     * @throws IllegalArgumentException If the student number is null or blank.
     */
    List<Referral> findByStudentNumber(String studentNumber)
        throws IllegalArgumentException;

    /**
     * Retrieves the referrals that have no patient, which are issued
     * during pre-enrollment.
     *
     * @return List of referrals that have no patient.
     */
    List<Referral> findWithoutPatient();

    /**
     * Retrieves the student with the given student number.
     * @param studentNumber The student number of the student.
     * @return The {@link Student}
     * @throws IllegalArgumentException
     */
    Student findStudentByStudentNumber(String studentNumber)
        throws IllegalArgumentException;
}
