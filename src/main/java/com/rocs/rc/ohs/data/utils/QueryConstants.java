package com.rocs.rc.ohs.data.utils;

/**
 * Holds the SQL statements used by the data access objects.
 */
public final class QueryConstants {


    /**
     * Finds the ID of medicine listed by name.
     */
    public static final String FIND_MEDICINE_BY_NAME_STATEMENT =
            "SELECT id FROM medicine "
            + "WHERE LOWER(TRIM(medicine_name)) = LOWER(TRIM(?))";

    /**
     * Saves medicine that is not in list yet.
     */
    public static final String ADD_MEDICINE_STATEMENT =
            "INSERT INTO medicine (id, medicine_name, category, unit) "
            + "VALUES (?, ?, ?, ?)";

    /**
     * Saves stock medicine when staff adds an item to inventory.
     */
    public static final String ADD_MEDICINE_STOCK_STATEMENT =
            "INSERT INTO medicine_stock (id, medicine_id, personnel_id,"
            + "batch_number, quantity_received, expiration_date)"
            + "VALUES (?, ?, ?, ?, ?, ?)";

    /**
     * Finds the ID of medicine listed by name,
     * ignores capital letters and extra space.
     */
    public static final String FIND_MEDICINE_BY_NAME_STATEMENT =
            "SELECT id FROM medicine "
            + "WHERE LOWER(TRIM(medicine_name)) = LOWER(TRIM(?))";

    /**
     * Saves medicine that is not in medicine list yet.
     */
    public static final String ADD_MEDICINE_STATEMENT =
            "INSERT INTO medicine (id, medicine_name, category, unit) "
            + "VALUES (?, ?, ?, ?)";

    /**
     * Saves medicine stock when staff adds item to inventory.
     */
    public static final String ADD_MEDICINE_STOCK_STATEMENT =
            "INSERT INTO medicine_stock (id, medicine_id, personnel_id, "
            + "batch_number, quantity_received, expiration_date)"
            + "VALUES (?, ?, ?, ?, ?, ?)";

    /**
     * Query to search patient records across names, IDs, and numbers.
     */
    private QueryConstants() {
    }

    /**
     * Updates the Medical record of a patient (med conditions, allergies).
     */
    public static final String UPDATE_MEDICAL_RECORD_STATEMENT =
            "UPDATE medical_record "
                    + "SET medical_conditions = ?, allergies = ? "
                    + "WHERE id = ?";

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
     * Finds the persons with the given first and last name, so the clinic
     * staff can pick a patient by name.
     */
    public static final String FIND_PERSON_BY_NAME_STATEMENT =
            "SELECT id, first_name, middle_name, last_name FROM person "
                    + "WHERE first_name = ? "
                    + "AND last_name = ?";

    /**
     * Finds the personnel of the login account with the given username, so
     * the staff who logged in is the one who handles the consultation.
     */
    public static final String FIND_PERSONNEL_BY_USERNAME_STATEMENT =
            "SELECT pn.id FROM personnel pn "
                    + "JOIN login l ON l.person_id = pn.person_id "
                    + "WHERE l.username = ?";
    /**
     * Retrieves all medicine stock records.
     */
    public static final String SELECT_ALL_MEDICINE_STOCK =
            "SELECT m.medicine_name, mc.category_name, m.unit, "
                    + "ms.batch_number, "
                    + "fn_remaining_stock(ms.id) AS remaining_quantity, "
                    + "ms.expiration_date, ms.status "
                    + "FROM medicine_stock ms "
                    + "JOIN medicine m ON m.id = ms.medicine_id "
                    + "JOIN medicine_category mc "
                    + "ON mc.id = m.category_id "
                    + "ORDER BY m.medicine_name";

    /**
     * Searches medicine stocks by medicine name.
     */
    public static final String SEARCH_MEDICINE_STOCK =
            "SELECT m.medicine_name, mc.category_name, m.unit, "
                    + "ms.batch_number  , "
                    + "fn_remaining_stock(ms.id) AS remaining_quantity, "
                    + "ms.expiration_date, ms.status "
                    + "FROM medicine_stock ms "
                    + "JOIN medicine m ON m.id = ms.medicine_id "
                    + "JOIN medicine_category mc "
                    + "ON mc.id = m.category_id "
                    + "WHERE LOWER(m.medicine_name) LIKE LOWER(?) "
                    + "ORDER BY m.medicine_name";
    /**
     * Finds the stocks of the medicine with the given name, the one that
     * expires first come first, so the staff can prescribe it by name.
     */
    public static final String FIND_STOCK_BY_MEDICINE_NAME_STATEMENT =
            "SELECT ms.id, ms.batch_number, m.medicine_name, m.unit "
                    + "FROM medicine_stock ms "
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

