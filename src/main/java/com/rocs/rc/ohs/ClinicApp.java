package com.rocs.rc.ohs;

import com.rocs.rc.ohs.app.facade.login.LoginFacade;
import com.rocs.rc.ohs.app.facade.login.impl.LoginFacadeImpl;
//import com.rocs.rc.ohs.app.facade.medicalrecord.MedicalRecordFacade;
//import com.rocs.rc.ohs.app.facade.medicalrecord.impl.MedicalRecordFacadeImpl;
import com.rocs.rc.ohs.app.model.login.Login;
//import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

// import com.rocs.rc.ohs.app.facade.consultation.ConsultationFacade;
// import com.rocs.rc.ohs.app.facade.consultation.impl.ConsultationFacadeImpl;
// import com.rocs.rc.ohs.app.facade.person.PersonFacade;
// import com.rocs.rc.ohs.app.facade.person.impl.PersonFacadeImpl;
// import com.rocs.rc.ohs.app.model.consultation.Consultation;
// import com.rocs.rc.ohs.app.model.enums.recordtype.RecordType;
// import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
// import com.rocs.rc.ohs.app.model.person.Person;
// import com.rocs.rc.ohs.app.model.personnel.Personnel;
// import com.rocs.rc.ohs.app.model.prescription.Prescription;
// import java.time.LocalDateTime;
// import java.time.format.DateTimeFormatter;
// import java.time.format.DateTimeParseException;
// import java.util.ArrayList;
// import java.util.List;
import java.util.Scanner;

/**
 * The main entry point of the clinic application.
 */
public final class ClinicApp {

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
     * @param sc The scanner used to read input.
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

//         consultationMenu(sc, loginFacade, username);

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

//     private static void consultationMenu(Scanner sc,
//             LoginFacade loginFacade, String username) {
//         Personnel staff;
//         try {
//             staff = loginFacade.findStaffByUsername(username);
//         } catch (IllegalArgumentException ex) {
//             System.out.println("Cannot start: " + ex.getMessage());
//             return;
//         }
//
//         PersonFacade personFacade = new PersonFacadeImpl();
//         ConsultationFacade facade = new ConsultationFacadeImpl();
//         String choice = "";
//         while (!"0".equals(choice)) {
//             System.out.println("[1] Record a consultation");
//             System.out.println("[0] Exit");
//             System.out.print("Choose: ");
//             choice = sc.nextLine().trim();
//             if ("1".equals(choice)) {
//                 recordConsultation(sc, staff, personFacade, facade);
//             }
//         }
//     }
//
//     private static void recordConsultation(Scanner sc, Personnel staff,
//             PersonFacade personFacade, ConsultationFacade facade) {
//         List<Prescription> prescriptions = new ArrayList<>();
//         try {
//             System.out.print("Patient name: ");
//             String patientName = sc.nextLine();
//             Person patient = personFacade.findPatientByName(patientName);
//
//             RecordType recordType = readRecordType(sc);
//             LocalDateTime date = readDate(sc);
//
//             System.out.print("Diagnosis: ");
//             String diagnosis = sc.nextLine();
//             System.out.print("Treatment plan: ");
//             String treatment = sc.nextLine();
//
//             System.out.print("\nAdd a prescription? (y/n): ");
//             String answer = sc.nextLine();
//             while ("y".equalsIgnoreCase(answer)) {
//                 System.out.print("Medicine name: ");
//                 String medicineName = sc.nextLine();
//                 MedicineStock stock =
//                         facade.findMedicineStockByName(medicineName);
//                 System.out.print("Dose: ");
//                 String dose = sc.nextLine();
//                 System.out.print("Frequency: ");
//                 String frequency = sc.nextLine();
//                 System.out.print("Quantity to dispense: ");
//                 int quantity = Integer.parseInt(sc.nextLine());
//
//                 Prescription prescription = new Prescription();
//                 prescription.setMedicineStock(stock);
//                 prescription.setDose(dose);
//                 prescription.setFrequency(frequency);
//                 prescription.setQuantityToDispense(quantity);
//                 prescriptions.add(prescription);
//
//                 System.out.print("\nAdd a prescription? (y/n): ");
//                 answer = sc.nextLine();
//             }
//
//             Consultation saved = facade.saveConsultation(staff, patient,
//                     recordType, date, diagnosis, treatment, prescriptions);
//             if (saved == null) {
//                 System.out.println("Could not save the consultation.");
//             } else {
//                 System.out.println("Consultation saved.");
//             }
//         } catch (DateTimeParseException | IllegalArgumentException ex) {
//             System.out.println("Invalid input: " + ex.getMessage());
//         }
//     }
//
//     private static RecordType readRecordType(Scanner sc)
//             throws IllegalArgumentException {
//         System.out.print("Record type ([1] = Check-up, [2] = Follow-up): ");
//         String choice = sc.nextLine().trim();
//         if ("1".equals(choice)) {
//             return RecordType.CHECK_UP;
//         }
//         if ("2".equals(choice)) {
//             return RecordType.FOLLOW_UP;
//         }
//         throw new IllegalArgumentException(
//                 "Record type must be 1 (Check-up) or 2 (Follow-up).");
//     }
//
//     private static LocalDateTime readDate(Scanner sc) {
//         System.out.print("Date (yyyy-MM-dd HH:mm:ss): ");
//         String text = sc.nextLine().trim();
//         return LocalDateTime.parse(text, DateTimeFormatter
//                 .ofPattern("yyyy-MM-dd HH:mm[:ss]"));
//     }
}
