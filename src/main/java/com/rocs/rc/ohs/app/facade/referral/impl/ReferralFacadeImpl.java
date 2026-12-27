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
    private final ReferralDao referralDao;

    /**
     * Creates a facade that uses the default data access object.
     */
    public ReferralFacadeImpl() {
        this(new ReferralDaoImpl());
    }

    /**
     * Creates a facade that uses the given data access object.
     *
     * @param newReferralDao The DAO of the referrals.
     */
    public ReferralFacadeImpl(ReferralDao newReferralDao) {
        this.referralDao = newReferralDao;
    }

    /**
     * Issues a referral after checking the given information.
     * The patient, consultation, and referred to are optional,
     * if the referral is being issued during pre-enrollment.
     *
     * @param patient The patient given the referral.
     * @param personnel The clinic staff who issues the referral.
     * @param referredTo The facility, hospital, or null.
     * @param reasonFor The reason for the referral.
     * @return The issued {@link Referral}.
     * @throws IllegalArgumentException If a required value is missing.
     */
    @Override
    public Referral issueReferral(Personnel personnel, Person patient,
                                  String referredTo, String reasonFor)
            throws IllegalArgumentException {
        checkReferral(personnel, patient, reasonFor);

        Referral referral = new Referral();
        referral.setId(UUID.randomUUID().toString());
        referral.setPersonnel(personnel);
        referral.setReasonFor(reasonFor.trim());
        referral.setPatientFirstName(patient.getFirstName().trim());
        referral.setPatientLastName(patient.getLastName().trim());
        if (!isBlank(patient.getMiddleName())) {
            referral.setPatientMiddleName(patient.getMiddleName().trim());
        }

        if (!isBlank(referredTo)) {
            referral.setReferredTo(referredTo.trim());
        }
        if (!isBlank(patient.getId())) {
            Person person = new Person();
            person.setId(patient.getId().trim());
            referral.setPatient(person);
        }
        referral.setConsultation(findConsultation(patient));
        return referralDao.add(referral);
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
     * Retrieves the referrals of the patient with the given name.
     *
     * @param firstName The first name of the patient.
     * @param middleName The middle name, can be blank.
     * @param lastName The last name of the patient.
     * @return The referrals of the patient, or an empty list if there is none.
     * @throws IllegalArgumentException If the first or last name is blank.
     */
    @Override
    public List<Referral> viewReferrals(String firstName, String middleName,
                                        String lastName) throws IllegalArgumentException {
        if (isBlank(firstName) || isBlank(lastName)) {
            throw new IllegalArgumentException(
                    "First name and last name are required.");
        }
        String middle = middleName == null ? "" : middleName.trim();
        return referralDao.findByPatientName(
                firstName.trim(), middle, lastName.trim());
    }


    /**
     * Checks the required values of a referral.
     *
     * @param personnel The clinic staff who issues the referral.
     * @param patient The patient whose information is checked.
     * @param reasonFor The reason for the referral.
     * @throws IllegalArgumentException
     */
    private void checkReferral(Personnel personnel, Person patient,
                               String reasonFor)
            throws IllegalArgumentException {
        List<String> errors = new ArrayList<>();
        if (personnel == null || isBlank(personnel.getId())) {
            errors.add("Staff is required.");
        }
        if (patient == null || isBlank(patient.getFirstName())) {
            errors.add("First name is required.");
        }
        if (patient == null || isBlank(patient.getLastName())) {
            errors.add("Last name is required.");
        }
        if (isBlank(reasonFor)) {
            errors.add("Reason for referral is required.");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(errors.toString());
        }
    }

    /**
     * Finds the latest consultation.
     *
     * @param patient The patient whose consultation is retrieved.
     * @return The latest consultation, or null if the patient has no consultation
     * or ID.
     */
    private Consultation findConsultation(Person patient) {
        if (isBlank(patient.getId())) {
            return null;
        }
        String id = referralDao.findConsultationByPatientId(
                patient.getId().trim());
        if (id == null) {
            return null;
        }

        Consultation consultation = new Consultation();
        consultation.setId(id);
        return consultation;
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
