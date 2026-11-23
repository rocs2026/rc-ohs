package com.rocs.rc.ohs.data.dao.consultation;

import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.prescription.Prescription;

import java.util.List;

/**
 * Defines the data access operations for consultations and their
 * prescriptions.
 */
public interface ConsultationDao {

    /**
     * Saves a new consultation.
     *
     * @param consultation The consultation to save. Its ID must be set.
     * @return The saved {@link Consultation}.
     */
    Consultation add(Consultation consultation);

    /**
     * Saves a new prescription of a consultation.
     *
     * @param prescription The prescription to save. Its ID must be set.
     * @return The saved {@link Prescription}.
     */
    Prescription addPrescription(Prescription prescription);

    /**
     * Finds the persons with the given first and last name, so the staff
     * can pick the patient of a consultation by name.
     *
     * @param firstName The first name of the patient.
     * @param lastName The last name of the patient.
     * @return A list of the persons with that name.
     */
    List<Person> findPatientsByName(String firstName, String lastName);

    /**
     * Finds the personnel of the login account with the given username.
     *
     * @param username The username of the account that logged in.
     * @return A list with the personnel of the account.
     */
    List<Personnel> findStaffByUsername(String username);

    /**
     * Finds the stocks of the medicine with the given name, the one that
     * expires first coming first, so it can be prescribed by name.
     *
     * @param medicineName The name of the medicine.
     * @return A list of the stocks of the medicine.
     */
    List<MedicineStock> findStocksByMedicineName(String medicineName);
}
