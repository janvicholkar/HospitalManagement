package hospital.Doctors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class AddPrescription {
    
    public static void addPrescription() {

    if (!CurrentUser.role.equalsIgnoreCase("doctor")) {
        System.out.println("ACCESS DENIED! Only DOCTOR can add prescription.");
        return;
    }

    Scanner sc = new Scanner(System.in);

    try (Connection con = CreateDB.getConnection()) {

        String doctorSql = "SELECT doctor_id FROM doctors WHERE user_id = ?";
        PreparedStatement psDoctor = con.prepareStatement(doctorSql);
        psDoctor.setInt(1, CurrentUser.userId);

        ResultSet rsDoctor = psDoctor.executeQuery();
        if (!rsDoctor.next()) {
            System.out.println("Doctor profile not found!");
            return;
        }

        int doctorId = rsDoctor.getInt("doctor_id");

        String listSql =
            "SELECT a.appointment_id, u.name AS patient_name " +
            "FROM appointments a " +
            "JOIN users u ON a.patient_id = u.user_id " +
            "WHERE a.doctor_id = ? AND a.status = 'APPROVED'";

        PreparedStatement psList = con.prepareStatement(listSql);
        psList.setInt(1, doctorId);
        ResultSet rsList = psList.executeQuery();

        System.out.println("\n========================= APPROVED APPOINTMENTS ==========================\n");
        System.out.println("┌──────────────┬────────────────────┬────────────────────┐");
        System.out.printf ("│ %-12s │ %-18s │ %-18s │%n",
                "Appt ID", "Doctor", "Patient");
        System.out.println("├──────────────┼────────────────────┼────────────────────┤");

        boolean hasData = false;
        while (rsList.next()) {
            hasData = true;
            System.out.printf(
                "│ %-12d │ %-18s │ %-18s │%n",
                rsList.getInt("appointment_id"),
                "Dr. " + CurrentUser.name,
                rsList.getString("patient_name")
            );
        }

        if (!hasData) {
            System.out.println("│ No approved appointments found!                         │");
            System.out.println("└─────────────────────────────────────────────────────────┘");
            return;
        }

        System.out.println("└──────────────┴────────────────────┴────────────────────┘");


        System.out.println("\n========================== ADD PRESCRIPTION =========================");

        System.out.print("Enter Appointment ID (or type BACK): ");
        String apptInput = sc.nextLine();

        if (apptInput.equalsIgnoreCase("back")) return;

        int appointmentId;
        try {
            appointmentId = Integer.parseInt(apptInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Appointment ID!");
            return;
        }

        System.out.print("Enter Diagnosis Description (or type BACK): ");
        String description = sc.nextLine();
        if (description.equalsIgnoreCase("back")) return;

        System.out.print("Enter Medicines (example: Paracetamol-2x, Crocin-1x) or BACK: ");
        String medicineList = sc.nextLine();
        if (medicineList.equalsIgnoreCase("back")) return;

        String apptSql =
            "SELECT patient_id FROM appointments " +
            "WHERE appointment_id = ? AND doctor_id = ? AND status = 'APPROVED'";

        PreparedStatement psAppt = con.prepareStatement(apptSql);
        psAppt.setInt(1, appointmentId);
        psAppt.setInt(2, doctorId);

        ResultSet rsAppt = psAppt.executeQuery();
        if (!rsAppt.next()) {
            System.out.println("Invalid appointment OR not approved OR not yours!");
            return;
        }

        int patientId = rsAppt.getInt("patient_id");

        String insertSql =
            "INSERT INTO prescriptions " +
            "(appointment_id, doctor_id, patient_id, date, description, medicine_list) " +
            "VALUES (?, ?, ?, CURDATE(), ?, ?)";

        PreparedStatement psInsert = con.prepareStatement(insertSql);
        psInsert.setInt(1, appointmentId);
        psInsert.setInt(2, doctorId);
        psInsert.setInt(3, patientId);
        psInsert.setString(4, description);
        psInsert.setString(5, medicineList);
        psInsert.executeUpdate();

        System.out.println("\nPrescription Added Successfully!\n");

        System.out.println("┌──────────────────┬────────────────────────┐");
        System.out.printf ("│ %-16s │ %-22s │%n", "Field", "Value");
        System.out.println("├──────────────────┼────────────────────────┤");
        System.out.printf ("│ %-16s │ %-22d │%n", "Appointment ID", appointmentId);
        System.out.printf ("│ %-16s │ %-22s │%n", "Doctor", "Dr. " + CurrentUser.name);
        System.out.printf ("│ %-16s │ %-22d │%n", "Patient ID", patientId);
        System.out.printf ("│ %-16s │ %-22s │%n", "Date", java.time.LocalDate.now());
        System.out.printf ("│ %-16s │ %-22s │%n", "Medicines", medicineList);
        System.out.println("└──────────────────┴────────────────────────┘");

    } catch (SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
    }
}

}
