package com.rocs.rc.ohs;

import com.rocs.rc.ohs.app.facade.login.LoginFacade;
import com.rocs.rc.ohs.app.facade.login.impl.LoginFacadeImpl;
//import com.rocs.rc.ohs.app.facade.referral.ReferralFacade;
//import com.rocs.rc.ohs.app.facade.referral.impl.ReferralFacadeImpl;
import com.rocs.rc.ohs.app.model.login.Login;
//import com.rocs.rc.ohs.app.model.referral.Referral;
//import com.rocs.rc.ohs.app.model.student.Student;
//import com.rocs.rc.ohs.app.facade.medicalrecord.MedicalRecordFacade;
//import com.rocs.rc.ohs.app.facade.medicalrecord.impl.MedicalRecordFacadeImpl;
import com.rocs.rc.ohs.app.model.login.Login;
//import com.rocs.rc.ohs.app.model.medicalrecord.MedicalRecord;

// import com.rocs.rc.ohs.app.facade.consultation.ConsultationFacade;
// import com.rocs.rc.ohs.app.facade.consultation.impl.ConsultationFacadeImpl;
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
import java.util.List;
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

        // consultationMenu(sc);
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

    // private static void consultationMenu(Scanner sc) {
    //     ConsultationFacade facade = new ConsultationFacadeImpl();
    //     String choice = "";
    //     while (!"0".equals(choice)) {
    //         System.out.println("1. Record a consultation");
    //         System.out.println("2. View patient medical records");
    //         System.out.println("0. Exit");
    //         choice = ask(sc, "Choose");
    //         if ("1".equals(choice)) {
    //             recordConsultation(sc, facade);
    //         } else if ("2".equals(choice)) {
    //             viewConsultations(sc, facade);
    //         }
    //     }
    // }
    //
    // private static void viewConsultations(Scanner sc,
    //                                       ConsultationFacade facade) {
    //     try {
    //         List<Consultation> consultations = facade
    //                 .getConsultationsByPatient(ask(sc, "Patient ID"));
    //         for (Consultation c : consultations) {
    //             System.out.println(c.getConsultationDate() + " | "
    //                     + c.getDiagnosis() + " | " + c.getTreatment());
    //             for (Prescription p
    //                     : facade.getPrescriptionsByConsultation(c.getId())) {
    //                 System.out.println("    " + p.getMedicineStock()
    //                         .getMedicine().getMedicineName() + " | "
    //                         + p.getDose() + " | " + p.getFrequency()
    //                         + " | qty " + p.getQuantityToDispense());
    //             }
    //         }
    //     } catch (IllegalArgumentException ex) {
    //         System.out.println("Cannot show records: " + ex.getMessage());
    //     }
    // }
    //
    // private static void recordConsultation(Scanner sc,
    //                                        ConsultationFacade facade) {
    //     Personnel staff = new Personnel();
    //     staff.setId(ask(sc, "Your staff ID"));
    //     Person patient = new Person();
    //     patient.setId(ask(sc, "Patient ID"));
    //     Consultation consultation = new Consultation();
    //     consultation.setStaff(staff);
    //     consultation.setPatient(patient);
    //     consultation.setRecordType(RecordType.CHECK_UP);
    //     List<Prescription> prescriptions = new ArrayList<>();
    //     try {
    //         consultation.setConsultationDate(LocalDateTime.parse(
    //                 ask(sc, "Date (yyyy-MM-dd HH:mm)"),
    //                 DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    //         consultation.setDiagnosis(ask(sc, "Diagnosis"));
    //         consultation.setTreatment(ask(sc, "Treatment plan"));
    //         while ("y".equalsIgnoreCase(
    //                 ask(sc, "Add a prescription? (y/n)"))) {
    //             MedicineStock stock = new MedicineStock();
    //             stock.setId(ask(sc, "Medicine stock ID"));
    //             Prescription prescription = new Prescription();
    //             prescription.setMedicineStock(stock);
    //             prescription.setDose(ask(sc, "Dose"));
    //             prescription.setFrequency(ask(sc, "Frequency"));
    //             prescription.setQuantityToDispense(
    //                     Integer.parseInt(ask(sc, "Quantity to dispense")));
    //             prescriptions.add(prescription);
    //         }
    //         if (facade.saveConsultation(consultation, prescriptions)
    //                 == null) {
    //             System.out.println("Could not save. Check the IDs.");
    //         } else {
    //             System.out.println("Consultation saved.");
    //         }
    //     } catch (DateTimeParseException | IllegalArgumentException ex) {
    //         System.out.println("Invalid input: " + ex.getMessage());
    //     }
    // }
    //
    // private static String ask(Scanner sc, String label) {
    //     System.out.print(label + ": ");
    //     return sc.nextLine();
    // }

