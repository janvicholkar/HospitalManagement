package hospital.Doctors;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class ViewDoctorsAppointment {
    
    public static Connection con = CreateDB.getConnection();

    public static void viewDoctorAppointments() {

    if (!CurrentUser.role.equalsIgnoreCase("doctor")) {
        System.out.println("ACCESS DENIED! Only DOCTOR can view appointments.");
        return;
    }

    System.out.println("\n========================== APPOINTMENTS ===========================");

    String sql =
        "SELECT a.appointment_id, u.name AS patient_name, a.status " +
        "FROM appointments a " +
        "JOIN users u ON a.patient_id = u.user_id " +
        "WHERE a.doctor_id = ?";

    String countSql =
        "SELECT status, COUNT(*) total " +
        "FROM appointments " +
        "WHERE doctor_id = ? " +
        "GROUP BY status";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         PreparedStatement cps = con.prepareStatement(countSql)) {

        cps.setInt(1, CurrentUser.userId);
        ResultSet crs = cps.executeQuery();

        int approved = 0, pending = 0;

        while (crs.next()) {
            String status = crs.getString("status");
            int total = crs.getInt("total");

            if ("APPROVED".equalsIgnoreCase(status)) approved = total;
            if ("PENDING".equalsIgnoreCase(status)) pending = total;
        }

        System.out.println("\nAppointment Summary");
        System.out.println("----------------------");
        System.out.println(" Approved : " + approved);
        System.out.println(" Pending  : " + pending);

        ps.setInt(1, CurrentUser.userId);
        ResultSet rs = ps.executeQuery();

        boolean found = false;

        System.out.println("\n+------+----------------------+------------+");
        System.out.printf("| %-4s | %-20s | %-10s |%n",
                "ID", "PATIENT NAME", "STATUS");
        System.out.println("+------+----------------------+------------+");

        while (rs.next()) {
            found = true;
            System.out.printf("| %-4d | %-20s | %-10s |%n",
                    rs.getInt("appointment_id"),
                    rs.getString("patient_name"),
                    rs.getString("status"));
        }

        System.out.println("+------+----------------------+------------+");

        if (!found) {
            System.out.println("No appointments found!");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
