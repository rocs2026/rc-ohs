package com.rocs.rc.ohs.app.facade.medicalrecord.impl;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.facade.medicalrecord.MedicalRecordFacade;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
import com.rocs.rc.ohs.data.dao.medicalrecord.impl.MedicalRecordDaoImpl;

import java.util.List;

/**
 * Implementation of {@link MedicalRecordFacade}.
 */
public class MedicalRecordFacadeImpl implements MedicalRecordFacade {

    /** The data access object of the medical records. */
    private final MedicalRecordDao medicalRecordDao;

    /**
     * Initialize the facade with dao.
     */
    public MedicalRecordFacadeImpl() {
        this(new MedicalRecordDaoImpl());
    }

    /**
     * Initializes the facade with a DAO.
     *
     * @param newMedicalRecordDao the medical record DAO.
     */
    public MedicalRecordFacadeImpl(MedicalRecordDao newMedicalRecordDao) {
        this.medicalRecordDao = newMedicalRecordDao;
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

    @Override
    public List<MedicalRecord> filterMedicalRecords(String patientName,
                                                    String medicalCondition,
                                                    String allergy) {
        return medicalRecordDao.filterMedicalRecords(
                patientName, medicalCondition, allergy);
    }

    @Override
    public List<MedicalRecord> findByPatientName(String patientName) {
        return medicalRecordDao.filterMedicalRecords(patientName, null, null);
    }

    @Override
    public List<MedicalRecord> findByMedicalCondition(
            String medicalCondition) {
        return medicalRecordDao.filterMedicalRecords(null, medicalCondition, null);
    }

    @Override
    public List<MedicalRecord> findByAllergy(String allergy) {
        return medicalRecordDao.filterMedicalRecords(null, null, allergy);
    }

    @Override
    public List<MedicalRecord> findByStudentNumber(String studentNumber) {
        return medicalRecordDao.findByStudentNumber(studentNumber);
    }

    @Override
    public String findStudentNumber(String patientId) {
        return medicalRecordDao.findStudentNumber(patientId);
    }
}
