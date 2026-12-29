package com.rocs.rc.ohs.data.dao.medicalrecord;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import java.util.List;

/**
 * Data access object for the clinic medical records.
 */
public interface MedicalRecordDao {

    /**
     * Searches for medical records matching the given keyword.
     *
     * @param keyword the search term
     * @return a list of matching medical record DTOs
     */
    List<MedicalRecordDTO> search(String keyword);

    /**
     * Updates modifiable fields of an existing medical record.
     *
     * @param medicalRecord the record containing the updated values.
     * @return true if the record was updated false if no record
     * with the given ID exists.
     */
    boolean updateMedicalRecord(
            MedicalRecord medicalRecord);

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
