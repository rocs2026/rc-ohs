package com.rocs.rc.ohs.app.facade.medicalrecord.impl;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
import com.rocs.rc.ohs.data.dao.person.PersonDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test the {@link MedicalRecordFacadeImpl}.
 */
@ExtendWith(MockitoExtension.class)
public class MedicalRecordFacadeImplTest {

    /**
     * Mock DAO used to simulate database operations.
     */
    @Mock
    private MedicalRecordDao medicalRecordDao;

    @Mock
    private PersonDao personDao;

    /**
     * Facade being tested.
     */
    private MedicalRecordFacadeImpl medicalRecordFacade;

    /**
     * Wires the facade to its DAO.
     *
     * @param newMedicalRecordDao the medical record DAO
     * @param newPersonDao the person DAO
     */
    public void MedicalRecordFacadeImpl(
            MedicalRecordDao newMedicalRecordDao,
            PersonDao newPersonDao) {

        this.medicalRecordDao = newMedicalRecordDao;
        this.personDao = newPersonDao;
    }

    /**
     * Prepares the facade with mock dao before each test.
     */
    @BeforeEach
    void setUp() {
        medicalRecordFacade = new MedicalRecordFacadeImpl(medicalRecordDao, personDao);
    }

    /**
     * Tests if the facade returns the matching patient record.
     */
    @Test
    void testSearchFound() {
        MedicalRecordDTO record = new MedicalRecordDTO();
        record.setPatientId("p1");
        record.setFirstName("Jowan");
        record.setLastName("Quirona");
        record.setMedicalRecordId("mr1");

        when(medicalRecordDao.search("Jowan")).thenReturn(List.of(record));

        List<MedicalRecordDTO> results = medicalRecordFacade.search("Jowan");

        assertEquals(1, results.size());
        assertEquals("Jowan", results.get(0).getFirstName());

        verify(medicalRecordDao).search("Jowan");
    }

    /**
     * Tests if the facade returns an empty list
     * when no matching patient is found.
     */
    @Test
    void testSearchEmpty() {
        when(medicalRecordDao.search("Unknown")).thenReturn(List.of());

        List<MedicalRecordDTO> results = medicalRecordFacade.search("Unknown");

        assertTrue(results.isEmpty());
        verify(medicalRecordDao).search("Unknown");
    }

    /**
     * Tests if the facade passes a null keyword to the DAO.
     */
    @Test
    void testSearchNull() {
        when(medicalRecordDao.search(null)).thenReturn(List.of());

        List<MedicalRecordDTO> results = medicalRecordFacade.search(null);

        assertTrue(results.isEmpty());
        verify(medicalRecordDao).search(null);
    }

    /**
     * Tests if an exception from the DAO is passed through the facade.
     */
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

