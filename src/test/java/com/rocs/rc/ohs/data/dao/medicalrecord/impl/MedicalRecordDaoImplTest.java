package com.rocs.rc.ohs.data.dao.medicalrecord.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.sql.Types;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the {@link MedicalRecordDaoImpl} class.
 * Tests {@link MedicalRecordDaoImpl}.
 */
@ExtendWith(MockitoExtension.class)
class MedicalRecordDaoImplTest {

    /**
     * Tests record ID.
     */
    private static final String RECORD_ID =
            "4e49eb71-3481-476b-b6ba-5662a48df1e5";

        /**
         * Holds the static mock used to control database connection creation.
         */
        private MockedStatic<ConnectionHelper> helper;

        /**
         * Represents the database connection used during DAO operations.
         */
        /**
         * Test patient ID.
         */
        private static final String PATIENT_ID =
                "ea67a306-d343-4847-b204-c92f2d4cc9e0";

        /**
         * Test consultation ID.
         */
        private static final String CONSULTATION_ID =
                "a451a504-a3d4-4721-bf8d-a18b8c199356";

        /**
         * Mock connection.
         */
        @Mock
        private Connection connection;

        /**
         * Simulates the prepared SQL statement sent to the database.
         */
        /**
         * Mock prepared statement.
         */
        @Mock
        private PreparedStatement statement;

        /** DAO under test. */
        /**
         * Supplies the mocked rows returned by a database query.
         */
        private ResultSet resultSet;

        /**
         * Provides access to the search functionality being tested.
         */
        private MedicalRecordDao dao;

        /**
         * Provides access to the medical record update implementation.
         */
        private MedicalRecordDaoImpl medicalRecordDao;

        /**
         * Record prepared statement
         */
        private PreparedStatement findRecords;

        /**
         * Inserts medical records.
         */
        private PreparedStatement insertRecord;

        /**
         * Mock database result set.
         */
        private ResultSet recordResult;

        /**
         * Prepares the mocked JDBC objects and connects them to the DAO
         * before each individual test is executed.
         *
         * @throws SQLException if preparing the mocked database objects fails
         */
        @BeforeEach
        void setUp() throws SQLException {
            lenient().when(connection.prepareStatement(anyString()))
                    .thenReturn(statement);

            connection = mock(Connection.class);
            statement = mock(PreparedStatement.class);
            resultSet = mock(ResultSet.class);

            lenient().when(connection.prepareStatement(anyString())).thenReturn(statement);
            lenient().when(statement.executeQuery()).thenReturn(resultSet);

            helper = mockStatic(ConnectionHelper.class);
            helper.when(ConnectionHelper::getConnection).thenReturn(connection);

            dao = new MedicalRecordDaoImpl();
            medicalRecordDao = new MedicalRecordDaoImpl(connection);

            findRecords = mock(PreparedStatement.class);
            insertRecord = mock(PreparedStatement.class);
            recordResult = mock(ResultSet.class);
        }

        /**
         * Releases the static ConnectionHelper mock after a test finishes
         * to prevent it from affecting other tests.
         */
        @AfterEach
        void tearDown() {
            helper.close();
        }

        /**
         * Builds a sample medical record containing the information
         * needed by the update test cases.
         *
         * @param id         the identifier assigned to the medical record
         * @param conditions the medical conditions to store in the record
         * @return MedicalRecord object populated with the supplied values
         */
        private MedicalRecord createMedicalRecord(String id, String conditions) {
            MedicalRecord record = new MedicalRecord();
            record.setId(id);
            record.setMedicalConditions(conditions);
            return record;
        }

        /**
         * Verifies that searching with a valid keyword maps all record fields.
         *
         * @throws SQLException if a mocked result set operation fails
         */
        @Test
        void testSearchValidRecord() throws SQLException {
            LocalDateTime date = LocalDateTime.of(2026, 10, 20, 9, 30);

            when(resultSet.next()).thenReturn(true, false);
            when(resultSet.getString("p_id")).thenReturn("p1");
            when(resultSet.getString("first_name")).thenReturn("Jowan");
            when(resultSet.getString("middle_name")).thenReturn("A");
            when(resultSet.getString("last_name")).thenReturn("Quirona");
            when(resultSet.getString("mr_id")).thenReturn("mr1");
            when(resultSet.getString("medical_conditions")).thenReturn("Asthma");
            when(resultSet.getString("allergies")).thenReturn("Peanut allergy");
            when(resultSet.getTimestamp("consultation_date"))
                    .thenReturn(Timestamp.valueOf(date));
            when(resultSet.getString("complaint")).thenReturn("Cough");
            when(resultSet.getString("diagnosis")).thenReturn("Infection");
            when(resultSet.getString("treatment")).thenReturn("Antibiotics");

            List<MedicalRecordDTO> searchResults = dao.search("Jowan");

            assertEquals(1, searchResults.size());

            MedicalRecordDTO dto = searchResults.getFirst();
            assertEquals("p1", dto.getPatientId());
            assertEquals("Jowan", dto.getFirstName());
            assertEquals("A", dto.getMiddleName());
            assertEquals("Quirona", dto.getLastName());
            assertEquals("mr1", dto.getMedicalRecordId());
            assertEquals("Asthma", dto.getMedicalConditions());
            assertEquals("Peanut allergy", dto.getAllergies());
            assertEquals("Cough", dto.getComplaint());
            assertEquals("Infection", dto.getDiagnosis());
            assertEquals("Antibiotics", dto.getTreatment());
            assertEquals(date, dto.getConsultationDate());
        }

