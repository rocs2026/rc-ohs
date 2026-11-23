package com.rocs.rc.ohs.data.dao.consultation.impl;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicine.Medicine;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.prescription.Prescription;
import com.rocs.rc.ohs.data.connection.ConnectionHelper;
import com.rocs.rc.ohs.data.dao.consultation.ConsultationDao;
import com.rocs.rc.ohs.data.utils.QueryConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link ConsultationDao}.
 */
public class ConsultationDaoImpl implements ConsultationDao {

    @Override
    public Consultation add(Consultation consultation) {
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.ADD_CONSULTATION_STATEMENT)) {
            Timestamp date =
                    Timestamp.valueOf(consultation.getConsultationDate());
            statement.setString(1, consultation.getId());
            statement.setString(2, consultation.getPatient().getId());
            statement.setString(3, consultation.getStaff().getId());
            statement.setString(4, consultation.getRecordType().getValue());
            statement.setTimestamp(5, date);
            statement.setString(6, consultation.getComplaint());
            statement.setString(7, consultation.getDiagnosis());
            statement.setString(8, consultation.getTreatment());
            statement.setString(9, consultation.getActionTaken());
            statement.setString(10, consultation.getRemarks());
            int rows = statement.executeUpdate();
            if (rows < 1) {
                System.out.println("No consultation row was saved.");
            }
        } catch (SQLException ex) {
            System.out.println(
                    "Could not save consultation: " + ex.getMessage());
        }
        return consultation;
    }

    @Override
    public Prescription addPrescription(Prescription prescription) {
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.ADD_PRESCRIPTION_STATEMENT)) {
            statement.setString(1, prescription.getId());
            statement.setString(2, prescription.getConsultation().getId());
            statement.setString(3, prescription.getMedicineStock().getId());
            statement.setString(4, prescription.getPersonnel().getId());
            statement.setInt(5, prescription.getQuantityToDispense());
            statement.setString(6, prescription.getDose());
            statement.setString(7, prescription.getFrequency());
            statement.setString(8, prescription.getInstructions());
            int rows = statement.executeUpdate();
            if (rows < 1) {
                System.out.println("No prescription row was saved.");
            }
        } catch (SQLException ex) {
            System.out.println(
                    "Could not save prescription: " + ex.getMessage());
        }
        return prescription;
    }

    @Override
    public List<Person> findPatientsByName(String firstName, String lastName) {
        List<Person> persons = new ArrayList<>();
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.FIND_PERSON_BY_NAME_STATEMENT)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Person person = new Person();
                    person.setId(resultSet.getString("id"));
                    person.setFirstName(resultSet.getString("first_name"));
                    person.setMiddleName(resultSet.getString("middle_name"));
                    person.setLastName(resultSet.getString("last_name"));
                    persons.add(person);
                }
            }
        } catch (SQLException ex) {
            System.out.println(
                    "Could not find the patient: " + ex.getMessage());
        }
        return persons;
    }

    @Override
    public List<Personnel> findStaffByUsername(String username) {
        List<Personnel> staff = new ArrayList<>();
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants.FIND_PERSONNEL_BY_USERNAME_STATEMENT)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Personnel personnel = new Personnel();
                    personnel.setId(resultSet.getString("id"));
                    staff.add(personnel);
                }
            }
        } catch (SQLException ex) {
            System.out.println(
                    "Could not find the staff: " + ex.getMessage());
        }
        return staff;
    }

    @Override
    public List<MedicineStock> findStocksByMedicineName(String medicineName) {
        List<MedicineStock> stocks = new ArrayList<>();
        try (Connection connection = ConnectionHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     QueryConstants
                             .FIND_STOCK_BY_MEDICINE_NAME_STATEMENT)) {
            statement.setString(1, medicineName);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Medicine medicine = new Medicine();
                    medicine.setMedicineName(
                            resultSet.getString("medicine_name"));
                    medicine.setUnit(resultSet.getString("unit"));
                    MedicineStock stock = new MedicineStock();
                    stock.setId(resultSet.getString("id"));
                    stock.setBatchNumber(resultSet.getString("batch_number"));
                    stock.setMedicine(medicine);
                    stocks.add(stock);
                }
            }
        } catch (SQLException ex) {
            System.out.println(
                    "Could not find the medicine: " + ex.getMessage());
        }
        return stocks;
    }
}
