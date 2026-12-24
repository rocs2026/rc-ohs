package com.rocs.rc.ohs.app.facade.filter.impl;

import com.rocs.rc.ohs.app.facade.filter.FilterFacade;
import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.dao.filter.FilterDao;
import com.rocs.rc.ohs.data.dao.filter.impl.FilterDaoImpl;

import java.util.List;

/**
 * Implements the simplified interface for filtering medical records.
 */
public class FilterFacadeImpl implements FilterFacade {

    /**
     * Data access object used to filter medical records.
     */
    private final FilterDao filterDao;

    /**
     * Creates a facade that uses the default {@link FilterDaoImpl}.
     */
    public FilterFacadeImpl() {
        this(new FilterDaoImpl());
    }

    /**
     * Creates a facade that uses the given data access object.
     * @param dao data access object to delegate to.
     */
    public FilterFacadeImpl(FilterDao dao) {
        this.filterDao = dao;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MedicalRecord> filterMedicalRecords(String patientName,
                                                    String medicalCondition,
                                                    String allergy) {
        return filterDao.filterMedicalRecords(
                patientName, medicalCondition, allergy);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MedicalRecord> findByPatientName(String patientName) {
        return filterDao.filterMedicalRecords(patientName, null, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MedicalRecord> findByMedicalCondition(
            String medicalCondition) {
        return filterDao.filterMedicalRecords(null, medicalCondition, null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MedicalRecord> findByAllergy(String allergy) {
        return filterDao.filterMedicalRecords(null, null, allergy);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MedicalRecord> findByStudentNumber(String studentNumber) {
        return filterDao.findByStudentNumber(studentNumber);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String findStudentNumber(String patientId) {
        return filterDao.findStudentNumber(patientId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Consultation> findConsultationsByPatientId(String patientId) {
        return filterDao.findConsultationsByPatientId(patientId);
    }
}
