package com.rocs.rc.ohs;

import com.rocs.rc.ohs.app.facade.login.LoginFacade;
import com.rocs.rc.ohs.app.facade.login.impl.LoginFacadeImpl;
import com.rocs.rc.ohs.app.facade.medicine.MedicineStockFacade;
import com.rocs.rc.ohs.app.facade.medicine.impl.MedicineStockFacadeImpl;
//import com.rocs.rc.ohs.app.facade.medicalrecord.MedicalRecordFacade;
//import com.rocs.rc.ohs.app.facade.medicalrecord.impl.MedicalRecordFacadeImpl;
import com.rocs.rc.ohs.app.model.login.Login;
import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
//import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;
import com.rocs.rc.ohs.config.AppConfig;

// import com.rocs.rc.ohs.app.facade.consultation.ConsultationFacade;
// import com.rocs.rc.ohs.app.facade.consultation.impl.ConsultationFacadeImpl;
// import com.rocs.rc.ohs.app.model.consultation.Consultation;
// import com.rocs.rc.ohs.app.model.enums.recordtype.RecordType;
// import com.rocs.rc.ohs.app.model.person.Person;
// import com.rocs.rc.ohs.app.model.personnel.Personnel;
// import com.rocs.rc.ohs.app.model.prescription.Prescription;
 import java.time.LocalDateTime;
// import java.time.format.DateTimeParseException;
// import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * The main entry point of the clinic application.
 */
public final class ClinicApp {

    /** The default low stock threshold. */
    private static final int DEFAULT_LOW_STOCK_THRESHOLD = 10;

    /** The remaining quantity at or below which stock is low. */
    private static final int LOW_STOCK_THRESHOLD = loadLowStockThreshold();

    /**
     * Prevents instantiation of this class.
     */
    private ClinicApp() {
    }

    /**
     * Runs the clinic application and logs in the user.
     *
     * @param args The command line arguments.
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        LoginFacade loginFacade = new LoginFacadeImpl();

        System.out.println("Welcome to Clinic IS");
        System.out.println("[1] Login");
//        System.out.println("[2] Forgot password");
//        System.out.println("[3] Update medical record:");
        System.out.print("Choose: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1":
                login(sc, loginFacade);
                break;
//            case "2":
//                forgotPassword(sc, loginFacade);
//                break;
//            case "3":
//                updateMedicalRecord(sc, new MedicalRecordFacadeImpl());
//                break;
            default:
                System.out.println("Invalid choice");
                break;
        }
    }

    /**
     * Logs in the user.
     *
     * @param sc     The scanner used to read input.
     * @param loginFacade The facade used for login operations.
     */
    private static void login(Scanner sc, LoginFacade loginFacade) {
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

        // consultationMenu(sc);
        medicineStockMenu(sc);
    }

    /**
     * Reads the low stock threshold from application.properties.
     *
     * @return the configured threshold, or the default if unavailable.
     */
    private static int loadLowStockThreshold() {
        try {
            return Integer.parseInt(AppConfig.getProperty(
                    "medicine.stock.low.threshold").trim());
        } catch (NullPointerException | NumberFormatException ex) {
            return DEFAULT_LOW_STOCK_THRESHOLD;
        }
    }

    /**
     * Displays the medicine stock options.
     *
     * @param sc Scanner for selecting a menu option.
     */
    private static void medicineStockMenu(Scanner sc) {
        MedicineStockFacade facade = new MedicineStockFacadeImpl();
        String choice = "";

        while (!"0".equals(choice)) {
            System.out.println();
            System.out.println("Medicine Stock");
            System.out.println("1. View all medicine stock");
            System.out.println("2. Search medicine");
            System.out.println("0. Back");
            choice = readInput(sc, "Choose").trim();

            try {
                if ("1".equals(choice)) {
                    printStocks(facade.getAllStock(), facade);
                } else if ("2".equals(choice)) {
                    searchStock(sc, facade);
                } else if (!"0".equals(choice)) {
                    System.out.println("Invalid choice");
                }
            } catch (RuntimeException ex) {
                System.out.println("Something went wrong: "
                        + ex.getMessage());
            }
        }
    }

    /**
     * Searches the medicine stock by medicine name or category.
     *
     * @param sc Scanner for entering the medicine name.
     * @param facade The facade used for medicine stock operations.
     */
    private static void searchStock(Scanner sc, MedicineStockFacade facade) {
        String keyword = readInput(sc, "Medicine name").trim();
        if (keyword.isEmpty()) {
            System.out.println("Please enter a medicine name");
            return;
        }
        printStocks(facade.searchStock(keyword), facade);
    }