    /**
     * Returns false if the ID has no match.
     */
    @Test
    void testUpdateNoId() {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(allisonId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(false);

        boolean result = medicalRecordFacade.updateMedicalRecord(record);

        assertFalse(result);
    }

    /**
     * Returns false if name has no match.
     */
    @Test
    void testUpdateNoName() {
        String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(allisonId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(false);

        boolean result = medicalRecordFacade.updateMedicalRecord(record);

        assertFalse(result);
    }

    /**
     * Returns true when update is successful for a single ID.
     */
    @Test
    void testUpdateIdSucceed() {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(jowanId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        boolean result = medicalRecordFacade.updateMedicalRecord(record);

        assertTrue(result);
    }

    /**
     * Returns true when update is successful for single name.
     */
    @Test
    void testUpdateNameSucceed() {
        String antonioId = "669ce09d-4086-4497-a76e-8cb9afe2b635";
        String antonioConditions = "Asthma";
        MedicalRecord record = buildRecord(antonioId, antonioConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        boolean result = medicalRecordFacade.updateMedicalRecord(record);

        assertTrue(result);
    }

    /**
     * Update works when chosen from multiple search results.
     */
    @Test
    void testUpdateMultipleResults() {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(jowanId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        boolean result = medicalRecordFacade.updateMedicalRecord(record);

        assertTrue(result);
    }

    /**
     * Verifies that the updated record is passed.
     */
    @Test
    void testUpdateToDao() {
        String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
        String jowanConditions = "Hypertension";
        MedicalRecord record = buildRecord(jowanId, jowanConditions);
        when(medicalRecordDao.updateMedicalRecord(record)).thenReturn(true);

        medicalRecordFacade.updateMedicalRecord(record);

        verify(medicalRecordDao).updateMedicalRecord(record);
    }

    @Test
    void updateMissingIdThrows() {
        MedicalRecord noId = new MedicalRecord();
        MedicalRecord blankId = new MedicalRecord();
        blankId.setId(" ");

        assertThrows(IllegalArgumentException.class,
                () -> medicalRecordFacade.updateMedicalRecord(null));

        assertThrows(IllegalArgumentException.class,
                () -> medicalRecordFacade.updateMedicalRecord(noId));

        assertThrows(IllegalArgumentException.class,
                () -> medicalRecordFacade.updateMedicalRecord(blankId));

        verifyNoInteractions(medicalRecordDao);
    }

    /**
     * Verifies patient name.
     */
    @Test
    void findPatientsTrims() {
        List<Person> patients = List.of(new Person());

        when(personDao.findByName("Juan")).thenReturn(patients);

        assertSame(patients, medicalRecordFacade.findPatients("  Juan  "));
    }

    /**
     * Skips blank keywords.
     */
    @Test
    void findBlankEmpty() {
        assertTrue(medicalRecordFacade.findPatients(null).isEmpty());
        assertTrue(medicalRecordFacade.findPatients(" ").isEmpty());

        verifyNoInteractions(personDao);
    }

    /**
     * Checks DAO arguments.
     */
    @Test
    void addTrims() {
        Person patient = new Person();

        when(medicalRecordDao.addMedicalRecord(any(MedicalRecord.class)))
                .thenReturn(true);

        assertTrue(medicalRecordFacade.addMedicalRecord(
                patient, " Asthma ", " Peanuts "));

        ArgumentCaptor<MedicalRecord> captor =
                ArgumentCaptor.forClass(MedicalRecord.class);

        verify(medicalRecordDao).addMedicalRecord(captor.capture());

        assertSame(patient, captor.getValue().getPatient());
        assertEquals("Asthma", captor.getValue().getMedicalConditions());
        assertEquals("Peanuts", captor.getValue().getAllergies());
    }

    @Test
    void addDaoFails() {
        when(medicalRecordDao.addMedicalRecord(any(MedicalRecord.class)))
                .thenReturn(false);

        assertFalse(medicalRecordFacade.addMedicalRecord(
                new Person(), "Asthma", "Peanuts"));
    }

    @Test
    void addMissingInput() {
        Person patient = new Person();

        assertFalse(medicalRecordFacade.addMedicalRecord(
                null, "Asthma", "Peanuts"));

        assertFalse(medicalRecordFacade.addMedicalRecord(
                patient, " ", "Peanuts"));

        assertFalse(medicalRecordFacade.addMedicalRecord(
                patient, "Asthma", null));

        verifyNoInteractions(medicalRecordDao);
    }

    /**
     * Finds by patient full name.
     */
    @Test
    void findByFullName() {
        Person patient = new Person();
        patient.setId("patient-001");
        patient.setFirstName("Juan");
        patient.setLastName("Cruz");

        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);

        List<MedicalRecord> records = List.of(record);

        when(medicalRecordDao.findByPatientName("Juan Cruz"))
                .thenReturn(records);

        assertEquals(records, medicalRecordFacade.findMedicalRecords(patient));
    }

    @Test
    void findNullEmpty() {
        assertTrue(medicalRecordFacade.findMedicalRecords(null).isEmpty());

        verifyNoInteractions(medicalRecordDao);
    }
}
    }
}