        /**
         * Confirms that a medical record can still be retrieved
         * when its patient does not have an associated consultation.
         *
         * @throws SQLException if reading the mocked query result fails
         */
        @Test
        void testSearchWithoutConsultation() throws SQLException {
            when(resultSet.next()).thenReturn(true, false);
            when(resultSet.getString("p_id")).thenReturn("p1");
            when(resultSet.getString("mr_id")).thenReturn("mr1");

            List<MedicalRecordDTO> recordsWithoutConsultation =
                    dao.search("Jowan");

            assertEquals(1, recordsWithoutConsultation.size());
            assertNull(recordsWithoutConsultation.getFirst().getConsultationDate());
        }

        /**
         * Checks whether leading and trailing spaces are removed
         * before the search keyword is used in the SQL parameters.
         *
         * @throws SQLException if the mocked SQL parameter operation fails
         */
        @Test
        void testSearchTrimsKeyword() throws SQLException {
            when(resultSet.next()).thenReturn(false);

            dao.search("  Quirona  ");

            final int totalParams = 6;
            for (int i = 1; i <= totalParams; i++) {
                verify(statement).setString(i, "%Quirona%");
            }
        }

        /**
         * Verifies that searching returns an empty list when no rows match.
         *
         * @throws SQLException if the mocked query execution fails
         */
        @Test
        void testSearchNoResults() throws SQLException {
            when(resultSet.next()).thenReturn(false);

            List<MedicalRecordDTO> emptySearchResults = dao.search("Unknown");

            assertTrue(emptySearchResults.isEmpty());
        }

        /**
         * Verifies that blank or null keywords return an empty list without querying.
         *
         * @throws SQLException if preparing the statement fails
         */
        @Test
        // void updateIdNotFound() throws SQLException {
        void testSearchBlankKeyword() throws SQLException {
            List<MedicalRecordDTO> blankResults = dao.search("   ");

            assertTrue(blankResults.isEmpty());
            verify(connection, never()).prepareStatement(anyString());
        }

        /**
         * Verifies that a SQLException is wrapped in a RuntimeException.
         *
         * @throws SQLException if configuring the mocked exception fails
         */
        @Test
        void testSearchSqlException() throws SQLException {
            when(statement.executeQuery())
                    .thenThrow(new SQLException("Database error"));

            assertThrows(RuntimeException.class, () -> dao.search("Jowan"));
        }

        /**
         * Ensures that updating a medical record returns false
         * when the database reports that no row was changed.
         *
         * @throws SQLException if the mocked update operation fails
         */
        @Test
        void testUpdateNoId() throws SQLException {
            String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
            String jowanConditions = "Hypertension";

            when(statement.executeUpdate()).thenReturn(0);

            boolean result = medicalRecordDao.updateMedicalRecord(
                    buildRecord("ea67a306-d343-4847-b204-c92f2d4cc90",
                            "Hypertension"));
            boolean updateResultNoId = medicalRecordDao.updateMedicalRecord(
                    createMedicalRecord(allisonId, jowanConditions));

            assertFalse(updateResultNoId);
        }

        /**
         * Returns false if name has no match.
         *
         * @throws SQLException if executing the mocked update fails
         */
        @Test
        // void updateNoMatch() throws SQLException {
        void testUpdateNoName() throws SQLException {
            String allisonId = "ea67a306-d343-4847-b204-c92f2d4cc9e0";
            String jowanConditions = "Hypertension";

            when(statement.executeUpdate()).thenReturn(0);

            boolean result = medicalRecordDao.updateMedicalRecord(
                    buildRecord(PATIENT_ID, "Hypertension"));
            boolean updateResultNoName = medicalRecordDao.updateMedicalRecord(
                    createMedicalRecord(allisonId, jowanConditions));

            assertFalse(updateResultNoName);
        }

