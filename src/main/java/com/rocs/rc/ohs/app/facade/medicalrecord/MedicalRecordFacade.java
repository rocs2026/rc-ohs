package com.rocs.rc.ohs.app.facade.medicalrecord;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import java.util.List;

/**
 * Facade for the clinic medical records.
 */
public interface MedicalRecordFacade {

    /**
     * Searches for a patient by ID, name, student number or employee ID
     * and returns the patient's medical records.
     *
     * @param keyword the text to search for
     * @return the matching medical records, or an empty list if none match
     */
    List<MedicalRecordDTO> search(String keyword);

    /**
     * Updates a patient's medical record.
     *
     * @param medicalRecord the medical record containing updated values
     * @return true if the medical record was updated, false otherwise
     * @throws IllegalArgumentException if the medical record or its ID is invalid
     */
    boolean updateMedicalRecord(MedicalRecord medicalRecord)
            throws IllegalArgumentException;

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
}
