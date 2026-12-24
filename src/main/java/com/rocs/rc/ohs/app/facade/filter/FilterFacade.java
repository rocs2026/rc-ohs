package com.rocs.rc.ohs.app.facade.filter;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

import java.util.List;

/**
 * Provides the operations for searching and filtering medical records.
 */
public interface FilterFacade {

    /**
     * Filters medical records using every criterion provided.
     * Criteria that are null or blank are skipped.
     * @param patientName patient name to match, may be null.
     * @param medicalCondition medical condition to match, may be null.
     * @param allergy allergy to match, may be null.
     * @return matching {@link MedicalRecord} records, or an empty list if none.
     */
    List<MedicalRecord> filterMedicalRecords(String patientName,
                                             String medicalCondition,
                                             String allergy);

    /**
     * Searches medical records by first, last, or full name.
     * @param patientName full or partial patient name.
     * @return records of patients whose name contains the value.
     */
    List<MedicalRecord> findByPatientName(String patientName);

    /**
     * Searches medical records by medical condition.
     * @param medicalCondition condition to look for.
     * @return records that mention the condition.
     */
    List<MedicalRecord> findByMedicalCondition(String medicalCondition);

    /**
     * Searches medical records by allergy.
     * @param allergy allergy to look for.
     * @return records that mention the allergy.
     */
    List<MedicalRecord> findByAllergy(String allergy);

    /**
     * Retrieves the medical records of a student.
     * @param studentNumber student number to search for.
     * @return medical records of the matching student.
     */
    List<MedicalRecord> findByStudentNumber(String studentNumber);

    /**
     * Finds the student number of a patient.
     * @param patientId person ID of the patient.
     * @return the student number, or null if the patient is not a student.
     */
    String findStudentNumber(String patientId);

    /**
     * Retrieves the consultation history of a patient, oldest first.
     * @param patientId person ID of the patient.
     * @return consultations of the patient.
     */
    List<Consultation> findConsultationsByPatientId(String patientId);
}
