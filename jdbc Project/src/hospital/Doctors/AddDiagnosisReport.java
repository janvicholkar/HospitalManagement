package hospital.Doctors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class AddDiagnosisReport {
    
    public static void addDiagnosisReport() {

    if (!CurrentUser.role.equalsIgnoreCase("doctor")) {
        System.out.println("ACCESS DENIED! Only DOCTOR can add diagnosis report.");
        return;
    }

    Scanner sc = new Scanner(System.in);

    try (Connection con = CreateDB.getConnection()) {

        int doctorId = -1;

        String doctorSql = "SELECT doctor_id FROM doctors WHERE user_id = ?";
        PreparedStatement psDoc = con.prepareStatement(doctorSql);
        psDoc.setInt(1, CurrentUser.userId);

        ResultSet rsDoc = psDoc.executeQuery();

        if (rsDoc.next()) {
            doctorId = rsDoc.getInt("doctor_id");
        } else {
            System.out.println("Doctor record not found!");
            return;
        }

        String sql =
            "SELECT a.appointment_id, pu.name AS patient_name, du.name AS doctor_name, a.status " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.patient_id " +
            "JOIN users pu ON p.user_id = pu.user_id " +
            "JOIN doctors d ON a.doctor_id = d.doctor_id " +
            "JOIN users du ON d.user_id = du.user_id " +
            "WHERE a.doctor_id = ? AND LOWER(TRIM(a.status)) LIKE 'approved%'";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, doctorId);

        ResultSet rs = ps.executeQuery();

        System.out.println("\n===================== APPROVED APPOINTMENTS =====================\n");

        System.out.println(
"┌───────────────┬──────────────────────┬──────────────────────┬───────────┐");
        System.out.printf(
"│ %-13s │ %-20s │ %-20s │ %-9s │%n",
"Appointment ID", "Patient Name", "Doctor Name", "Status");
        System.out.println(
"├───────────────┼──────────────────────┼──────────────────────┼───────────┤");

        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.printf(
"│ %-13d │ %-20s │ %-20s │ %-9s │%n",
                rs.getInt("appointment_id"),
                rs.getString("patient_name"),
                "Dr. " + rs.getString("doctor_name"),
                rs.getString("status"));
        }

        System.out.println(
"└───────────────┴──────────────────────┴──────────────────────┴───────────┘");

        if (!found) {
            System.out.println("No approved appointments found!");
            return;
        }

        System.out.print("\nEnter Appointment ID to add diagnosis (or type 'back'): ");
        String input = sc.nextLine();

        if (input.equalsIgnoreCase("back")) return;

        int appointmentId = Integer.parseInt(input);

        System.out.print("Enter Diagnosis Report: ");
        String diagnosis = sc.nextLine();

        String insertSql =
            "INSERT INTO prescriptions (appointment_id, doctor_id, patient_id, date, description) " +
            "SELECT appointment_id, doctor_id, patient_id, CURDATE(), ? " +
            "FROM appointments " +
            "WHERE appointment_id = ? AND doctor_id = ?";

        PreparedStatement psInsert = con.prepareStatement(insertSql);
        psInsert.setString(1, diagnosis);
        psInsert.setInt(2, appointmentId);
        psInsert.setInt(3, doctorId);

        int rows = psInsert.executeUpdate();

        if (rows > 0) {
            System.out.println("\nDiagnosis report added successfully!");
        } else {
            System.out.println("\nInvalid appointment selection.");
        }

    } catch (NumberFormatException e) {
        System.out.println("Please enter a valid Appointment ID.");
    } catch (SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
    }
}

}
