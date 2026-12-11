package com.rocs.rc.ohs;

import com.rocs.rc.ohs.app.facade.login.LoginFacade;
import com.rocs.rc.ohs.app.facade.login.impl.LoginFacadeImpl;
//import com.rocs.rc.ohs.app.facade.medicalrecord.MedicalRecordFacade;
//import com.rocs.rc.ohs.app.facade.medicalrecord.impl.MedicalRecordFacadeImpl;
//import com.rocs.rc.ohs.app.facade.referral.ReferralFacade;
//import com.rocs.rc.ohs.app.facade.referral.impl.ReferralFacadeImpl;
import com.rocs.rc.ohs.app.model.login.Login;

//import com.rocs.rc.ohs.app.model.referral.Referral;
//import com.rocs.rc.ohs.app.model.student.Student;
//import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

//import com.rocs.rc.ohs.app.facade.consultation.ConsultationFacade;
//import com.rocs.rc.ohs.app.facade.consultation.impl.ConsultationFacadeImpl;
//import com.rocs.rc.ohs.app.facade.person.PersonFacade;
//import com.rocs.rc.ohs.app.facade.person.impl.PersonFacadeImpl;
//import com.rocs.rc.ohs.app.model.consultation.Consultation;
//import com.rocs.rc.ohs.app.model.enums.recordtype.RecordType;
//import com.rocs.rc.ohs.app.model.medicine.MedicineStock;
//import com.rocs.rc.ohs.app.model.person.Person;
//import com.rocs.rc.ohs.app.model.personnel.Personnel;
//import com.rocs.rc.ohs.app.model.prescription.Prescription;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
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

//        consultationMenu(sc, loginFacade, username);
//        referralMenu(sc);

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
//
//        private static void referralMenu(Scanner sc) {
//            ReferralFacade facade = new ReferralFacadeImpl();
//            String staffId = ask(sc, "Staff ID ");
//            String choice = "";
//            while (!"0".equals(choice)) {
//                System.out.println("1. Issue a referral");
//                System.out.println("0. Exit");
//                choice = ask(sc, "Choice");
//                if ("1".equals(choice)) {
//                    issueReferral(sc, facade, staffId);
//                }
//            }
//        }
//
//        private static void issueReferral(Scanner sc, ReferralFacade facade,
//                                          String staffId) {
//
//            System.out.println();
//            String studentNumber = ask(sc,
//                    "Student number (leave blank for pre-enrollment)");
//            String patientId = null;
//            String patientName;
//            String referredTo = null;
//            try {
//                if (studentNumber.isEmpty()) {
//                    System.out.println("Student number  : null");
//                    System.out.println("Referred to     : null");
//                    System.out.println("Staff ID        : " + staffId);
//                    patientName = ask(sc, "Name            ");
//                    if (patientName.trim().isEmpty()) {
//                        System.out.println("Name is required.");
//                        return;
//                    }
//                } else {
//                    Student student =
//                            facade.findStudentByStudentNumber(studentNumber);
//                    if (student == null) {
//                        System.out.println("Student number not found.");
//                        return;
//                    }
//                    showStudent(student);
//                    patientId = student.getPerson().getId();
//                    patientName = fullName(student);
//                    referredTo = ask(sc,
//                            "Referred to (leave blank if none)");
//                }
//                String reasonFor = ask(sc, "Reason for referral");
//
//                Referral referral = facade.issueReferral(patientId, patientName,
//                        null, staffId, referredTo, reasonFor);
//                System.out.println("Referral issued successfully.");
//
//                System.out.println();
//                System.out.println("Name: " + referral.getPatientName());
//                System.out.println("Referred to: " + referral.getReferredTo());
//                System.out.println("Reason: " + referral.getReasonFor());
//                System.out.println();
//            } catch (IllegalArgumentException ex ) {
//                System.out.print("Referral could not be issued:" + ex.getMessage());
//            } catch (RuntimeException ex) {
//                System.out.println("Failed to save referral.");
//            }
//        }
//
//        private static void showStudent(Student student) {
//            System.out.println("Student number : " + student.getStudentNumber());
//            System.out.println("Name           : " + fullName(student));
//        }
//
//        private static String fullName(Student student) {
//            Person person = student.getPerson();
//            String name = person.getFirstName();
//            if (person.getMiddleName() != null) {
//                name = name + " " + person.getMiddleName();
//            }
//            return name + " " + person.getLastName();
//        }
//
//        private static String ask(Scanner sc, String label) {
//            System.out.print(label + ": ");
//            return sc.nextLine();
//        }
}
