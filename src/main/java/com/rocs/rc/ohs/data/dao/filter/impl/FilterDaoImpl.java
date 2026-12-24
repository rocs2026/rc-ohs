package com.rocs.rc.ohs.data.dao.filter.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.filter.FilterDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements the data access operations for filtering medical records.
 */
public class FilterDaoImpl implements FilterDao {

    /**
     * Retrieves the medical records that match the given criteria.
     * A null or blank criterion is ignored.
     * @param patientName first or last name of the patient, may be null.
     * @param medicalCondition medical condition of the patient, may be null.
     * @param allergy allergy of the patient, may be null.
     * @return list of matching {@link MedicalRecord} records,
     *         or an empty list if none match.
     * @throws RuntimeException if the database query fails.
     */
    @Override
    public List<MedicalRecord> filterMedicalRecords(String patientName,
                                                    String medicalCondition,
                                                    String allergy) {

        List<String> conditions = new ArrayList<>();
        List<String> params = new ArrayList<>();

        // Ipunin muna ang conditions; lalagyan lang ng "where" kung may laman
        StringBuilder sql = new StringBuilder(
                "select m.id, m.medical_conditions, m.allergies, "
                        + "p.id as patient_id, p.first_name, "
                        + "p.middle_name, p.last_name "
                        + "from medical_record m "
                        + "join person p on p.id = m.patient_id");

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

        try (Connection conn = ConnectionHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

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

    /**
     * {@inheritDoc}
     */
    @Override
    public List<MedicalRecord> findByStudentNumber(String studentNumber) {
        String sql = "select m.id, m.medical_conditions, m.allergies, "
                + "p.id as patient_id, p.first_name, "
                + "p.middle_name, p.last_name "
                + "from medical_record m "
                + "join person p on p.id = m.patient_id "
                + "join student s on s.person_id = p.id "
                + "where s.student_number = ?";

        List<MedicalRecord> records = new ArrayList<>();

        try (Connection conn = ConnectionHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentNumber);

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

    /**
     * {@inheritDoc}
     */
    @Override
    public String findStudentNumber(String patientId) {
        try (Connection conn = ConnectionHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     QueryConstants.FIND_STUDENT_NUMBER_BY_PATIENT)) {

            stmt.setString(1, patientId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getString("student_number") : null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find student number.", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Consultation> findConsultationsByPatientId(String patientId) {
        String sql = "select consultation_date, complaint, diagnosis "
                + "from consultation "
                + "where patient_id = ? "
                + "order by consultation_date";

        List<Consultation> consultations = new ArrayList<>();

        try (Connection conn = ConnectionHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, patientId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Consultation consultation = new Consultation();
                    Timestamp date = rs.getTimestamp("consultation_date");
                    if (date != null) {
                        consultation.setConsultationDate(
                                date.toLocalDateTime());
                    }
                    consultation.setComplaint(rs.getString("complaint"));
                    consultation.setDiagnosis(rs.getString("diagnosis"));
                    consultations.add(consultation);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find consultations.", e);
        }
        return consultations;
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
        return "%" + value.trim().toLowerCase() + "%";
    }
}
