package com.rocs.rc.ohs.data.dao.filter;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

import java.util.List;

/**
 * Defines the data access operations for filtering medical records.
 */
public interface FilterDao {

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
     * Retrieves the medical records of the student with the given number.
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
