package com.rocs.rc.ohs.app.facade.filter;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

import java.util.List;

/**
 * Defines the operations for filtering medical records.
 */
public interface FilterFacade {

    /**
     * Retrieves the medical records that match all the given criteria.
     * A null or blank criterion is ignored.
     * @param patientName name of the patient, may be null or blank.
     * @param medicalCondition medical condition of the patient, may be null or blank.
     * @param allergy allergy of the patient, may be null or blank.
     * @return list of matching {@link MedicalRecord} records,
     *         or an empty list if none match.
     * @throws RuntimeException if the records cannot be filtered.
     */
    List<MedicalRecord> filterMedicalRecords(String patientName,
                                             String medicalCondition,
                                             String allergy);

    /**
     * Searches for records using a patient's first, last or full name.
     * @param patientName name of the patient.
     * @return records of every patient whose name contains the value.
     * @throws RuntimeException if searching by name fails.
     */
    List<MedicalRecord> findByPatientName(String patientName);

    /**
     * Looks up records by a condition written in them.
     * @param medicalCondition medical condition to search for.
     * @return records that mention the condition.
     * @throws RuntimeException if the condition lookup cannot be completed.
     */
    List<MedicalRecord> findByMedicalCondition(String medicalCondition);

    /**
     * Lists the records that note a particular allergy.
     * @param allergy allergy to search for.
     * @return records that mention the allergy.
     * @throws RuntimeException when the allergy search hits a database error.
     */
    List<MedicalRecord> findByAllergy(String allergy);

    /**
     * Finds the records of one student.
     * @param studentNumber number of the student.
     * @return medical records of that student.
     * @throws RuntimeException when the student's records cannot be read.
     */
    List<MedicalRecord> findByStudentNumber(String studentNumber);

    /**
     * Gets the consultation history, oldest first.
     * @param patientId person ID of the patient.
     * @return consultations of that patient.
     * @throws RuntimeException if loading the history fails.
     */
    List<Consultation> findConsultationsByPatientId(String patientId);
}
