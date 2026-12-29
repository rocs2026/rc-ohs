package com.rocs.rc.ohs;

import com.rocs.rc.ohs.app.dto.MedicalRecordDTO;
import com.rocs.rc.ohs.app.facade.additem.AddItemFacade;
import com.rocs.rc.ohs.app.facade.additem.impl.AddItemFacadeImpl;
import com.rocs.rc.ohs.app.facade.consultation.ConsultationFacade;
import com.rocs.rc.ohs.app.facade.consultation.impl.ConsultationFacadeImpl;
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
import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.app.model.medicine.Medicine;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import com.rocs.rc.ohs.app.facade.additem.impl.AddItemFacadeImpl;
import com.rocs.rc.ohs.app.model.person.Person;
import com.rocs.rc.ohs.app.model.personnel.Personnel;
import com.rocs.rc.ohs.app.model.prescription.Prescription;
import com.rocs.rc.ohs.app.model.referral.Referral;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.rocs.rc.ohs.app.model.student.Student;
import com.rocs.rc.ohs.view.auth.LoginView;
import com.rocs.rc.ohs.view.util.MessageFormatter;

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

    private static AddItemFacade addItemFacade = new AddItemFacadeImpl();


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

        while (true) {
            System.out.println("Welcome to Clinic IS");
            System.out.println("--------------------------------------------------");
            System.out.println("MENU");
            System.out.println("[1] Login");
            System.out.println("[2] Forgot password");
            System.out.println("[x] Exit");
            System.out.println("--------------------------------------------------");

            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            String username;
            switch (choice) {
                case "1":
                    username = LoginView.login();
                    if (!username.isEmpty()) {
                        mainMenu(username);
                    }
                    break;
                case "2":
                    username = LoginView.forgotPassword();
                    if (!username.isEmpty()) {
                        mainMenu(username);
                    }
                    break;
                case "x":
                    System.out.println(MessageFormatter.formatMessage("Exiting system..."));
                    System.exit(0);
                    break;
                default:
                    System.out.println(MessageFormatter.formatErrorMessage("Invalid choice"));
                    break;
            }
        }
    }

    private static void mainMenu(String username) {
        System.out.println("--------------------------------------------------");
        System.out.println("[1] Medical Records");
        System.out.println("[2] Consultation");
        System.out.println("[3] Medicine Inventory");
        System.out.println("[4] Referral");
        System.out.println("[5] Add Item");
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
                addItemMenu(username);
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
     * Displays the Add Item menu.
     *
     * @param username The logged-in staff's username.
     */
    private static void addItemMenu(String username) {
        String choice = "";

        while (!"0".equals(choice)) {
            System.out.println("---------------------------------------------------");
            System.out.println("Add Item");
            System.out.println("[1] Add new item");
            System.out.println("[0] Previous menu");
            System.out.println("---------------------------------------------------");
            System.out.println("Choose");
            choice = sc.nextLine().trim();

            if ("1".equals(choice)) {
                addNewItem(username);
            } else if (!"0".equals(choice)) {
                System.out.println("Invalid choice");
            }
        }
        mainMenu(username);
    }

    /**
     * Collects details of adding a new item to save into inventory.
     *
     * @param username The username of logged-in staff.
     */

    private static void addNewItem(String username) {
       try {
           Personnel staff = loginFacade.findStaffByUsername(username);
           if (staff == null) {
               System.out.println("Staff not found.");
               return;
           }

           System.out.println("Medicine name: ");
           String name = sc.nextLine().trim();

           System.out.println("Unit (e.g. tablet, bottle): ");
           String unit = sc.nextLine().trim();

           System.out.println("Quantity: ");
           int quantity = Integer.parseInt(sc.nextLine().trim());

           System.out.println("Expiration date (yyyy-MM-dd): ");
           LocalDate expiration = LocalDate.parse(sc.nextLine().trim());

           Medicine medicine = new Medicine();
           medicine.setMedicineName(name);
           medicine.setUnit(unit);

           MedicineStock item = new MedicineStock();
           item.setMedicine(medicine);
           item.setPersonnel(staff);
           item.setQuantityReceived(quantity);
           item.setExpirationDate(expiration.atStartOfDay());

           if (addItemFacade.addItem(item) != null) {
               System.out.println("Item added successfully.");
           } else {
               System.out.println("Item was not added.");
           }
       } catch (NumberFormatException ex) {
           System.out.println("Quantity must be a whole number.");
       } catch (DateTimeParseException ex) {
           System.out.println("Date must be in yyyy-MM-dd format.");
       } catch (RuntimeException ex) {
           System.out.println("Something went wrong: " + ex.getMessage());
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
            System.out.println("[4] View Referrals");
            System.out.println("[0] Return to Main Menu");
            System.out.print("Choose: ");
            choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                case "2":
                case "3":
                    issueReferral(personnel, choice);
                    break;
                case "4":
                    viewReferrals();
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
     * Displays the referrals of a patient by name.
     */
    private static void viewReferrals() {

        System.out.print("First name: ");
        String firstName = sc.nextLine();
        System.out.print("Middle name (leave blank only if none): ");
        String middleName = sc.nextLine();
        System.out.print("Last name: ");
        String lastName = sc.nextLine();

        try {
            List<Referral> referrals = referralFacade.viewReferrals(
                    firstName, middleName, lastName);

            if (referrals.isEmpty()) {
                System.out.println("No referrals found.");
                return;
            }

            System.out.println("Referrals");

            for (Referral referral : referrals) {
                System.out.println("Reason: " + referral.getReasonFor());

                String referredTo = referral.getReferredTo();
                if (referredTo != null && !referredTo.isBlank()) {
                    System.out.println("Referred to: " + referredTo);
                }
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid input: " + ex.getMessage());
        } catch (RuntimeException ex) {
            System.out.println("Something went wrong: " + ex.getMessage());
        }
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
            System.out.println("[0] Exit");
            System.out.print("Choose: ");
            choice = sc.nextLine().trim();
            if ("1".equals(choice)) {
                recordConsultation(staff);
            }
        }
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
            System.out.println("[" + (i + 1) + "] "
                    + person.getFirstName() + " "
                    + person.getMiddleName() + " "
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
