package hospital.Patients;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class ViewPrescription {
    
     public static Connection con = CreateDB.getConnection();

     public static void viewPrescriptions() {

    if (!CurrentUser.role.equalsIgnoreCase("patient")) {
        System.out.println("ACCESS DENIED! Only PATIENT can view prescriptions.");
        return;
    }

    try (Connection con = CreateDB.getConnection()) {

        String sql =
            "SELECT pr.prescription_id, pr.appointment_id, pr.date, " +
            "pr.description, pr.medicine_list, " +
            "u1.name AS doctor_name, " +
            "u2.name AS patient_name " +
            "FROM prescriptions pr " +
            "JOIN doctors d ON pr.doctor_id = d.doctor_id " +
            "JOIN users u1 ON d.user_id = u1.user_id " +
            "JOIN patients p ON pr.patient_id = p.patient_id " +
            "JOIN users u2 ON p.user_id = u2.user_id " +
            "WHERE u2.user_id = ? " +        
            "ORDER BY pr.date DESC";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, CurrentUser.userId);   
        ResultSet rs = ps.executeQuery();

        System.out.println("\n============================== YOUR PRESCRIPTIONS ==============================\n");

        System.out.println(
"┌──────────┬────────────┬──────────────────┬──────────────────┬────────────┬────────────────────────────┐");
        System.out.printf(
"│ %-8s │ %-10s │ %-16s │ %-16s │ %-10s │ %-26s │%n",
"Rx ID", "Appt ID", "Patient Name", "Doctor Name", "Date", "Medicines");
        System.out.println(
"├──────────┼────────────┼──────────────────┼──────────────────┼────────────┼────────────────────────────┤");

        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.printf(
"│ %-8d │ %-10d │ %-16s │ %-16s │ %-10s │ %-26s │%n",
                rs.getInt("prescription_id"),
                rs.getInt("appointment_id"),
                rs.getString("patient_name"),
                "Dr. " + rs.getString("doctor_name"),
                rs.getDate("date"),
                rs.getString("medicine_list")
            );
        }

        if (!found) {
            System.out.printf("│ %-104s │%n", "No prescriptions found!");
        }

        System.out.println(
"└──────────┴────────────┴──────────────────┴──────────────────┴────────────┴────────────────────────────┘");

    } catch (SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
    }
}


}
