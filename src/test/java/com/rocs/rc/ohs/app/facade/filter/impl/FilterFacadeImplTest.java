package com.rocs.rc.ohs.app.facade.filter.impl;

import com.rocs.rc.ohs.app.facade.filter.FilterFacade;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.dao.filter.FilterDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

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
    void passesNulls() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords(null, null, null))
                .thenReturn(expected);

        List<MedicalRecord> actual =
                filterFacade.filterMedicalRecords(null, null, null);

        assertEquals(expected, actual);
        verify(filterDao).filterMedicalRecords(null, null, null);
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
    void PassesOnlyPatientName() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords("Juan", null, null))
                .thenReturn(expected);

        List<MedicalRecord> actual = filterFacade.findByPatientName("Juan");

        assertEquals(expected, actual);
        verify(filterDao).filterMedicalRecords("Juan", null, null);
    }

    @Test
    void PassesOnlyMedicalCondition() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords(null, "Asthma", null))
                .thenReturn(expected);

        List<MedicalRecord> actual =
                filterFacade.findByMedicalCondition("Asthma");

        assertEquals(expected, actual);
        verify(filterDao).filterMedicalRecords(null, "Asthma", null);
    }

    @Test
    void Allergy_passesOnlyAllergy() {
        List<MedicalRecord> expected = List.of(medicalRecord);
        when(filterDao.filterMedicalRecords(null, null, "Peanut"))
                .thenReturn(expected);

        List<MedicalRecord> actual = filterFacade.findByAllergy("Peanut");

        assertEquals(expected, actual);
        verify(filterDao).filterMedicalRecords(null, null, "Peanut");
    }

    @Test
    void NoMatch_returnsEmptyList() {
        when(filterDao.filterMedicalRecords("Unknown", null, null))
                .thenReturn(Collections.emptyList());

        List<MedicalRecord> actual = filterFacade.findByPatientName("Unknown");

        assertTrue(actual.isEmpty());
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
}