//    private static void referralMenu(Scanner sc) {
//        ReferralFacade facade = new ReferralFacadeImpl();
//        String staffId = ask(sc, "Staff ID ");
//        String choice = "";
//        while (!"0".equals(choice)) {
//            System.out.println("1. Issue a referral");
//            System.out.println("2. View referrals");
//            System.out.println("0. Exit");
//            choice = ask(sc, "Choice");
//            if ("1".equals(choice)) {
//                issueReferral(sc, facade, staffId);
//            } else if ("2".equals(choice)) {
//                viewReferrals(sc, facade);
//            }
//        }
//    }
//
//    private static void issueReferral(Scanner sc, ReferralFacade facade,
//                                      String staffId) {
//        System.out.println();
//        String studentNumber = ask(sc,
//                "Student number (leave blank for pre-enrollment)");
//        String patientId = null;
//        String referredTo = null;
//        try {
//            if (studentNumber.isEmpty()) {
//                System.out.println("Student number : null");
//                System.out.println("Name           : null");
//                System.out.println("Referred to    : null");
//                System.out.println("Staff ID       : " + staffId);
//            } else {
//                Student student =
//                        facade.findStudentByStudentNumber(studentNumber);
//                if (student == null) {
//                    System.out.println("Student number not found.");
//                    return;
//                }
//                showStudent(student);
//                patientId = student.getPerson().getId();
//                referredTo = ask(sc,
//                        "Referred to (leave blank if none)");
//            }
//            String reasonFor = ask(sc, "Reason for referral");
//            facade.issueReferral(patientId, null,
//                    staffId, referredTo, reasonFor);
//            System.out.println("Referral issued successfully.");
//        } catch (IllegalArgumentException ex) {
//            System.out.println("Cannot issue referral: " + ex.getMessage());
//        } catch (RuntimeException ex) {
//            System.out.println("Could not save referral.");
//        }
//
//    }
//
//    private static void viewReferrals(Scanner sc, ReferralFacade facade) {
//        System.out.println();
//        String studentNumber = ask(sc,
//                "Student number (leave blank for pre-enrollment)");
//        try {
//            List<Referral> referrals;
//            if (studentNumber.trim().isEmpty()) {
//                referrals = facade.findWithoutPatient();
//            } else {
//                Student student =
//                        facade.findStudentByStudentNumber(studentNumber);
//                if (student == null) {
//                    System.out.println("Student number not found.");
//                    return;
//                }
//                showStudent(student);
//                referrals = facade.findByStudentNumber(studentNumber);
//            }
//            if (referrals.isEmpty()) {
//                System.out.println("No referrals found.");
//                return;
//            }
//
//            int number = 1;
//            for (Referral referral : referrals) {
//                System.out.println();
//                System.out.println("Referral " + number);
//                if (referral.getConsultation() == null) {
//                    System.out.println("Consultation: (none)");
//                } else {
//                    System.out.println("Consultation: linked");
//                }
//                if (referral.getReferredTo() == null) {
//                    System.out.println("Referred to: (not specified)");
//                } else {
//                    System.out.println("Referred to: "
//                                        + referral.getReferredTo());
//                }
//                System.out.println("Reason: " + referral.getReasonFor());
//                number++;
//            }
//            System.out.println();
//            System.out.println("Total referrals: " + referrals.size());
//        } catch (IllegalArgumentException ex) {
//            System.out.println("Cannot show referrals: " + ex.getMessage());
//        } catch (RuntimeException ex) {
//            System.out.println("Could not read referrals.");
//        }
//
//    }
//
//    private static void showStudent(Student student) {
//        String name = student.getPerson().getFirstName();
//        if (student.getPerson().getMiddleName() != null) {
//            name = name + " " + student.getPerson().getMiddleName();
//        }
//
//        name = name + " " + student.getPerson().getLastName();
//        System.out.println("Student number : " + student.getStudentNumber());
//        System.out.println("Name           : " + name);
//    }
//
//    private static String ask(Scanner sc, String label) {
//        System.out.print(label + ": ");
//        return sc.nextLine();
//    }
}
