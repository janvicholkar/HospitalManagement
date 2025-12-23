package hospital.Doctors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class UpdatePatientMedicalHistory {
    
    public static Connection con = CreateDB.getConnection();

   public static void updatePatientMedicalHistory() {

    if (!CurrentUser.role.equalsIgnoreCase("doctor")) {
        System.out.println("ACCESS DENIED! Only DOCTOR can update prescription.");
        return;
    }

    Scanner sc = new Scanner(System.in);

    try (Connection con = CreateDB.getConnection()) {

        int doctorId = -1;

        String docSql = "SELECT doctor_id FROM doctors WHERE user_id = ?";
        PreparedStatement psDoc = con.prepareStatement(docSql);
        psDoc.setInt(1, CurrentUser.userId);
        ResultSet rsDoc = psDoc.executeQuery();

        if (rsDoc.next()) {
            doctorId = rsDoc.getInt("doctor_id");
        } else {
            System.out.println("Doctor record not found!");
            return;
        }

        String viewSql =
            "SELECT pr.prescription_id, pr.appointment_id, p.patient_id, " +
            "u.name AS patient_name, du.name AS doctor_name, pr.medicine_list " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.patient_id " +
            "JOIN users u ON p.user_id = u.user_id " +
            "LEFT JOIN prescriptions pr ON a.appointment_id = pr.appointment_id " +
            "JOIN doctors d ON a.doctor_id = d.doctor_id " +
            "JOIN users du ON d.user_id = du.user_id " +
            "WHERE a.doctor_id = ? AND LOWER(a.status) = 'approved'";

        PreparedStatement ps = con.prepareStatement(viewSql);
        ps.setInt(1, doctorId);

        ResultSet rs = ps.executeQuery();

        System.out.println("\n================ PATIENT PRESCRIPTIONS =================\n");

        System.out.println(
"┌────────┬────────┬────────┬──────────────────┬──────────────────┬──────────────────────────┐");
        System.out.printf(
"│ %-6s │ %-6s │ %-6s │ %-16s │ %-16s │ %-24s │%n",
"RxID", "Appt", "PID", "Patient Name", "Doctor Name", "Current Prescription");
        System.out.println(
"├────────┼────────┼────────┼──────────────────┼──────────────────┼──────────────────────────┤");

        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.printf(
"│ %-6s │ %-6d │ %-6d │ %-16s │ %-16s │ %-24s │%n",
                rs.getObject("prescription_id") != null ? rs.getInt("prescription_id") : "NEW",
                rs.getInt("appointment_id"),
                rs.getInt("patient_id"),
                rs.getString("patient_name"),
                "Dr. " + rs.getString("doctor_name"),
                rs.getString("medicine_list") != null ? rs.getString("medicine_list") : "Not Added"
            );
        }

        System.out.println(
"└────────┴────────┴────────┴──────────────────┴──────────────────┴──────────────────────────┘");

        if (!found) {
            System.out.println("No patient records found!");
            return;
        }

        System.out.print("\nEnter Appointment ID to add/update prescription (or type 'back'): ");
        String input = sc.nextLine();

        if (input.equalsIgnoreCase("back")) return;

        int appointmentId = Integer.parseInt(input);

        System.out.print("Enter Medicines / Prescription: ");
        String newPrescription = sc.nextLine();

        String checkSql =
            "SELECT prescription_id FROM prescriptions WHERE appointment_id = ? AND doctor_id = ?";
        PreparedStatement psCheck = con.prepareStatement(checkSql);
        psCheck.setInt(1, appointmentId);
        psCheck.setInt(2, doctorId);

        ResultSet rsCheck = psCheck.executeQuery();

        if (rsCheck.next()) {

            String updateSql =
                "UPDATE prescriptions SET medicine_list = ? WHERE appointment_id = ? AND doctor_id = ?";
            PreparedStatement psUpdate = con.prepareStatement(updateSql);
            psUpdate.setString(1, newPrescription);
            psUpdate.setInt(2, appointmentId);
            psUpdate.setInt(3, doctorId);

            psUpdate.executeUpdate();
            System.out.println("\nPrescription updated successfully!");

        } else {
            String insertSql =
                "INSERT INTO prescriptions (appointment_id, doctor_id, patient_id, date, medicine_list) " +
                "SELECT appointment_id, doctor_id, patient_id, CURDATE(), ? " +
                "FROM appointments WHERE appointment_id = ? AND doctor_id = ?";

            PreparedStatement psInsert = con.prepareStatement(insertSql);
            psInsert.setString(1, newPrescription);
            psInsert.setInt(2, appointmentId);
            psInsert.setInt(3, doctorId);

            psInsert.executeUpdate();
            System.out.println("\nNew prescription added successfully!");
        }

    } catch (NumberFormatException e) {
        System.out.println("Please enter a valid number or 'back'.");
    } catch (SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
    }
}

}
