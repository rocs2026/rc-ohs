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

    /**
     * DAO used to access medical record data from the database.
     */
    private final MedicalRecordDao medicalRecordDao;

    /**
     * Creates the facade with the default DAO implementation.
     */
    public MedicalRecordFacadeImpl() {
        this(new MedicalRecordDaoImpl());
    }

    /**
     * Creates the facade using the provided DAO.
     * This constructor is mainly used for testing.
     *
     * @param newMedicalRecordDao the DAO that handles medical record database operations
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

    /**
     * @param medicalRecord the medical record containing updated values
     * @return
     * @throws IllegalArgumentException
     */
    @Override
    public boolean updateMedicalRecord(MedicalRecord medicalRecord) throws IllegalArgumentException {
        return false;
    }
}