    /**
     * Saves a referral when the clinic staff issues it to patient,
     * after a consultation or during pre-enrollment.
     */
    public static final String ADD_REFERRAL_STATEMENT =
            "INSERT INTO referral (id, patient_id, patient_first_name, "
                    + "patient_middle_name, patient_last_name, consultation_id, "
                    + "personnel_id, referred_to, reason_for) "
                    + "VALUES (?,?,?,?,?,?,?,?,?)";


    public static final String GET_REFERRALS_BY_PATIENT_NAME_STATEMENT =
            "SELECT id, patient_id, referred_to, reason_for "
                    + "FROM referral "
                    + "WHERE patient_first_name = ? "
                    + "AND COALESCE(patient_middle_name, ' ') LIKE ? "
                    + "AND patient_last_name = ?";


    /**
     * Retrieves the student with the given student number,
     * together with the name of the person.
     */
    public static final String GET_STUDENT_BY_STUDENT_NUMBER_STATEMENT =
            "SELECT s.id AS student_id, s.student_number, "
                    + "p.id AS person_id, p.first_name, p.middle_name, "
                    + "p.last_name FROM student s "
                    + "JOIN person p ON p.id = s.person_id "
                    + "WHERE s.student_number = ?";
    /**
     * Retrieves the ID of the latest consultation of a patient.
     */
    public static final String GET_CONSULTATION_BY_PATIENT_STATEMENT =
            "SELECT id FROM consultation WHERE patient_id = ? "
                    + "ORDER BY consultation_date DESC";

    /**
     * Query to search patient records across names, IDs, and numbers.
     */
    public static final String SEARCH_MEDICAL_RECORD =
            "SELECT p.id AS p_id, p.first_name, p.middle_name, "
                    + "p.last_name, mr.id AS mr_id, mr.medical_conditions, "
                    + "mr.allergies, c.id AS c_id, c.consultation_date, "
                    + "c.complaint, c.diagnosis, c.treatment "
                    + "FROM person p "
                    + "LEFT JOIN student s ON s.person_id = p.id "
                    + "LEFT JOIN personnel n ON n.person_id = p.id "
                    + "JOIN medical_record mr ON mr.patient_id = p.id "
                    + "LEFT JOIN consultation c ON c.id = mr.consultation_id "
                    + "WHERE LOWER(p.id) LIKE LOWER(?) "
                    + "OR LOWER(p.first_name) LIKE LOWER(?) "
                    + "OR LOWER(p.middle_name) LIKE LOWER(?) "
                    + "OR LOWER(p.last_name) LIKE LOWER(?) "
                    + "OR LOWER(s.student_number) LIKE LOWER(?) "
                    + "OR LOWER(n.employee_id) LIKE LOWER(?) "
                    + "ORDER BY p.last_name, p.first_name, "
                    + "c.consultation_date DESC";

    /**
     * Retrieves all medicine stock records.
     */
    public static final String SELECT_ALL_MEDICINE_STOCK =
            "SELECT m.medicine_name, mc.category_name, m.unit, "
                    + "ms.batch_number, "
                    + "fn_remaining_stock(ms.id) AS remaining_quantity, "
                    + "ms.expiration_date, ms.status "
                    + "FROM medicine_stock ms "
                    + "JOIN medicine m ON m.id = ms.medicine_id "
                    + "JOIN medicine_category mc "
                    + "ON mc.id = m.category_id "
                    + "ORDER BY m.medicine_name";

    /**
     * Searches medicine stocks by medicine name.
     */
    public static final String SEARCH_MEDICINE_STOCK =
            "SELECT m.medicine_name, mc.category_name, m.unit, "
                    + "ms.batch_number  , "
                    + "fn_remaining_stock(ms.id) AS remaining_quantity, "
                    + "ms.expiration_date, ms.status "
                    + "FROM medicine_stock ms "
                    + "JOIN medicine m ON m.id = ms.medicine_id "
                    + "JOIN medicine_category mc "
                    + "ON mc.id = m.category_id "
                    + "WHERE LOWER(m.medicine_name) LIKE LOWER(?) "
                    + "ORDER BY m.medicine_name";
}
