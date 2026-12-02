package com.rocs.rc.ohs.app.facade.referral.impl;

import com.rocs.rc.ohs.app.facade.referral.ReferralFacade;
import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.referral.Referral;
import com.rocs.rc.ohs.app.model.student.Student;
import com.rocs.rc.ohs.data.dao.referral.ReferralDao;
import com.rocs.rc.ohs.data.dao.referral.impl.ReferralDaoImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Implements the referral operations of the system.
 */
public class ReferralFacadeImpl implements ReferralFacade {

    /**
     * The data access object used to save and retrieve referrals.
     */
    private final ReferralDao referralDao = new ReferralDaoImpl();

    /**
     * Issues a referral after checking the given information.
     * The patient, consultation, and referred to are optional,
     * if the referral is being issued during pre-enrollment.
     *
     * @param patientId The UUID of the patient, null if none.
     * @param consultationId The UUID of the consultation, null if none.
     * @param personnelId The UUID of the clinic staff who issues the referral.
     * @param referredTo The facility, hospital, or null.
     * @param reasonFor The reason for the referral.
     * @return The issued {@link Referral}.
     * @throws IllegalArgumentException If a required value is missing.
     */
    @Override
    public Referral issueReferral(String patientId, String consultationId,
                                  String personnelId, String referredTo,
                                  String reasonFor)
            throws IllegalArgumentException {
        List<String> errors = new ArrayList<>();
        if (isBlank(personnelId)) {
           errors.add("Staff is required.");
       }
        if (isBlank(reasonFor)) {
            errors.add("Reason for referral is required.");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }

        Personnel personnel = new Personnel();
        personnel.setId(personnelId.trim());

        Referral referral = new Referral();
        referral.setId(UUID.randomUUID().toString());
        referral.setPersonnel(personnel);
        referral.setReasonFor(reasonFor.trim());

        if (!isBlank(referredTo)) {
            referral.setReferredTo(referredTo.trim());
        }
        if (!isBlank(patientId)) {
            Person patient = new Person();
            patient.setId(patientId.trim());
            referral.setPatient(patient);
        }
        if (!isBlank(consultationId)) {
            Consultation consultation = new Consultation();
            consultation.setId(consultationId.trim());
            referral.setConsultation(consultation);
        } else if (!isBlank(patientId)) {
            String conId = this.referralDao
                    .findConsultationByPatientId(patientId.trim());
            if (conId != null) {
                Consultation consultation = new Consultation();
                consultation.setId(conId);
                referral.setConsultation(consultation);
            }
        }
        return this.referralDao.add(referral);
    }

    /**
     * Retrieves the referrals of a student using the student number.
     *
     * @param studentNumber The student number of a patient.
     * @return List of referrals of the student.
     * @throws IllegalArgumentException If the student number is null or blank.
     */
    @Override
    public List<Referral> findByStudentNumber(String studentNumber)
        throws IllegalArgumentException {
        if (isBlank(studentNumber)) {
            throw new IllegalArgumentException("Student number is required.");
        }
        return this.referralDao.findByStudentNumber(studentNumber.trim());
    }

    /**
     * Retrieves the referrals that have no patient, which are issued
     * during the pre-enrollment.
     * @return List of referrals that have no patient.
     */
    @Override
    public List<Referral> findWithoutPatient() {
        return this.referralDao.findWithoutPatient();
    }

    /**
     * Retrieves the student with the given student number.
     *
     * @param studentNumber The student number of the student.
     * @return The {@link Student}, null if not found.
     * @throws IllegalArgumentException
     */
    @Override
    public Student findStudentByStudentNumber(String studentNumber)
        throws IllegalArgumentException {
        if (isBlank(studentNumber)) {
            throw new IllegalArgumentException(
                    "Student number is required.");
        }
        return this.referralDao.findStudentByStudentNumber(
                studentNumber.trim());
    }

    /**
     * Checks if the given text is blank.
     * @param text The text to check.
     * @return true if the text is blank, else false.
     */
    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
