package com.rocs.rc.ohs.data.dao.medicalrecord;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import java.util.List;

/**
 * Dao for clinic medical records.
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
}
