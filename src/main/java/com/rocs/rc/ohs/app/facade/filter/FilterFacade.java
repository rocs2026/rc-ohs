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
     * @param patientName name of the patient, may be null.
     * @param medicalCondition medical condition of the patient, may be null.
     * @param allergy allergy of the patient, may be null.
     * @return list of matching {@link MedicalRecord} records,
     *         or an empty list if none match.
     */
    List<MedicalRecord> filterMedicalRecords(String patientName,
                                             String medicalCondition,
                                             String allergy);

    /**
     * Searches for records using a patient's first, last or full name.
     * @param patientName name of the patient.
     * @return records of every patient whose name contains the value.
     */
    List<MedicalRecord> findByPatientName(String patientName);

    /**
     * Looks up records by a condition written in them.
     * @param medicalCondition medical condition to search for.
     * @return records that mention the condition.
     */
    List<MedicalRecord> findByMedicalCondition(String medicalCondition);

    /**
     * Lists the records that note a particular allergy.
     * @param allergy allergy to search for.
     * @return records that mention the allergy.
     */
    List<MedicalRecord> findByAllergy(String allergy);

    /**
     * Gets the records that belong to one student.
     * @param studentNumber student number, for example 2021-00123.
     * @return the student's records; empty when the number is unknown
     *         or the student has no record yet.
     */
    List<MedicalRecord> findByStudentNumber(String studentNumber);

    /**
     * Gets the consultation history of one patient, oldest first.
     * @param patientId person ID of the patient.
     * @return the consultations; empty when the patient has none.
     */
    List<Consultation> findConsultationsByPatientId(String patientId);
}
