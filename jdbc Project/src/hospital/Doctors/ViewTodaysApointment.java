package hospital.Doctors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;


public class ViewTodaysApointment {
    public static Connection con = CreateDB.getConnection();
   
    public static void viewTodaysAppointments() {

    if (!CurrentUser.role.equalsIgnoreCase("doctor")) {
        System.out.println("ACCESS DENIED! Only DOCTOR can view appointments.");
        return;
    }

    LocalDate today = LocalDate.now();

    try (Connection con = CreateDB.getConnection()) {

        String doctorSql =
            "SELECT d.doctor_id, u.name " +
            "FROM doctors d JOIN users u ON d.user_id = u.user_id " +
            "WHERE d.user_id = ?";

        PreparedStatement psDoctor = con.prepareStatement(doctorSql);
        psDoctor.setInt(1, CurrentUser.userId);

        ResultSet rsDoctor = psDoctor.executeQuery();
        if (!rsDoctor.next()) {
            System.out.println("Doctor profile not found!");
            return;
        }

        int doctorId = rsDoctor.getInt("doctor_id");
        String doctorName = "Dr. " + rsDoctor.getString("name");

        System.out.println(
            "\n=================== TODAY'S APPOINTMENTS ===================");
        System.out.println("Doctor : " + doctorName);
        System.out.println("Date   : " + today + "\n");

        String sql =
            "SELECT a.appointment_id, pu.name AS patient_name, " +
            "a.date AS appt_date, a.time, a.status " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.patient_id " +
            "JOIN users pu ON p.user_id = pu.user_id " +
            "WHERE a.doctor_id = ? AND a.date = ? " +
            "ORDER BY a.time";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, doctorId);   
        ps.setObject(2, today);

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        System.out.println(
"┌────────────┬────────────────────────┬────────────┬──────────┬──────────────┐");
        System.out.printf(
"│ %-10s │ %-22s │ %-10s │ %-8s │ %-12s │%n",
"Appt ID", "Patient Name", "Date", "Time", "Status");
        System.out.println(
"├────────────┼────────────────────────┼────────────┼──────────┼──────────────┤");

        while (rs.next()) {
            found = true;
            System.out.printf(
"│ %-10d │ %-22s │ %-10s │ %-8s │ %-12s │%n",
                rs.getInt("appointment_id"),
                rs.getString("patient_name"),
                rs.getDate("appt_date"),
                rs.getString("time"),
                rs.getString("status")
            );
        }

        if (!found) {
            System.out.printf(
"│ %-70s │%n", "No appointments found for today");
        }

        System.out.println(
"└────────────┴────────────────────────┴────────────┴──────────┴──────────────┘");

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}


}
