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
     * @param patientName name of the patient, may be null or blank.
     * @param medicalCondition medical condition of the patient, may be null or blank.
     * @param allergy allergy of the patient, may be null or blank.
     * @return list of matching {@link MedicalRecord} records,
     *         or an empty list if none match.
     * @throws RuntimeException if the filter query fails.
     */
    List<MedicalRecord> filterMedicalRecords(String patientName,
                                             String medicalCondition,
                                             String allergy);

    /**
     * Finds the records of one student.
     * @param studentNumber number of the student.
     * @return medical records of that student.
     * @throws RuntimeException when the student number lookup cannot run.
     */
    List<MedicalRecord> findByStudentNumber(String studentNumber);

    /**
     * Gets the consultation history, oldest first.
     * @param patientId person ID of the patient.
     * @return consultations of that patient.
     * @throws RuntimeException if the consultation history cannot be read.
     */
    List<Consultation> findConsultationsByPatientId(String patientId);
}
