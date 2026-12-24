package com.rocs.rc.ohs;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.facade.consultation.ConsultationFacade;
import com.rocs.rc.ohs.app.facade.consultation.impl.ConsultationFacadeImpl;
import com.rocs.rc.ohs.app.facade.filter.FilterFacade;
import com.rocs.rc.ohs.app.facade.filter.impl.FilterFacadeImpl;
import com.rocs.rc.ohs.app.facade.login.LoginFacade;
import com.rocs.rc.ohs.app.facade.login.impl.LoginFacadeImpl;
import com.rocs.rc.ohs.app.facade.medicalrecord.MedicalRecordFacade;
import com.rocs.rc.ohs.app.facade.medicalrecord.impl.MedicalRecordFacadeImpl;
import com.rocs.rc.ohs.app.facade.medicine.MedicineStockFacade;
import com.rocs.rc.ohs.app.facade.medicine.impl.MedicineStockFacadeImpl;
import com.rocs.rc.ohs.app.facade.person.PersonFacade;
import com.rocs.rc.ohs.app.facade.person.impl.PersonFacadeImpl;
import com.rocs.rc.ohs.app.facade.referral.ReferralFacade;
import com.rocs.rc.ohs.app.facade.referral.impl.ReferralFacadeImpl;
import com.rocs.rc.ohs.app.model.consultation.Consultation;
import com.rocs.rc.ohs.app.model.enums.recordtype.RecordType;
import com.rocs.rc.ohs.app.model.login.Login;
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.prescription.Prescription;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import com.rocs.rc.ohs.app.model.student.Student;
/**
 * The main entry point of the clinic application.
 */
public final class Main {

    private static Scanner sc = new Scanner(System.in);

    private static LoginFacade loginFacade = new LoginFacadeImpl();

    private static MedicalRecordFacade medicalRecordFacade = new MedicalRecordFacadeImpl();

    private static PersonFacade personFacade = new PersonFacadeImpl();

    private static ConsultationFacade facade = new ConsultationFacadeImpl();

    private static MedicineStockFacade medicineStockFacade = new MedicineStockFacadeImpl();

    private static ReferralFacade referralFacade = new ReferralFacadeImpl();

    private static FilterFacade filterFacade = new FilterFacadeImpl();


    /**
     * Prevents instantiation of this class.
     */
    private Main() {
    }