        /**
         * Returns true when update is successful for single ID.
         *
         * @throws SQLException if the mocked update statement fails
         */
        @Test
        // void updateOneRecord() throws SQLException {
        void testUpdateIdSucceed() throws SQLException {
            String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
            String jowanConditions = "Hypertension";

            when(statement.executeUpdate()).thenReturn(1);

            boolean result = medicalRecordDao.updateMedicalRecord(
                    buildRecord(RECORD_ID, "Hypertension"));
            boolean updateResultSingle = medicalRecordDao.updateMedicalRecord(
                    createMedicalRecord(jowanId, jowanConditions));

            assertTrue(updateResultSingle);
        }

        /**
         * Checks that a medical record can be updated using
         * the supplied patient record identifier.
         *
         * @throws SQLException if the database update simulation fails
         */
        @Test
        // void updateAnotherMatch() throws SQLException {
        void testUpdateNameSucceed() throws SQLException {
            String antonioId = "669ce09d-4086-4497-a76e-8cb9afe2b635";
            String antonioConditions = "Asthma";
            when(statement.executeUpdate()).thenReturn(1);

            boolean result = medicalRecordDao.updateMedicalRecord(
                    buildRecord("669ce09d-4086-4497-a76e-8cb9afe2b635",
                            "Asthma"));

            assertTrue(result);
            boolean updateResultName = medicalRecordDao.updateMedicalRecord(
                    createMedicalRecord(antonioId, antonioConditions));
            assertTrue(updateResultName);
        }

        /**
         * Update should work even if chosen from multiple search results.
         *
         * @throws SQLException if the database update simulation fails
         */

        @Test
        // void updateSelectedResult() throws SQLException {
        void testUpdateMultipleResults() throws SQLException {
            String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
            String jowanConditions = "Hypertension";
            when(statement.executeUpdate()).thenReturn(1);

            boolean result = medicalRecordDao.updateMedicalRecord(
                    buildRecord("4e49b71-3481-476b-b6ba-5662a48df1e5",
                            "Hypertension"));

            assertTrue(result);
            boolean updateResultMultiple = medicalRecordDao.updateMedicalRecord(
                    createMedicalRecord(jowanId, jowanConditions));
            assertTrue(updateResultMultiple);
        }

        /**
         * Verifies that update returns false when a SQLException occurs.
         *
         * @throws SQLException if configuring the mocked exception fails
         */
        @Test
        // void updateUsesValues() throws SQLException {
        void testUpdateSqlException() throws SQLException {
            String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
            String jowanConditions = "Hypertension";
            when(statement.executeUpdate())
                    .thenThrow(new SQLException("Update failed"));
            boolean updateResultError = medicalRecordDao.updateMedicalRecord(
                    createMedicalRecord(jowanId, jowanConditions));
            assertFalse(updateResultError);
        }

        /**
         * Verify that correct values are actually passed to the statement.
         *
         * @throws SQLException if verification failed or dropped
         */
        @Test
        void testUpdateStatementParameters() throws SQLException {
            String jowanId = "4e49eb71-3481-476b-b6ba-5662a48df1e5";
            String jowanConditions = "Hypertension";
            when(statement.executeUpdate()).thenReturn(1);
            medicalRecordDao.updateMedicalRecord(
                    buildRecord(RECORD_ID, "Hypertension"));

            // verify(statement).setString(1, "Hypertension");
            //         createMedicalRecord(jowanId, jowanConditions));
            verify(statement).setString(1, jowanConditions);
            verify(statement).setString(2, null);
            verify(statement).setString(3, RECORD_ID);
            verify(statement).executeUpdate();
        }

        @Test
        void addOptionalConsult() throws SQLException {
            when(connection.prepareStatement(
                    QueryConstants.ADD_MEDICAL_RECORD_STATEMENT))
                    .thenReturn(insertRecord);
            when(insertRecord.executeUpdate()).thenReturn(1);

            assertTrue(medicalRecordDao.addMedicalRecord(
                    newMedicalRecord(RECORD_ID, CONSULTATION_ID)));
            assertTrue(medicalRecordDao.addMedicalRecord(
                    newMedicalRecord(RECORD_ID, null)));

            verify(insertRecord, times(2)).setString(1, RECORD_ID);
            verify(insertRecord, times(2)).setString(2, PATIENT_ID);
            verify(insertRecord).setString(3, CONSULTATION_ID);
            verify(insertRecord, times(2)).setString(4, "Asthma");
            verify(insertRecord, times(2)).setString(5, "Peanuts");
            verify(insertRecord).setNull(3, Types.VARCHAR);
        }

