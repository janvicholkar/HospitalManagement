package hospital.Doctors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class ApproveRejectAppointment {
    
    public static Connection con = CreateDB.getConnection();
    
   public static void approveRejectAppointment() {

    if (!CurrentUser.role.equalsIgnoreCase("doctor")) {
        System.out.println("ACCESS DENIED! Only DOCTOR can approve/reject appointments.");
        return;
    }

    Scanner sc = new Scanner(System.in);

    try (Connection con = CreateDB.getConnection()) {

        String doctorSql = "SELECT doctor_id FROM doctors WHERE user_id = ?";
        PreparedStatement psDoc = con.prepareStatement(doctorSql);
        psDoc.setInt(1, CurrentUser.userId);

        ResultSet rsDoc = psDoc.executeQuery();
        if (!rsDoc.next()) {
            System.out.println("Doctor profile not found!");
            return;
        }

        int doctorId = rsDoc.getInt("doctor_id");

        String listSql =
            "SELECT a.appointment_id, u.name AS patient_name, a.status " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.patient_id " +
            "JOIN users u ON p.user_id = u.user_id " +
            "WHERE a.doctor_id = ? " +
            "AND a.status IN ('PENDING','APPROVED') " +
            "ORDER BY a.status, a.appointment_id";

        PreparedStatement psList = con.prepareStatement(listSql);
        psList.setInt(1, doctorId);

        ResultSet rsList = psList.executeQuery();

        System.out.println("\n============================= YOUR APPOINTMENTS ===============================\n");

        System.out.println("+------------+--------------------------+--------------+");
        System.out.printf("| %-10s | %-24s | %-12s |%n",
                "Appt ID", "Patient Name", "Status");
        System.out.println("+------------+--------------------------+--------------+");

        boolean hasAppointments = false;

        while (rsList.next()) {
            hasAppointments = true;
            System.out.printf("| %-10d | %-24s | %-12s |%n",
                    rsList.getInt("appointment_id"),
                    rsList.getString("patient_name"),
                    rsList.getString("status")
            );
        }

        if (!hasAppointments) {
            System.out.printf("| %-50s |%n", "No appointments found");
            System.out.println("+------------+--------------------------+--------------+");
            return;
        }

        System.out.println("+------------+--------------------------+--------------+");

        System.out.println("\nType 'back' anytime to return");
        System.out.print("Enter Appointment ID (PENDING only): ");
        String apptInput = sc.nextLine().trim();

        if (apptInput.equalsIgnoreCase("back")) return;

        int appointmentId;
        try {
            appointmentId = Integer.parseInt(apptInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Appointment ID!");
            return;
        }

        System.out.print("Enter Action (APPROVE / REJECT): ");
        String action = sc.nextLine().trim().toUpperCase();

        if (action.equals("BACK")) return;

        if (!action.equals("APPROVE") && !action.equals("REJECT")) {
            System.out.println("Invalid action!");
            return;
        }

        String checkSql =
            "SELECT u.name AS patient_name " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.patient_id " +
            "JOIN users u ON p.user_id = u.user_id " +
            "WHERE a.appointment_id = ? " +
            "AND a.doctor_id = ? " +
            "AND a.status = 'PENDING'";

        PreparedStatement psCheck = con.prepareStatement(checkSql);
        psCheck.setInt(1, appointmentId);
        psCheck.setInt(2, doctorId);

        ResultSet rsCheck = psCheck.executeQuery();
        if (!rsCheck.next()) {
            System.out.println("Invalid appointment OR not PENDING OR not yours!");
            return;
        }

        String patientName = rsCheck.getString("patient_name");

        String updateSql =
            "UPDATE appointments SET status = ? " +
            "WHERE appointment_id = ? AND doctor_id = ?";

        PreparedStatement psUpdate = con.prepareStatement(updateSql);
        psUpdate.setString(1, action.equals("APPROVE") ? "APPROVED" : "REJECTED");
        psUpdate.setInt(2, appointmentId);
        psUpdate.setInt(3, doctorId);

        psUpdate.executeUpdate();

        // 🔹 SUCCESS OUTPUT
        System.out.println("\n========================== APPOINTMENT UPDATED ===========================\n");

        System.out.println("+------------+--------------------------+");
        System.out.printf("| %-10s | %-24s |%n", "Field", "Value");
        System.out.println("+------------+--------------------------+");
        System.out.printf("| %-10s | %-24d |%n", "Appt ID", appointmentId);
        System.out.printf("| %-10s | %-24s |%n", "Patient", patientName);
        System.out.printf("| %-10s | %-24s |%n", "Doctor", "Dr. " + CurrentUser.name);
        System.out.printf("| %-10s | %-24s |%n", "Status",
                action.equals("APPROVE") ? "APPROVED" : "REJECTED");
        System.out.println("+------------+--------------------------+");

    } catch (SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
    }
}

}
