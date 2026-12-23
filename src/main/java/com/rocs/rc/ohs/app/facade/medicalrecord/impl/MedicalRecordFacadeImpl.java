package com.rocs.rc.ohs.app.facade.medicalrecord.impl;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.facade.medicalrecord.MedicalRecordFacade;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
import com.rocs.rc.ohs.data.dao.medicalrecord.impl.MedicalRecordDaoImpl;
import com.rocs.rc.ohs.data.dao.person.PersonDao;
import com.rocs.rc.ohs.data.dao.person.impl.PersonDaoImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of {@link MedicalRecordFacade}.
 */
public class MedicalRecordFacadeImpl implements MedicalRecordFacade {

    private MedicalRecordDao medicalRecordDao;

    /** Data access operations for persons. */
    private final PersonDao personDao;

    /**
     * Initialize the facade with a person DAO.
     */
    public MedicalRecordFacadeImpl() {
        // this(new MedicalRecordDaoImpl(), newPersonDao);
        this(new MedicalRecordDaoImpl(), new PersonDaoImpl());
    }

    /**
     * Initializes the facade with the required DAOs.
     *
     * @param newMedicalRecordDao the medical record DAO
     * @param newPersonDao the person DAO
     */
    public MedicalRecordFacadeImpl(
            MedicalRecordDao newMedicalRecordDao,
            PersonDao newPersonDao) {
        this.medicalRecordDao = newMedicalRecordDao;
        this.personDao = newPersonDao;
    }

    /**
     * Searches for patient medical records using a keyword.
     *
     * @param keyword the patient's name or identification number to search
     * @return a list of matching medical records
     */
    @Override
    public List<MedicalRecordDTO> search(String keyword) {
        return medicalRecordDao.search(keyword);
    }

    @Override
    public boolean updateMedicalRecord(MedicalRecord medicalRecord)
            throws IllegalArgumentException {
        if (medicalRecord == null
                || medicalRecord.getId() == null
                || medicalRecord.getId().isBlank()) {
            throw new IllegalArgumentException(
                    "A medical record with an Id is required.");
        }
        return medicalRecordDao.updateMedicalRecord(medicalRecord);
    }

    /**
     * Finds patients using their full or partial names.
     *
     * @param keyword the full or partial patient name
     * @return matching patients, or an empty list
     */
    @Override
    public List<Person> findPatients(String keyword) {
        if (isBlank(keyword)) {
            return new ArrayList<>();
        }

        return personDao.findByName(keyword.trim());
    }

    /**
     * Adds a medical record for an existing patient.
     *
     * @param patient the patient associated with the record
     * @param medicalConditions the patient's medical conditions
     * @param allergies the patient's allergies
     * @return true if the record was added, otherwise false
     */
    @Override
    public boolean addMedicalRecord(Person patient, String medicalConditions,
                                    String allergies) {
        if (patient == null || isBlank(medicalConditions)
                || isBlank(allergies)) {
            return false;
        }

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setPatient(patient);
        medicalRecord.setMedicalConditions(medicalConditions.trim());
        medicalRecord.setAllergies(allergies.trim());

        return medicalRecordDao.addMedicalRecord(medicalRecord);
    }

    /**
     * Retrieves medical records associated with a patient.
     *
     * @param patient the patient whose records will be retrieved
     * @return the patient's medical records, or an empty list
     */
    @Override
    public List<MedicalRecord> findMedicalRecords(Person patient) {
        List<MedicalRecord> records = new ArrayList<>();
        if (patient == null) {
            return records;
        }

        String name = patient.getFirstName() + " " + patient.getLastName();
        for (MedicalRecord record : medicalRecordDao.findByPatientName(name)) {
            if (patient.getId().equals(record.getPatient().getId())) {
                records.add(record);
            }
        }
        return records;
    }

    /**
     * Checks whether the supplied text is blank.
     *
     * @param text the value to check
     * @return true if the text is null or empty after trimming
     */
    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
