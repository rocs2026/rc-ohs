package com.rocs.rc.ohs.data.dao.referral;

import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.app.model.student.Student;


/**
 * Defines the data access operations for referral.
 */
public interface ReferralDao {

    /**
     * Saves a new referral.
     *
     * @param referral The referral to save.
     * @return The saved {@link Referral}.
     * @throws IllegalArgumentException If a required value is null.
     */
    Referral add(Referral referral)
        throws IllegalArgumentException;

    /**
     * Retrieves the student with the given student number,
     * so the clinic staff can see who is given the referral.
     *
     * @param studentNumber The student number of the student.
     * @return The {@link Student}, or null if not found.
     * @throws IllegalArgumentException
     */
    Student findStudentByStudentNumber(String studentNumber)
        throws IllegalArgumentException;

    /**
     * Retrieves the ID of the consultation of a patient.
     *
     * @param patientId The UUID of the patient.
     * @return The consultation, null if the patient has none.
     * @throws IllegalArgumentException If the patient ID is null.
     */
    String findConsultationByPatientId(String patientId)
        throws IllegalArgumentException;
}
