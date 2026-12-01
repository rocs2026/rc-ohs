
package com.rocs.rc.ohs.data.utils;

/**
 * Holds the SQL statements used by the data access objects.
 */
public final class QueryConstants {

    /**
     * Prevents instantiation of this class.
     */
    private QueryConstants() {
    }

    /**
     * Updates the Medical record of a patient (med conditions,
     * allergies).
     */
    public static final String UPDATE_MEDICAL_RECORD_STATEMENT =
            "UPDATE medical_record "
                    + "SET medical_conditions = ?, allergies = ? "
                    + "WHERE id = ?";

    /**
     * Selects all medicine.
     */
    public static final String SELECT_ALL_MEDICINE =
            "SELECT medicine.id, medicine.medicine_name, "
                    + "medicine.unit, medicine.category_id, "
                    + "medicine_category.category_name "
                    + "FROM medicine "
                    + "LEFT JOIN medicine_category "
                    + "ON medicine.category_id = medicine_category.id "
                    + "ORDER BY medicine.medicine_name";

    /**
     * Selects medicine by ID.
     */
    public static final String SELECT_MEDICINE_BY_ID =
            "SELECT medicine.id, medicine.medicine_name, "
                    + "medicine.unit, medicine.category_id, "
                    + "medicine_category.category_name "
                    + "FROM medicine "
                    + "LEFT JOIN medicine_category "
                    + "ON medicine.category_id = medicine_category.id "
                    + "WHERE medicine.id = ?";

    /**
     * Searches medicine by name.
     */
    public static final String SEARCH_MEDICINE =
            "SELECT medicine.id, medicine.medicine_name, "
                    + "medicine.unit, medicine.category_id, "
                    + "medicine_category.category_name "
                    + "FROM medicine "
                    + "LEFT JOIN medicine_category "
                    + "ON medicine.category_id = medicine_category.id "
                    + "WHERE LOWER(medicine.medicine_name) LIKE LOWER(?) "
                    + "ORDER BY medicine.medicine_name";

    /**
     * Retrieves all medicine stocks and their remaining quantities
     * using Wyne's database function.
     */
    public static final String SELECT_ALL_MEDICINE_STOCK =
            "SELECT ms.id AS medicine_stock_id, m.id AS medicine_id, "
                    + "m.medicine_name, mc.category_name, m.unit, "
                    + "ms.batch_number, ms.quantity_received, "
                    + "fn_remaining_stock(ms.id) AS remaining_quantity, "
                    + "ms.expiration_date, ms.status "
                    + "FROM medicine_stock ms "
                    + "JOIN medicine m ON m.id = ms.medicine_id "
                    + "LEFT JOIN medicine_category mc "
                    + "ON mc.id = m.category_id "
                    + "ORDER BY m.medicine_name";

    /**
     * Searches medicine stocks by medicine name or category.
     */
    public static final String SEARCH_MEDICINE_STOCK =
            "SELECT ms.id AS medicine_stock_id, m.id AS medicine_id, "
                    + "m.medicine_name, mc.category_name, m.unit, "
                    + "ms.batch_number, ms.quantity_received, "
                    + "fn_remaining_stock(ms.id) AS remaining_quantity, "
                    + "ms.expiration_date, ms.status "
                    + "FROM medicine_stock ms "
                    + "JOIN medicine m ON m.id = ms.medicine_id "
                    + "LEFT JOIN medicine_category mc "
                    + "ON mc.id = m.category_id "
                    + "WHERE LOWER(m.medicine_name) LIKE LOWER(?) "
                    + "OR LOWER(mc.category_name) LIKE LOWER(?) "
                    + "ORDER BY m.medicine_name";
    /**
     * Retrieves the remaining quantity of a medicine stock.
     */
    public static final String SELECT_REMAINING_STOCK =
            "SELECT fn_remaining_stock(?) AS remaining_quantity FROM dual";

    /**
     * Saves a consultation when the clinic staff records a patient's
     * consultation with its diagnosis and treatment plan.
     */
    public static final String ADD_CONSULTATION_STATEMENT =
            "INSERT INTO consultation (id, patient_id, staff_id, "
                    + "record_type, consultation_date, complaint, "
                    + "diagnosis, treatment, action_taken, remarks) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    /**
     * Retrieves the saved consultations of a patient, latest first.
     */
    public static final String GET_CONSULTATIONS_BY_PATIENT_STATEMENT =
            "SELECT id, staff_id, record_type, consultation_date, "
                    + "complaint, diagnosis, treatment, action_taken, "
                    + "remarks FROM consultation WHERE patient_id = ? "
                    + "ORDER BY consultation_date DESC";

    /**
     * Saves a prescription under a consultation.
     */
    public static final String ADD_PRESCRIPTION_STATEMENT =
            "INSERT INTO prescription (id, consultation_id, "
                    + "medicine_stock_id, personnel_id, "
                    + "quantity_to_dispense, dose, frequency, "
                    + "instructions) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    /**
     * Retrieves the prescriptions of a consultation with the name and
     * unit of each medicine.
     */
    public static final String GET_PRESCRIPTIONS_BY_CONSULTATION_STATEMENT =
            "SELECT p.id, p.medicine_stock_id, p.personnel_id, "
                    + "p.quantity_to_dispense, p.dose, p.frequency, "
                    + "p.instructions, m.medicine_name, m.unit "
                    + "FROM prescription p "
                    + "JOIN medicine_stock ms ON ms.id = p.medicine_stock_id "
                    + "JOIN medicine m ON m.id = ms.medicine_id "
                    + "WHERE p.consultation_id = ? ORDER BY p.id";

    /**
     * Selects the login account that has the given username.
     */
    public static final String SELECT_LOGIN_BY_USERNAME =
            "select * from login where username = ?";

    /**
     * Updates the last login date of a login account.
     */
    public static final String UPDATE_LAST_LOGIN_DATE =
            "update login set last_login_date = ? where id = ?";

    /**
     * Updates the password of the login account that matches the
     * given username and the email of its personnel.
     */
    public static final String UPDATE_PASSWORD_BY_EMAIL_AND_USERNAME =
            "update login set password = ? "
                    + "where username = ? "
                    + "and person_id in (select pe.id from person pe "
                    + "join personnel p on p.person_id = pe.id "
                    + "where lower(pe.email) = lower(?))";
}
