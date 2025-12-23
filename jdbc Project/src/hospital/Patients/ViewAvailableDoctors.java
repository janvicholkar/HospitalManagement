package hospital.Patients;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class ViewAvailableDoctors {
     
    public static Connection con = CreateDB.getConnection();
    
    public static void viewAvailableDoctors() {

    if (!CurrentUser.role.equalsIgnoreCase("patient")) {
        System.out.println("ACCESS DENIED! Only PATIENT can view doctors.");
        return;
    }

    System.out.println("\n============================= AVAILABLE DOCTORS =============================");

    String sql =
        "SELECT d.doctor_id, u.name AS doctor_name, d.specialization, " +
        "d.experience, dept.name AS department_name " +
        "FROM doctors d " +
        "JOIN users u ON d.user_id = u.user_id " +
        "JOIN departments dept ON d.department_id = dept.department_id " +
        "WHERE dept.status = 'ACTIVE' " +   
        "ORDER BY dept.name, u.name";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        boolean found = false;

        System.out.println("+-----------+----------------------+----------------------+------------+----------------------+");
        System.out.printf ("| %-9s | %-20s | %-20s | %-10s | %-20s |%n",
                            "Doctor ID", "Doctor Name", "Specialization", "Experience", "Department");
        System.out.println("+-----------+----------------------+----------------------+------------+----------------------+");

        while (rs.next()) {
            found = true;

            System.out.printf ("| %-9d | %-20s | %-20s | %-10s | %-20s |%n",
                    rs.getInt("doctor_id"),
                    rs.getString("doctor_name"),
                    rs.getString("specialization"),
                    rs.getInt("experience") + " yrs",
                    rs.getString("department_name")
            );
        }

        System.out.println("+-----------+----------------------+----------------------+------------+----------------------+");

        if (!found) {
            System.out.println("No doctors available right now.");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