    /**
     * Runs the clinic application and logs in the user.
     *
     * @param args The command line arguments.
     */
    public static void main(String[] args) {

        System.out.println("Welcome to Clinic IS");
        System.out.println("--------------------------------------------------");
        System.out.println("MENU");
        System.out.println("[1] Login");
        System.out.println("[2] Forgot password");
        System.out.println("[x] Exit");
        System.out.println("--------------------------------------------------");

        while (true) {
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    login();
                    break;
                case "2":
                    forgotPassword();
                    break;
                case "x":
                    System.out.println("Exiting system...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice");
                    break;
            }
        }
    }

    private static void login() {

        System.out.print("USERNAME: ");
        String username = sc.nextLine();

        System.out.print("PASSWORD: ");
        String password = sc.nextLine();

        if (username.isEmpty()) {
            System.out.println("Please enter username ");
            return;
        }

        if (password.isEmpty()) {
            System.out.println("Please enter password");
            return;
        }

        Login login = loginFacade.login(username, password);

        if (login == null) {
            System.out.println("Invalid username");
            return;
        }

        if (!password.equals(login.getPassword())) {
            System.out.println("Invalid password");
            return;

        }

        System.out.println("Login successful");

        mainMenu(username);

    }

    private static void forgotPassword() {

        System.out.print("EMAIL: ");
        String email = sc.nextLine().trim();

        if (email.isEmpty()) {
            System.out.println("Please enter email");
            return;
        }

        System.out.print("USERNAME: ");
        String username = sc.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Please enter username");
            return;
        }

        System.out.print("NEW PASSWORD: ");
        String newPassword = sc.nextLine();
        if (newPassword.isEmpty()) {
            System.out.println("Please enter new password");
            return;
        }

        System.out.print("CONFIRM PASSWORD: ");
        String confirm = sc.nextLine();
        if (!newPassword.equals(confirm)) {
            System.out.println("Passwords do not match");
            return;
        }

        if (loginFacade.forgotPassword(email, username, newPassword)) {
            System.out.println("Password updated successfully");
        } else {
            System.out.println("Email and username do not match any account");
        }
    }

    private static void mainMenu(String username) {
        System.out.println("--------------------------------------------------");
        System.out.println("[1] Medical Records");
        System.out.println("[2] Consultation");
        System.out.println("[3] Medicine Inventory");
        System.out.println("[4] Referral");
        System.out.println("[5] Search Filter");
        System.out.println("[x] Logout");
        System.out.println("--------------------------------------------------");
        System.out.print("Choose: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1":
                medicalRecordsMenu(username);
                break;
            case "2":
                consult(username);
                break;
            case "3":
                medicineInventoryMenu(username);
                break;
            case "4":
                referral(username);
                break;
            case "5":
                searchFilterMenu(username);
                break;
            case "x":
                main(new String[]{});
                break;
            default:
                System.out.println("Invalid choice");
                break;
        }
    }

    /**
     * Displays the referral menu.
     * @param username The staff's username.
     */
    private static void referral(String username) {
        Personnel personnel;
        try {
            personnel = loginFacade.findStaffByUsername(username);
        } catch (IllegalArgumentException ex) {
            System.out.println("Cannot start");
            return;
        }
        if (personnel == null) {
            System.out.println("Staff not found.");
            return;
        }

        String choice = "";
        while (!"0".equals(choice)) {
            System.out.println("---------------------------------------------------");
            System.out.println("[1] Issue referral using student number");
            System.out.println("[2] Issue referral using name");
            System.out.println("[3] Pre-enrollment");
            System.out.println("[0] Return to Main Menu");
            System.out.print("Choose: ");
            choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                case "2":
                case "3":
                    issueReferral(personnel, choice);
                    break;
                case "0":
                    break;
                default:
                    System.out.println("Invalid Choice.");
                    break;
            }
        }
        mainMenu(username);
    }

    /**
     * Issues a referral based on the selected option.
     *
     * @param personnel The staff issuing the referral.
     * @param choice The selected referral option.
     */
    private static void issueReferral(Personnel personnel, String choice) {
        try {
            Person patient = null;
            String referredTo = null;

            switch (choice) {
                case "1":
                    patient = findPatientByStudentNumber();
                    break;
                case "2":
                    patient = findPatientByName();
                    break;
                default:
                    patient = preEnrollee();
                    break;
            }
            if (patient == null) {
                return;
            }
            if (!"3".equals(choice)) {
                System.out.print("Referred to (press enter to skip): ");
                referredTo = sc.nextLine();
            }
            System.out.print("Reason for referral: ");
            String reasonFor = sc.nextLine();

            referralFacade.issueReferral(personnel, patient, referredTo, reasonFor);
            System.out.println("Referral issued successfully.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Cannot issue referral.");
        }
    }

    /**
     * Finds student using the student number and displays
     * the student's information.
     *
     * @return The {@link Person} associated with the student, null if not found.
     */
    private static Person findPatientByStudentNumber() {

        System.out.print("\nStudent number: ");
        Student student = referralFacade.findStudentByStudentNumber(sc.nextLine());
        if (student == null) {
            System.out.println("Student number not found.");
            return null;
        }
        Person patient = student.getPerson();
        String name = patient.getLastName() + ", " + patient.getFirstName();
        if (patient.getMiddleName() != null) {
            name = name + " " + patient.getMiddleName();
        }

        System.out.println("Student number: " + student.getStudentNumber());
        System.out.println("Name: " + name);
        return patient;
    }

    /**
     * Finds the firstname, middlename, and lastname.
     *
     * @return The match {@link Person}, null if not found.
     */
    private static Person findPatientByName() {

        System.out.print("\nFirst name: ");
        String firstName = sc.nextLine();
        System.out.print("Middle name (press enter to skip): ");
        String middleName = sc.nextLine();
        System.out.print("Last name: ");
        String lastName = sc.nextLine();

        List<Person> patients = personFacade.findPatientsByName(
                firstName, middleName, lastName);
        if (patients.isEmpty()) {
            System.out.println("No record found.");
            return null;
        }
        if (patients.size() > 1) {
            return choosePatient(patients);
        }
        return patients.get(0);
    }

    /**
     * Collects the personal information of a pre-enrollee for issuing a referral.
     *
     * @return The {@link Person} containing the pre-enrollee's information.
     */
    private static Person preEnrollee() {

        Person patient = new Person();
        System.out.print("\nFirst name: ");
        patient.setFirstName(sc.nextLine());
        System.out.print("Middle name (press enter to skip): ");
        patient.setMiddleName(sc.nextLine());
        System.out.print("Last name: ");
        patient.setLastName(sc.nextLine());
        return patient;
    }
    /**
     * Displays the medicine inventory options.
     *
     * @param username The username of the logged-in staff.
     */
    private static void medicineInventoryMenu(String username) {
        String choice = "";

        while (!"0".equals(choice)) {
            System.out.println("--------------------------------------------------");
            System.out.println("Medicine Inventory");
            System.out.println("[1] View all medicine");
            System.out.println("[2] Search medicine");
            System.out.println("[0] Previous Menu");
            System.out.println("--------------------------------------------------");
            System.out.print("Choose: ");
            choice = sc.nextLine().trim();

            try {
                if ("1".equals(choice)) {
                    printStocks(medicineStockFacade.getAllStock());
                } else if ("2".equals(choice)) {
                    searchStock();
                } else if (!"0".equals(choice)) {
                    System.out.println("Invalid choice");
                }
            } catch (RuntimeException ex) {
                System.out.println("Something went wrong: " + ex.getMessage());
            }
        }

        mainMenu(username);
    }

    /**
     * Searches the medicine stock by medicine name.
     */
    private static void searchStock() {
        System.out.print("Medicine name or keyword: ");
        String keyword = sc.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println("Please enter a medicine name or keyword");
            return;
        }
        printStocks(medicineStockFacade.searchStock(keyword));
    }

    /**
     * Prints the medicine stock records.
     *
     * @param stocks The medicine stock records to print.
     */
    private static void printStocks(List<MedicineStock> stocks) {
        if (stocks.isEmpty()) {
            System.out.println("No medicine records are available.");
            return;
        }

        DateTimeFormatter dateFormat =
                DateTimeFormatter.ofPattern("yyyy-MM-dd");

        System.out.println("MEDICINE | CATEGORY | BATCH | UNIT | QUANTITY"
                + " | EXPIRES | EXPIRY STATUS | STOCK LEVEL");

        for (MedicineStock s : stocks) {
            int quantity = s.getQuantityReceived();

            String category = s.getMedicine().getCategory() == null
                    ? "-" : s.getMedicine().getCategory().getCategoryName();
            String expires = s.getExpirationDate() == null
                    ? "-" : s.getExpirationDate().format(dateFormat);

            System.out.println(s.getMedicine().getMedicineName()
                    + " | " + category
                    + " | " + s.getBatchNumber()
                    + " | " + s.getMedicine().getUnit()
                    + " | " + quantity
                    + " | " + expires
                    + " | " + medicineStockFacade.getExpiryStatus(s.getExpirationDate())
                    + " | " + medicineStockFacade.getStockLevel(quantity));
        }

        System.out.println(stocks.size() + " records found.");
    }

    /**
     * Displays the record filters. The selected filters are kept
     * until they are changed, cleared, or the staff leaves this menu.
     *
     * @param username The username of the logged-in staff.
     */
    private static void searchFilterMenu(String username) {
        try {
            loginFacade.findStaffByUsername(username);
        } catch (IllegalArgumentException ex) {
            System.out.println("Access denied: " + ex.getMessage());
            mainMenu(username);
            return;
        }

        String[] filters = {"", "", "", ""};
        showFilteredRecords(filters);

        String choice = "";
        while (!"0".equals(choice)) {
            System.out.println("--------------------------------------------------");
            System.out.println("Search Filter");
            System.out.println("[1] Filter by name");
            System.out.println("[2] Filter by student number");
            System.out.println("[3] Filter by medical condition");
            System.out.println("[4] Filter by allergy");
            System.out.println("[5] Filter by multiple criteria");
            System.out.println("[6] Clear all filters");
            System.out.println("[0] Previous Menu");
            System.out.println("--------------------------------------------------");
            choice = ask("Choose").trim();

            switch (choice) {
                case "1":
                    setFilter(filters, 0, "Patient name", "\\p{L}[\\p{L} .,'-]*");
                    break;
                case "2":
                    setFilter(filters, 1, "Student number", "(?=.*\\d)[A-Za-z0-9-]+");
                    break;
                case "3":
                    setFilter(filters, 2, "Medical condition", "\\p{L}[\\p{L}\\p{N} .,'()-]*");
                    break;
                case "4":
                    setFilter(filters, 3, "Allergy", "\\p{L}[\\p{L}\\p{N} .,'()-]*");
                    break;
                case "5":
                    applyFilters(filters);
                    break;
                case "6":
                    Arrays.fill(filters, "");
                    System.out.println("Filters cleared.");
                    showFilteredRecords(filters);
                    break;
                case "0":
                    break;
                default:
                    System.out.println("Invalid choice");
                    break;
            }
        }

        mainMenu(username);
    }

    /**
     * Lets the staff choose which criteria to filter by, then applies
     * them together. Nothing is applied if any input is invalid.
     *
     * @param filters Name, student number, condition and allergy.
     */
    private static void applyFilters(String[] filters) {
        String[] labels = {"Patient name", "Student number",
                "Medical condition", "Allergy"};
        String text = "\\p{L}[\\p{L}\\p{N} .,'()-]*";
        String[] patterns = {"\\p{L}[\\p{L} .,'-]*",
                "(?=.*\\d)[A-Za-z0-9-]+", text, text};

        System.out.println("[1] Name  [2] Student number"
                + "  [3] Medical condition  [4] Allergy");
        String choices = ask("Select filters (example: 1,4)").trim();
        if (!choices.matches("[1-4](\\s*[, ]\\s*[1-4])*")) {
            System.out.println("Invalid selection. Filter not applied.");
            return;
        }

        String[] selected = filters.clone();
        for (int i = 0; i < labels.length; i++) {
            if (!choices.contains(String.valueOf(i + 1))) {
                continue;
            }
            String value = ask(labels[i]).trim().replaceAll("\\s+", " ");
            if (!value.matches(patterns[i])) {
                System.out.println("Invalid " + labels[i].toLowerCase()
                        + ". Filter not applied.");
                return;
            }
            selected[i] = value.replaceAll(" ?, ?", ", ");
        }

        System.arraycopy(selected, 0, filters, 0, filters.length);
        showFilteredRecords(filters);
    }

    /**
     * Reads a filter value and applies it only if it is valid.
     *
     * @param filters The selected filters.
     * @param index The position of the filter to set.
     * @param label The name of the filter.
     * @param pattern The pattern that a valid value matches.
     */
    private static void setFilter(String[] filters, int index, String label,
                                  String pattern) {
        String value = ask(label).trim().replaceAll("\\s+", " ");

        if (!value.matches(pattern)) {
            System.out.println("Invalid " + label.toLowerCase()
                    + ". Filter not applied.");
            return;
        }
        filters[index] = value.replaceAll(" ?, ?", ", ");
        showFilteredRecords(filters);
    }

    /**
     * Prints the records that satisfy all the selected filters.
     *
     * @param filters Name, student number, condition and allergy.
     */
    private static void showFilteredRecords(String[] filters) {
        try {
            List<MedicalRecord> records = new ArrayList<>(
                    filterFacade.filterMedicalRecords(
                            filters[0], filters[2], filters[3]));

            if (!filters[1].isEmpty()) {
                Set<String> ids = new HashSet<>();
                for (MedicalRecord record
                        : filterFacade.findByStudentNumber(filters[1])) {
                    ids.add(record.getId());
                }
                records.removeIf(record -> !ids.contains(record.getId()));
            }
            printRecords(records);
        } catch (RuntimeException ex) {
            System.out.println("Something went wrong: " + ex.getMessage());
        }
    }

    /**
     * Prints each record with its consultations.
     *
     * @param records The medical records to print.
     */
    private static void printRecords(List<MedicalRecord> records) {
        if (records.isEmpty()) {
            System.out.println("No matching records found.");
            return;
        }

        for (MedicalRecord record : records) {
            Person patient = record.getPatient();
            String middleName = patient.getMiddleName() == null
                    ? "" : patient.getMiddleName() + " ";

            System.out.println("Patient: " + patient.getFirstName() + " "
                    + middleName + patient.getLastName()
                    + " | Student number: "
                    + orNone(filterFacade.findStudentNumber(patient.getId()))
                    + " | Medical Condition: "
                    + orNone(record.getMedicalConditions())
                    + " | Allergy: " + orNone(record.getAllergies()));
            printConsultations(patient.getId());
        }
    }

    /**
     * Prints the consultation history of a patient.
     *
     * @param patientId The person ID of the patient.
     */
    private static void printConsultations(String patientId) {
        for (Consultation consultation
                : filterFacade.findConsultationsByPatientId(patientId)) {
            String date = consultation.getConsultationDate() == null
                    ? "unknown date"
                    : consultation.getConsultationDate().toLocalDate()
                    .toString();

            System.out.println("    Consultation on " + date + ": "
                    + orNone(consultation.getComplaint()) + ", "
                    + orNone(consultation.getDiagnosis()));
        }
    }

    /**
     * Replaces a missing value with "None".
     *
     * @param value The text to check.
     * @return The text, or "None" if it is missing.
     */
    private static String orNone(String value) {
        return value == null || value.trim().isEmpty() ? "None" : value;
    }

    /**
     * Prompts for one line of input.
     *
     * @param label The prompt to show.
     * @return The line entered.
     */
    private static String ask(String label) {
        System.out.print(label + ": ");
        return sc.nextLine();
    }

    private static void medicalRecordsMenu(String username) {
        System.out.println("--------------------------------------------------");
        System.out.println("[1] Update Medical Records");
        System.out.println("[2] Search Medical Records");
        System.out.println("[0] Previous Menu");
        System.out.println("[x] Logout");
        System.out.println("--------------------------------------------------");
        System.out.print("Choose: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1":
                updateMedicalRecord();
                break;
            case "2":
                search();
                break;
            case "0":
                mainMenu(username);
                break;
            case "x":
                main(new String[]{});
                break;
            default:
                System.out.println("Invalid choice");
                break;
        }
    }

    private static void updateMedicalRecord() {

        System.out.print("MEDICAL RECORD ID: ");
        String id = sc.nextLine();
        if (id.isBlank()) {
            System.out.println("Please enter medical record id");
            return;
        }

        System.out.print("MEDICAL CONDITION: ");
        String medicalConditions = sc.nextLine();

        System.out.print("ALLERGIES: ");
        String allergies = sc.nextLine();

        System.out.print("Save changes? (Yes/No): ");
        String choice = sc.nextLine();
        if (!choice.equalsIgnoreCase("Yes")) {
            System.out.println("Changes discarded. ");
            return;
        }

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setId(id);
        medicalRecord.setMedicalConditions(medicalConditions);
        medicalRecord.setAllergies(allergies);

        if (medicalRecordFacade.updateMedicalRecord(medicalRecord)) {
            System.out.println("Medical record updated.");
        } else {
            System.out.println("No medical record found. ");
        }

    }

    private static void consult(String username) {

        Personnel staff;
        try {
            staff = loginFacade.findStaffByUsername(username);
        } catch (IllegalArgumentException ex) {
            System.out.println("Cannot start: " + ex.getMessage());
            return;
        }

        String choice = "";
        while (!"0".equals(choice)) {
            System.out.println("[1] Record a consultation");
            System.out.println("[0] Previous Menu");
            System.out.print("Choose: ");
            choice = sc.nextLine().trim();
            if ("1".equals(choice)) {
                recordConsultation(staff);
            } else if (!"0".equals(choice)) {
                System.out.println("Invalid choice");
            }
        }

        mainMenu(username);
    }

    private static void recordConsultation(Personnel staff) {

        List<Prescription> prescriptions = new ArrayList<>();
        try {

            System.out.print("\nFirst name: ");
            String firstName = sc.nextLine();

            System.out.print("Middle name (press Enter to skip): ");
            String middleName = sc.nextLine();

            System.out.print("Last name: ");
            String lastName = sc.nextLine();

            List<Person> patients = personFacade.findPatientsByName(
                    firstName, middleName, lastName);
            if (patients.isEmpty()) {
                System.out.println("No patient has that name.");
                return;
            }

            Person patient = patients.get(0);
            if (patients.size() > 1) {
                patient = choosePatient(patients);
            }

            RecordType recordType = readRecordType();

            System.out.print("Press Enter to use the current date and time.");
            sc.nextLine();
            LocalDateTime date = LocalDateTime.now();
            System.out.println("Date: " + date);

            System.out.print("Diagnosis: ");
            String diagnosis = sc.nextLine();

            System.out.print("Treatment plan: ");
            String treatment = sc.nextLine();

            System.out.print("\nAdd a prescription? (y/n): ");
            String answer = sc.nextLine();
            while ("y".equalsIgnoreCase(answer)) {
                System.out.print("Medicine name: ");
                String medicineName = sc.nextLine();
                MedicineStock stock = facade.findMedicineStockByName(medicineName);
                System.out.print("Dose: ");
                String dose = sc.nextLine();
                System.out.print("Frequency: ");
                String frequency = sc.nextLine();
                System.out.print("Quantity to dispense: ");
                int quantity = Integer.parseInt(sc.nextLine());

                Prescription prescription = new Prescription();
                prescription.setMedicineStock(stock);
                prescription.setDose(dose);
                prescription.setFrequency(frequency);
                prescription.setQuantityToDispense(quantity);
                prescriptions.add(prescription);

                System.out.print("\nAdd a prescription? (y/n): ");
                answer = sc.nextLine();
            }

            Consultation consultation = new Consultation();
            consultation.setPatient(patient);
            consultation.setStaff(staff);
            consultation.setRecordType(recordType);
            consultation.setConsultationDate(date);
            consultation.setDiagnosis(diagnosis);
            consultation.setTreatment(treatment);

            // TO-DO: Fix this to pass the consultation object including prescriptions
            Consultation saved = facade.saveConsultation(staff, patient,
                    recordType, date, diagnosis, treatment, prescriptions);

            if (saved == null) {
                System.out.println("Could not save the consultation.");
            } else {
                System.out.println("Consultation saved.");
            }

        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid input: " + ex.getMessage());
        }
    }

    private static Person choosePatient(List<Person> patients)
            throws IllegalArgumentException {
        System.out.println("More than one patient has that name:");

        for (int i = 0; i < patients.size(); i++) {
            Person person = patients.get(i);
            String middleName = person.getMiddleName() == null
                    ? "" : person.getMiddleName() + " ";
            System.out.println("[" + (i + 1) + "] "
                    + person.getFirstName() + " "
                    + middleName
                    + person.getLastName()
                    + " (ID: " + person.getId() + ")");
        }

        System.out.print("Choose patient: ");
        int number = Integer.parseInt(sc.nextLine().trim());
        if (number < 1 || number > patients.size()) {
            throw new IllegalArgumentException(
                    "Choose a number from the list.");
        }
        return patients.get(number - 1);
    }

    private static RecordType readRecordType()
            throws IllegalArgumentException {

        System.out.print("Record type ([1] = Check-up, [2] = Follow-up): ");
        String choice = sc.nextLine().trim();

        if ("1".equals(choice)) {
            return RecordType.CHECK_UP;
        }
        if ("2".equals(choice)) {
            return RecordType.FOLLOW_UP;
        }
        throw new IllegalArgumentException("Record type must be 1 (Check-up) or 2 (Follow-up).");
    }

    /**
     * Searches for a patient's medical record using their name or ID.
     *
     */
    public static void search() {

        System.out.print("Enter patient name or ID: ");
        String keyword = sc.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println("Please enter a search keyword.");
            return;
        }

        List<MedicalRecordDTO> records = medicalRecordFacade.search(keyword);

        if (records.isEmpty()) {
            System.out.println("No patient records found.");
            return;
        }

        System.out.println("Patient Medical Record");

        for (MedicalRecordDTO record : records) {
            System.out.println("Name: " + record.getFirstName()
                    + " " + (record.getMiddleName() == null
                    ? " " : record.getMiddleName() + " ")
                    + record.getLastName());

            System.out.println("Medical Conditions: "
                    + record.getMedicalConditions());

            System.out.println("Allergies: " + record.getAllergies());

            if (record.getConsultationDate() != null) {
                System.out.println("Consultation Date: "
                        + record.getConsultationDate());
                System.out.println("Complaint: " + record.getComplaint());
                System.out.println("Diagnosis: " + record.getDiagnosis());
                System.out.println("Treatment: " + record.getTreatment());
            }
        }
    }

}