        @Test
        void addInvalidOrFails() throws SQLException {
            MedicalRecord noPatient = newMedicalRecord(RECORD_ID, null);
            noPatient.setPatient(null);

            MedicalRecord noPatientId = newMedicalRecord(RECORD_ID, null);
            noPatientId.getPatient().setId(null);

            assertFalse(medicalRecordDao.addMedicalRecord(null));
            assertFalse(medicalRecordDao.addMedicalRecord(noPatient));
            assertFalse(medicalRecordDao.addMedicalRecord(noPatientId));

            verify(connection, never()).prepareStatement(
                    QueryConstants.ADD_MEDICAL_RECORD_STATEMENT);

            when(connection.prepareStatement(
                    QueryConstants.ADD_MEDICAL_RECORD_STATEMENT))
                    .thenReturn(insertRecord);
            when(insertRecord.executeUpdate()).thenReturn(0);

            assertFalse(medicalRecordDao.addMedicalRecord(
                    newMedicalRecord(RECORD_ID, CONSULTATION_ID)));

            doThrow(new SQLException("failed"))
                    .when(insertRecord).executeUpdate();

            assertFalse(medicalRecordDao.addMedicalRecord(
                    newMedicalRecord(RECORD_ID, CONSULTATION_ID)));
        }

        @Test
        void findByNameMatches() throws SQLException {
            when(connection.prepareStatement(
                    QueryConstants.GET_MEDICAL_RECORDS_BY_PATIENT_STATEMENT))
                    .thenReturn(findRecords);
            when(findRecords.executeQuery()).thenReturn(recordResult);
            when(recordResult.next()).thenReturn(true, true, false);
            stubRow(CONSULTATION_ID);

            List<MedicalRecord> records =
                    medicalRecordDao.findByPatientName("Juan Dela Cruz");

            assertEquals(2, records.size());
            assertEquals(PATIENT_ID, records.getFirst().getPatient().getId());
            assertEquals(PATIENT_ID, records.get(1).getPatient().getId());
            verify(findRecords).setString(1, "%juan dela cruz%");
        }

        @Test
        void findByNameEmpty()
                throws SQLException {
            when(connection.prepareStatement(
                    QueryConstants.GET_MEDICAL_RECORDS_BY_PATIENT_STATEMENT))
                    .thenReturn(findRecords);
            when(findRecords.executeQuery()).thenReturn(recordResult);
            when(recordResult.next()).thenReturn(false);

            List<MedicalRecord> records =
                    medicalRecordDao.findByPatientName("Juan Dela Cruz");

            assertTrue(records.isEmpty());
        }

        @Test
        void findByNameQueryFails()
                throws SQLException {
            when(connection.prepareStatement(
                    QueryConstants.GET_MEDICAL_RECORDS_BY_PATIENT_STATEMENT))
                    .thenReturn(findRecords);
            doThrow(new SQLException("failed"))
                    .when(findRecords).executeQuery();

            List<MedicalRecord> records =
                    medicalRecordDao.findByPatientName("Juan Dela Cruz");

            assertTrue(records.isEmpty());
        }

        @Test
        void findByNameBlank()
                throws SQLException {
            List<MedicalRecord> records = medicalRecordDao.findByPatientName(" ");

            assertTrue(records.isEmpty());
            verify(connection, never()).prepareStatement(
                    QueryConstants.GET_MEDICAL_RECORDS_BY_PATIENT_STATEMENT);
        }

        /**
         * Creates a record for update tests.
         *
         * @param id         the record ID.
         * @param conditions the medical conditions.
         * @return the prepared record.
         */
        private MedicalRecord buildRecord(String id, String conditions) {
            MedicalRecord record = new MedicalRecord();
            record.setId(id);
            record.setMedicalConditions(conditions);
            return record;
        }

        /**
         * Creates a patient record with optional consultation.
         *
         * @param id             the record ID.
         * @param consultationId the consultation ID, if available.
         * @return the prepared record.
         */
        private MedicalRecord newMedicalRecord(String id, String consultationId) {
            Person patient = new Person();
            patient.setId(PATIENT_ID);

            MedicalRecord record = new MedicalRecord();
            record.setId(id);
            record.setPatient(patient);

            if (consultationId != null) {
                Consultation consultation = new Consultation();
                consultation.setId(consultationId);
                record.setConsultation(consultation);
            }

            record.setMedicalConditions("Asthma");
            record.setAllergies("Peanuts");
            return record;
        }

        /**
         * Sets mock result set values.
         *
         * @param consultationId the consultation ID.
         * @throws SQLException if a database value cannot be read.
         */
        private void stubRow(String consultationId) throws SQLException {
            when(recordResult.getString("id")).thenReturn(RECORD_ID);
            when(recordResult.getString("patient_id")).thenReturn(PATIENT_ID);
            when(recordResult.getString("consultation_id"))
                    .thenReturn(consultationId);
            when(recordResult.getString("medical_conditions"))
                    .thenReturn("Asthma");
            when(recordResult.getString("allergies")).thenReturn("Peanuts");
        }
    }
