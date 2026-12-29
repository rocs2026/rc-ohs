package com.rocs.rc.ohs.data.dao.medicalrecord.impl;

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
import java.util.Locale;

/**
 * Dao implementation for handling medical records in the database.
 */
public class MedicalRecordDaoImpl implements MedicalRecordDao {

    private final Connection connection;

    /**
     * Default constructor that fetches connection from helper.
     */
    public MedicalRecordDaoImpl() {
        this(ConnectionHelper.getConnection());
    }

    /**
     * Create a DAO that uses the given database connection.
     *
     * @param newConnection connection.
     */
    public MedicalRecordDaoImpl(Connection newConnection) {
        this.connection = newConnection;
    }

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

    @Override
    public List<MedicalRecord> filterMedicalRecords(String patientName,
                                                    String medicalCondition,
                                                    String allergy) {

        List<String> conditions = new ArrayList<>();
        List<String> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                QueryConstants.SELECT_FILTERED_MEDICAL_RECORD);

        if (hasValue(patientName)) {
            conditions.add("(lower(p.first_name) like ?"
                    + " or lower(p.last_name) like ?"
                    + " or lower(concat(p.last_name, ', ', p.first_name)) like ?"
                    + " or lower(concat(p.first_name, ' ', p.last_name)) like ?"
                    + " or lower(concat(p.first_name, ' ', p.middle_name,"
                    + " ' ', p.last_name)) like ?)");
            for (int i = 0; i < 5; i++) {
                params.add(toPattern(patientName));
            }
        }
        if (hasValue(medicalCondition)) {
            conditions.add("lower(m.medical_conditions) like ?");
            params.add(toPattern(medicalCondition));
        }
        if (hasValue(allergy)) {
            conditions.add("lower(m.allergies) like ?");
            params.add(toPattern(allergy));
        }
        if (!conditions.isEmpty()) {
            sql.append(" where ").append(String.join(" and ", conditions));
        }
        sql.append(" order by p.last_name, p.first_name");

        List<MedicalRecord> records = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(
                sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setString(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(toMedicalRecord(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to filter medical records.", e);
        }
        return records;
    }

    @Override
    public List<MedicalRecord> findByStudentNumber(String studentNumber) {
        List<MedicalRecord> records = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(
                QueryConstants.FIND_MEDICAL_RECORD_BY_STUDENT_NUMBER)) {

            stmt.setString(1, toPattern(studentNumber));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(toMedicalRecord(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find medical records.", e);
        }
        return records;
    }

    @Override
    public String findStudentNumber(String patientId) {
        try (PreparedStatement stmt = connection.prepareStatement(
                QueryConstants.FIND_STUDENT_NUMBER_BY_PATIENT)) {

            stmt.setString(1, patientId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("student_number") : null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find student number.", e);
        }
    }

    private MedicalRecord toMedicalRecord(ResultSet rs) throws SQLException {
        Person patient = new Person();
        patient.setId(rs.getString("patient_id"));
        patient.setFirstName(rs.getString("first_name"));
        patient.setMiddleName(rs.getString("middle_name"));
        patient.setLastName(rs.getString("last_name"));

        MedicalRecord record = new MedicalRecord();
        record.setId(rs.getString("id"));
        record.setPatient(patient);
        record.setMedicalConditions(rs.getString("medical_conditions"));
        record.setAllergies(rs.getString("allergies"));
        return record;
    }

    private boolean hasValue(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String toPattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
