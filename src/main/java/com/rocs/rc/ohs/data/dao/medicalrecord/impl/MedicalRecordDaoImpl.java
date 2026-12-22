package com.rocs.rc.ohs.data.dao.medicalrecord.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.medicalrecord.MedicalRecordDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dao implementation for handling medical records in the database.
 */
public class MedicalRecordDaoImpl implements MedicalRecordDao {

    private final Connection connection;

    /**
     * Default constructor that fetches connection from helper.
     * creates a DAO using the applications database connections.
     */
    public MedicalRecordDaoImpl() {
        this(ConnectionHelper.getConnection());
    }

    /**
     * Creates a DAO using the supplied database connection.
     *
     * @param newConnection the database connection to use.
     */
    public MedicalRecordDaoImpl(Connection newConnection) {
        this.connection = newConnection;
    }

    /**
     * Retrieves medical records matching a patient's name.
     *
     * @param patientName the patient's name.
     * @return matching medical records.
     */
    @Override
    public List<MedicalRecord> findByPatientName(String patientName) {
        List<MedicalRecord> records = new ArrayList<>();

        if (patientName == null || patientName.trim().isEmpty()) {
            return records;
        }

        String searchPattern =
                "%" + patientName.trim().toLowerCase(Locale.ROOT) + "%";

        try (PreparedStatement statement = connection.prepareStatement(
                QueryConstants.GET_MEDICAL_RECORDS_BY_PATIENT_STATEMENT);
             ResultSet result = statement.executeQuery()) {

            statement.setString(1, searchPattern);

            while (result.next()) {
                records.add(mapMedicalRecord(result));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

    /**
     * Saves a medical record to the database.
     *
     * @param medicalRecord the medical record to save.
     * @return true if the record was saved successfully, otherwise false.
     */
    @Override
    public boolean addMedicalRecord(MedicalRecord medicalRecord) {

        if (medicalRecord == null || medicalRecord.getPatient() == null
                || medicalRecord.getPatient().getId() == null) {
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                QueryConstants.ADD_MEDICAL_RECORD_STATEMENT)) {

            statement.setString(1, medicalRecord.getId());
            statement.setString(2, medicalRecord.getPatient().getId());

            Consultation consultation = medicalRecord.getConsultation();

            if (consultation == null) {
                statement.setNull(3, Types.VARCHAR);
            } else {
                statement.setString(3, consultation.getId());
            }

            statement.setString(4, medicalRecord.getMedicalConditions());
            statement.setString(5, medicalRecord.getAllergies());

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private MedicalRecord mapMedicalRecord(ResultSet result)
            throws SQLException {

        MedicalRecord record = new MedicalRecord();
        record.setId(result.getString("id"));

        Person patient = new Person();
        patient.setId(result.getString("patient_id"));
        record.setPatient(patient);

        String consultationId = result.getString("consultation_id");

        if (consultationId != null) {
            Consultation consultation = new Consultation();
            consultation.setId(consultationId);
            record.setConsultation(consultation);
        }

        record.setMedicalConditions(
                result.getString("medical_conditions"));
        record.setAllergies(result.getString("allergies"));

        return record;
    }

    /** {@inheritDoc} */
    @Override
    public List<MedicalRecordDTO> search(String keyword) {
        List<MedicalRecordDTO> records = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return records;
        }

        String queryPattern = "%" + keyword.trim() + "%";

        try (PreparedStatement ps = connection.prepareStatement(
                QueryConstants.SEARCH_MEDICAL_RECORD)) {

            final int totalParams = 6;

            for (int i = 1; i <= totalParams; i++) {
                ps.setString(i, queryPattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(toDTO(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to search medical records", e);
        }

        return records;
    }

    @Override
 public boolean updateMedicalRecord(MedicalRecord medicalRecord) {
        try (PreparedStatement statement =
                     connection.prepareStatement(
                             QueryConstants.UPDATE_MEDICAL_RECORD_STATEMENT)) {
            statement.setString(1, medicalRecord.getMedicalConditions());
            statement.setString(2, medicalRecord.getAllergies());
            statement.setString(3, medicalRecord.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Failed to update medical record: " + e.getMessage());
            return false;
        }
    }

    /**
     * Converts a result set row into a medical record DTO.
     *
     * @param rs the result set containing the patient record
     * @return the medical record DTO
     * @throws SQLException if an error occurs while reading the result set
     */
    private MedicalRecordDTO toDTO(ResultSet rs)
            throws SQLException {
        MedicalRecordDTO dto = new MedicalRecordDTO();
        dto.setPatientId(rs.getString("p_id"));
        dto.setFirstName(rs.getString("first_name"));
        dto.setMiddleName(rs.getString("middle_name"));
        dto.setLastName(rs.getString("last_name"));
        dto.setMedicalRecordId(rs.getString("mr_id"));
        dto.setMedicalConditions(
                rs.getString("medical_conditions"));
        dto.setAllergies(rs.getString("allergies"));
        dto.setComplaint(rs.getString("complaint"));
        dto.setDiagnosis(rs.getString("diagnosis"));
        dto.setTreatment(rs.getString("treatment"));

        Timestamp consultationTimestamp = rs.getTimestamp("consultation_date");
        dto.setConsultationDate(
                consultationTimestamp != null ? consultationTimestamp.toLocalDateTime() : null);

        return dto;
    }
}
