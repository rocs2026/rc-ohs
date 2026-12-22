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
}