    /**
     * Determines the stock level based on the remaining quantity.
     *
     * @param remaining The remaining quantity.
     * @return OUT OF STOCK, LOW STOCK, or AVAILABLE.
     */
    private static String getStockLevel(int remaining) {
        if (remaining <= 0) {
            return "OUT OF STOCK";
        } else if (remaining <= LOW_STOCK_THRESHOLD) {
            return "LOW STOCK";
        } else {
            return "ENOUGH";
        }
    }
    /**
     * Determines the expiration status based on the medicine's expiration date.
     *
     * @param expirationDate The expiration date of the medicine stock.
     * @return EXPIRED, EXPIRING SOON, NOT EXPIRED, or NO EXPIRY.
     */
    private static String getExpiryStatus(LocalDateTime expirationDate) {
        if (expirationDate == null) {
            return "NO EXPIRY";
        }

        LocalDate today = LocalDate.now();
        long daysUntilExpiration = ChronoUnit.DAYS.between(today, expirationDate);

        if (daysUntilExpiration < 0) {
            return "EXPIRED";
        } else if (daysUntilExpiration <= 30) {
            return "EXPIRING SOON";
        } else {
            return "NOT EXPIRED";
        }
    }
    /**
     * Prints the medicine stock records with remaining stock greater than zero.
     *
     * @param stocks The medicine stock records to print.
     * @param facade The facade used to get the remaining quantity.
     */
    private static void printStocks(List<MedicineStock> stocks,
                                    MedicineStockFacade facade) {
        if (stocks.isEmpty()) {
            System.out.println("No medicine stock found.");
            return;
        }

        DateTimeFormatter dateFormat =
                DateTimeFormatter.ofPattern("yyyy-MM-dd");

        System.out.println("MEDICINE | CATEGORY | BATCH | UNIT | REMAINING"
                + " | EXPIRES | EXPIRY STATUS | STATUS");

        int displayedCount = 0;
        for (MedicineStock s : stocks) {
            int remaining = s.getQuantityReceived();
            if (remaining <= 0) {
                continue;
            }
            displayedCount++;

            String category = s.getMedicine().getCategory() == null
                    ? "-" : s.getMedicine().getCategory().getCategoryName();
            String expires = s.getExpirationDate() == null
                    ? "-" : s.getExpirationDate().format(dateFormat);

            System.out.println(s.getMedicine().getMedicineName()
                    + " | " + category
                    + " | " + s.getBatchNumber()
                    + " | " + s.getMedicine().getUnit()
                    + " | " + remaining
                    + " | " + expires
                    + " | " + getExpiryStatus(s.getExpirationDate())
                    + " | " + getStockLevel(remaining));
        }

        if (displayedCount == 0) {
            System.out.println("No available medicine stock found.");
        } else {
            System.out.println(displayedCount + " records found.");
        }
    }
    /**
     * Prints a label and reads one line of input.
     *
     * @param sc Scanner that receives user input.
     * @param label Text displayed before the input prompt.
     * @return The line entered by the user.
     */
    private static String readInput(Scanner sc, String label) {
        System.out.print(label + ": ");
        return sc.nextLine();
    }

//
//    /**
//     * User input and updates med record if confirmed.
//     *
//     * @param scanner input scanner.
//     *
//     * @param medicalRecordFacade facade for updating records.
//     */
//    private static void updateMedicalRecord(
//            Scanner scanner, MedicalRecordFacade medicalRecordFacade) {
//
//        System.out.print("MEDICAL RECORD ID: ");
//        String id = scanner.nextLine();
//        if (id.isBlank()) {
//            System.out.println("Please enter medical record id");
//            return;
//        }
//
//
//        System.out.print("MEDICAL CONDITION: ");
//        String medicalConditions = scanner.nextLine();
//        System.out.print("ALLERGIES: ");
//        String allergies = scanner.nextLine();
//
//        System.out.print("Save changes? (Yes/No): ");
//        String choice = scanner.nextLine();
//        if (!choice.equalsIgnoreCase("Yes")) {
//            System.out.println("Changes discarded. ");
//            return;
//        }
//
//        MedicalRecord medicalRecord = new MedicalRecord();
//        medicalRecord.setId(id);
//        medicalRecord.setMedicalConditions(medicalConditions);
//        medicalRecord.setAllergies(allergies);
//
//        if (medicalRecordFacade.updateMedicalRecord(medicalRecord)) {
//            System.out.println("Medical record updated.");
//        } else {
//            System.out.println("No medical record found. ");
//        }
//
//    }

