package com.rocs.rc.ohs.app.facade.medicalrecord;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import java.util.List;

/**
 * Facade for clinic medical record.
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
     * Updates an existing medical record.
     *
     * @param medicalRecord record with updated values.
     * @return true if updated, false if id not found.
     * @throws IllegalArgumentException if the record or id is missing.
     */
    boolean updateMedicalRecord(MedicalRecord medicalRecord)
            throws IllegalArgumentException;

}
