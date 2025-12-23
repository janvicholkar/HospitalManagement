package hospital.Patients;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class ViewAppointmentStatus {

    public static Connection con = CreateDB.getConnection();
    
   public static void viewAppointmentStatus() {

    if (!CurrentUser.role.equalsIgnoreCase("patient")) {
        System.out.println("ACCESS DENIED! Only PATIENT can view appointments.");
        return;
    }

    try (Connection con = CreateDB.getConnection()) {

        String patientSql =
            "SELECT patient_id FROM patients WHERE user_id = ?";

        PreparedStatement psPatient = con.prepareStatement(patientSql);
        psPatient.setInt(1, CurrentUser.userId);

        ResultSet rsPatient = psPatient.executeQuery();

        if (!rsPatient.next()) {
            System.out.println("Patient profile not found!");
            return;
        }

        int patientId = rsPatient.getInt("patient_id");

        String apptSql =
            "SELECT appointment_id, doctor_id, `date`, `time`, status " +
            "FROM appointments WHERE patient_id = ? " +
            "ORDER BY `date`, `time`";

        PreparedStatement psAppt = con.prepareStatement(apptSql);
        psAppt.setInt(1, patientId);

        ResultSet rs = psAppt.executeQuery();

        boolean hasAppointments = false;

        System.out.println("\n YOUR APPOINTMENTS\n");

        System.out.println(
"┌──────────┬──────────┬────────────┬──────────┬──────────┐");
        System.out.printf(
"│ %-8s │ %-8s │ %-10s │ %-8s │ %-8s │%n",
"Appt ID", "Doctor", "Date", "Time", "Status");
        System.out.println(
"├──────────┼──────────┼────────────┼──────────┼──────────┤");

        while (rs.next()) {
            hasAppointments = true;

            System.out.printf(
"│ %-8d │ %-8d │ %-10s │ %-8s │ %-8s │%n",
                rs.getInt("appointment_id"),
                rs.getInt("doctor_id"),
                rs.getDate("date"),
                rs.getTime("time").toString().substring(0, 5),
                rs.getString("status")
            );
        }

        if (!hasAppointments) {
            System.out.println(
"│ %-52s │".formatted("No appointments found"));
        }

        System.out.println(
"└──────────┴──────────┴────────────┴──────────┴──────────┘");

    } catch (SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
    }
}

}
