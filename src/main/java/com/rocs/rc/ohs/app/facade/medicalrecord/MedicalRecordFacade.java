package com.rocs.rc.ohs.app.facade.medicalrecord;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.person.Person;

import java.util.List;
import java.util.List;

/**
 * Defines the operations for managing the medical records of a patient.
 * Provides the facade for clinic medical record management.
 */
public interface MedicalRecordFacade {

    /**
     * Finds patients by their full or partial name.
     *
     * @param keyword the full or partial patient name.
     * @return the matching patients, or an empty list if there is no match.
     */
    List<Person> findPatients(String keyword);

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
     * @param medicalRecord the medical record to update.
     * @return true if updated, false if the ID is not found.
     * @throws IllegalArgumentException if the record or ID is missing.
     */
    boolean updateMedicalRecord(MedicalRecord medicalRecord)
            throws IllegalArgumentException;

    /**
     * Adds a new medical record for a patient.
     *
     * @param patient the patient associated with the record.
     * @param medicalConditions the medical conditions of the patient.
     * @param allergies the allergies of the patient.
     * @return true if the medical record was added, otherwise false.
     */
    boolean addMedicalRecord(Person patient, String medicalConditions,
                             String allergies);


    /**
     * Retrieves the medical records associated with a patient.
     *
     * @param patient the patient whose records will be retrieved.
     * @return the patient's medical records, or an empty list if none exist.
     */
    List<MedicalRecord> findMedicalRecords(Person patient);
}
