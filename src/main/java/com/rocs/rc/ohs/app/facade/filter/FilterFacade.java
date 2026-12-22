package com.rocs.rc.ohs.app.facade.filter;

import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

import java.util.List;

public interface FilterFacade {

    /**
     * Retrieves the medical records that match all the given criteria.
     * A null or blank criterion is ignored.
     * @param patientName first or last name of the patient, may be null.
     * @param medicalCondition medical condition of the patient, may be null.
     * @param allergy allergy of the patient, may be null.
     * @return list of matching {@link MedicalRecord} records,
     *         or an empty list if none match.
     */
    List<MedicalRecord> filterMedicalRecords(String patientName,
                                             String medicalCondition,
                                             String allergy);

    /**
     * Retrieves the medical records of patients by first or last name.
     * @param patientName first or last name of the patient.
     * @return list of matching {@link MedicalRecord} records.
     */
    List<MedicalRecord> findByPatientName(String patientName);

    /**
     * Retrieves the medical records that have the given medical condition.
     * @param medicalCondition medical condition to search for.
     * @return list of matching {@link MedicalRecord} records.
     */
    List<MedicalRecord> findByMedicalCondition(String medicalCondition);

    /**
     * Retrieves the medical records that have the given allergy.
     * @param allergy allergy to search for.
     * @return list of matching {@link MedicalRecord} records.
     */
    List<MedicalRecord> findByAllergy(String allergy);
}
