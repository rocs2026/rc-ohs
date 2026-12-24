package com.rocs.rc.ohs.app.facade.filter.impl;

import com.rocs.rc.ohs.app.facade.filter.FilterFacade;
import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.dao.filter.FilterDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FilterFacadeImpl}.
 */
@ExtendWith(MockitoExtension.class)
class FilterFacadeImplTest {

    @Mock
    private FilterDao filterDao;

    @Mock
    private MedicalRecord medicalRecord;

    private FilterFacade filterFacade;

    @BeforeEach
    void setUp() {
        filterFacade = new FilterFacadeImpl(filterDao);
    }

    @Test
    void filtersByAll() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords("Juan", "Asthma", "Peanut"))
                .thenReturn(expected);

        List<MedicalRecord> actual =
                filterFacade.filterMedicalRecords("Juan", "Asthma", "Peanut");

        assertSame(expected, actual);
        verify(filterDao).filterMedicalRecords("Juan", "Asthma", "Peanut");
        verifyNoMoreInteractions(filterDao);
    }

    @Test
    void returnsEmptyOnNoMatch() {
        when(filterDao.filterMedicalRecords("Pedro", "Diabetes", "Seafood"))
                .thenReturn(Collections.emptyList());

        List<MedicalRecord> actual =
                filterFacade.filterMedicalRecords("Pedro", "Diabetes", "Seafood");

        assertTrue(actual.isEmpty());
    }

    @Test
    void passesOnlyPatientName() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords("Juan", null, null))
                .thenReturn(expected);

        List<MedicalRecord> actual = filterFacade.findByPatientName("Juan");

        assertSame(expected, actual);
        verify(filterDao).filterMedicalRecords("Juan", null, null);
        verifyNoMoreInteractions(filterDao);
    }

    @Test
    void passesOnlyMedicalCondition() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords(null, "Asthma", null))
                .thenReturn(expected);

        List<MedicalRecord> actual =
                filterFacade.findByMedicalCondition("Asthma");

        assertSame(expected, actual);
        verify(filterDao).filterMedicalRecords(null, "Asthma", null);
        verifyNoMoreInteractions(filterDao);
    }

    @Test
    void passesOnlyAllergy() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords(null, null, "Peanut"))
                .thenReturn(expected);

        List<MedicalRecord> actual = filterFacade.findByAllergy("Peanut");

        assertSame(expected, actual);
        verify(filterDao).filterMedicalRecords(null, null, "Peanut");
        verifyNoMoreInteractions(filterDao);
    }

    @Test
    void rethrowsDaoError() {
        RuntimeException failure = new RuntimeException("Database error");
        when(filterDao.filterMedicalRecords("Juan", null, null))
                .thenThrow(failure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> filterFacade.filterMedicalRecords("Juan", null, null));

        assertSame(failure, thrown);
    }

    @Test
    void findsByStudentNumber() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.findByStudentNumber("CT22-0166")).thenReturn(expected);

        List<MedicalRecord> actual =
                filterFacade.findByStudentNumber("CT22-0166");

        assertSame(expected, actual);
        verify(filterDao).findByStudentNumber("CT22-0166");
        verifyNoMoreInteractions(filterDao);
    }

    @Test
    void findsConsultationsByPatientId() {
        List<Consultation> expected = List.of(new Consultation());
        when(filterDao.findConsultationsByPatientId("patient-1"))
                .thenReturn(expected);

        List<Consultation> actual =
                filterFacade.findConsultationsByPatientId("patient-1");

        assertSame(expected, actual);
        verify(filterDao).findConsultationsByPatientId("patient-1");
        verifyNoMoreInteractions(filterDao);
    }
}