    // /**
    //  * Resets a forgotten password after
    //  * verifying the email and username.
    //  *
    //  * @param sc The scanner used to read input.
    //  * @param loginFacade The facade used for login operations.
    //  */
    // private static void forgotPassword(Scanner sc,
    //                                    LoginFacade loginFacade) {
    //     System.out.print("EMAIL: ");
    //     String email = sc.nextLine().trim();
    //     if (email.isEmpty()) {
    //         System.out.println("Please enter email");
    //         return;
    //     }
    //
    //     System.out.print("USERNAME: ");
    //     String username = sc.nextLine().trim();
    //     if (username.isEmpty()) {
    //         System.out.println("Please enter username");
    //         return;
    //     }
    //
    //     System.out.print("NEW PASSWORD: ");
    //     String newPassword = sc.nextLine();
    //     if (newPassword.isEmpty()) {
    //         System.out.println("Please enter new password");
    //         return;
    //     }
    //
    //     System.out.print("CONFIRM PASSWORD: ");
    //     String confirm = sc.nextLine();
    //     if (!newPassword.equals(confirm)) {
    //         System.out.println("Passwords do not match");
    //         return;
    //     }
    //
    //     if (loginFacade.forgotPassword(email, username, newPassword)) {
    //         System.out.println("Password updated successfully");
    //     } else {
    //       System.out.println("Email and username do not match any account");
    //     }
    // }

//    private static void consultationMenu(Scanner sc,
//                                         LoginFacade loginFacade, String username) {
//        Personnel staff;
//        try {
//            staff = loginFacade.findStaffByUsername(username);
//        } catch (IllegalArgumentException ex) {
//            System.out.println("Cannot start: " + ex.getMessage());
//            return;
//        }
//
//        PersonFacade personFacade = new PersonFacadeImpl();
//        ConsultationFacade facade = new ConsultationFacadeImpl();
//        String choice = "";
//        while (!"0".equals(choice)) {
//            System.out.println("[1] Record a consultation");
//            System.out.println("[0] Exit");
//            System.out.print("Choose: ");
//            choice = sc.nextLine().trim();
//            if ("1".equals(choice)) {
//                recordConsultation(sc, staff, personFacade, facade);
//            }
//        }
//    }
//
//    private static void recordConsultation(Scanner sc, Personnel staff,
//                                           PersonFacade personFacade, ConsultationFacade facade) {
//        List<Prescription> prescriptions = new ArrayList<>();
//        try {
//            System.out.print("\nFirst name: ");
//            String firstName = sc.nextLine();
//            System.out.print("Middle name (press Enter to skip): ");
//            String middleName = sc.nextLine();
//            System.out.print("Last name: ");
//            String lastName = sc.nextLine();
//            List<Person> patients = personFacade.findPatientsByName(
//                    firstName, middleName, lastName);
//            if (patients.isEmpty()) {
//                System.out.println("No patient has that name.");
//                return;
//            }
//            Person patient = patients.get(0);
//            if (patients.size() > 1) {
//                patient = choosePatient(sc, patients);
//            }
//
//            RecordType recordType = readRecordType(sc);
//
//            System.out.print("Press Enter to use the current date and time.");
//            sc.nextLine();
//            LocalDateTime date = LocalDateTime.now().withNano(0);
//            System.out.println("Date: " + date);
//
//            System.out.print("Diagnosis: ");
//            String diagnosis = sc.nextLine();
//            System.out.print("Treatment plan: ");
//            String treatment = sc.nextLine();
//
//            System.out.print("\nAdd a prescription? (y/n): ");
//            String answer = sc.nextLine();
//            while ("y".equalsIgnoreCase(answer)) {
//                System.out.print("Medicine name: ");
//                String medicineName = sc.nextLine();
//                MedicineStock stock =
//                        facade.findMedicineStockByName(medicineName);
//                System.out.print("Dose: ");
//                String dose = sc.nextLine();
//                System.out.print("Frequency: ");
//                String frequency = sc.nextLine();
//                System.out.print("Quantity to dispense: ");
//                int quantity = Integer.parseInt(sc.nextLine());
//
//                Prescription prescription = new Prescription();
//                prescription.setMedicineStock(stock);
//                prescription.setDose(dose);
//                prescription.setFrequency(frequency);
//                prescription.setQuantityToDispense(quantity);
//                prescriptions.add(prescription);
//
//                System.out.print("\nAdd a prescription? (y/n): ");
//                answer = sc.nextLine();
//            }
//
//            Consultation saved = facade.saveConsultation(staff, patient,
//                    recordType, date, diagnosis, treatment, prescriptions);
//            if (saved == null) {
//                System.out.println("Could not save the consultation.");
//            } else {
//                System.out.println("Consultation saved.");
//            }
//        } catch (IllegalArgumentException ex) {
//            System.out.println("Invalid input: " + ex.getMessage());
//        }
//    }
//
//    private static Person choosePatient(Scanner sc, List<Person> patients)
//            throws IllegalArgumentException {
//        System.out.println("More than one patient has that name:");
//        for (int i = 0; i < patients.size(); i++) {
//            Person person = patients.get(i);
//            System.out.println("[" + (i + 1) + "] "
//                    + person.getFirstName() + " "
//                    + person.getMiddleName() + " "
//                    + person.getLastName()
//                    + " (ID: " + person.getId() + ")");
//        }
//        System.out.print("Choose patient: ");
//        int number = Integer.parseInt(sc.nextLine().trim());
//        if (number < 1 || number > patients.size()) {
//            throw new IllegalArgumentException(
//                    "Choose a number from the list.");
//        }
//        return patients.get(number - 1);
//    }
//
//    private static RecordType readRecordType(Scanner sc)
//            throws IllegalArgumentException {
//        System.out.print("Record type ([1] = Check-up, [2] = Follow-up): ");
//        String choice = sc.nextLine().trim();
//        if ("1".equals(choice)) {
//            return RecordType.CHECK_UP;
//        }
//        if ("2".equals(choice)) {
//            return RecordType.FOLLOW_UP;
//        }
//        throw new IllegalArgumentException(
//                "Record type must be 1 (Check-up) or 2 (Follow-up).");
//    }
}
