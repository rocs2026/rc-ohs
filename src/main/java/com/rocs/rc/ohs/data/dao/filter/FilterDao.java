package com.rocs.rc.ohs.data.dao.filter;

import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

import java.util.List;

/**
 * Defines the data access operations for filtering medical records.
 */
public interface FilterDao {

    /**
     * Retrieves the medical records that match the given criteria.
     * A null or blank criterion is ignored.
     * <p>
     * Matching is case-insensitive and checks if the stored value
     * contains the criterion. When more than one criterion is given,
     * a record must match all of them. The result is sorted by the
     * last name, then the first name of the patient.
     * @param patientName first or last name of the patient, may be null.
     * @param medicalCondition medical condition of the patient, may be null.
     * @param allergy allergy of the patient, may be null.
     * @return list of matching {@link MedicalRecord} records,
     *         or an empty list if none match or a database error occurs.
     * @see MedicalRecord
     */
    List<MedicalRecord> filterMedicalRecords(String patientName,
                                             String medicalCondition,
                                             String allergy);
}
