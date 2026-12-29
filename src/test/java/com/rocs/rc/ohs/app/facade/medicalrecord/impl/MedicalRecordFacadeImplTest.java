package com.rocs.rc.ohs.app.facade.medicalrecord.impl;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the search and update operations of {@link MedicalRecordFacadeImpl}.
 */
@ExtendWith(MockitoExtension.class)
public class MedicalRecordFacadeImplTest {

    @Mock
    private MedicalRecordDao medicalRecordDao;

    private MedicalRecordFacadeImpl medicalRecordFacade;

    @BeforeEach
    void setUp() {
        medicalRecordFacade = new MedicalRecordFacadeImpl(medicalRecordDao);
    }

    @Test
    void testSearchFound() {
        MedicalRecordDTO record = new MedicalRecordDTO();
        record.setPatientId("p1");
        record.setFirstName("Jowan");
        record.setLastName("Quirona");
        record.setMedicalRecordId("mr1");

        when(medicalRecordDao.search("Jowan")).thenReturn(List.of(record));

        List<MedicalRecordDTO> foundRecords = medicalRecordFacade.search("Jowan");

        assertEquals(1, foundRecords.size());
        assertEquals("Jowan", foundRecords.get(0).getFirstName());

        verify(medicalRecordDao).search("Jowan");
    }

    @Test
    void testSearchEmpty() {
        when(medicalRecordDao.search("Unknown")).thenReturn(List.of());

        List<MedicalRecordDTO> unknownRecords = medicalRecordFacade.search("Unknown");

        assertTrue(unknownRecords.isEmpty());
        verify(medicalRecordDao).search("Unknown");
    }

    @Test
    void testSearchNull() {
        when(medicalRecordDao.search(null)).thenReturn(List.of());

        List<MedicalRecordDTO> nullRecords = medicalRecordFacade.search(null);

        assertTrue(nullRecords.isEmpty());
        verify(medicalRecordDao).search(null);
    }

    @Test
    void testSearchThrowsException() {
        when(medicalRecordDao.search("Jowan"))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class,
                () -> medicalRecordFacade.search("Jowan"));
    }

    private MedicalRecord buildRecord(String id, String conditions) {
        MedicalRecord record = new MedicalRecord();
        record.setId(id);
        record.setMedicalConditions(conditions);
        return record;
    }

    @Test
    void testUpdateNoId() {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(allisonId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(false);

        boolean noIdUpdated = medicalRecordFacade.updateMedicalRecord(record);

        assertFalse(noIdUpdated);
    }

    @Test
    void testUpdateNoName() {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(allisonId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(false);

        boolean noNameUpdated = medicalRecordFacade.updateMedicalRecord(record);

        assertFalse(noNameUpdated);
    }

    @Test
    void testUpdateIdSucceed() {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(jowanId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        boolean idUpdated = medicalRecordFacade.updateMedicalRecord(record);

        assertTrue(idUpdated);
    }

    @Test
    void testUpdateNameSucceed() {
        String antonioId = "669ce09d-4086-4497-a76e-8cb9afe2b635";
        String antonioConditions = "Asthma";
        MedicalRecord record = buildRecord(antonioId, antonioConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        boolean nameUpdated = medicalRecordFacade.updateMedicalRecord(record);

        assertTrue(nameUpdated);
    }

    @Test
    void testUpdateMultipleResults() {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(jowanId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        boolean chosenUpdated = medicalRecordFacade.updateMedicalRecord(record);

        assertTrue(chosenUpdated);
    }

    @Test
    void testUpdateToDao() {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(jowanId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        medicalRecordFacade.updateMedicalRecord(record);

        verify(medicalRecordDao).updateMedicalRecord(record);
    }
}
