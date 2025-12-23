package hospital.Admin.DoctorManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;

public class viewAllDotors {

     public static Connection con = CreateDB.getConnection();

    public static void viewAllDoctors() {

        System.out.println("\n=========================== DOCTOR LIST ===========================");

        String sql =
            "SELECT d.doctor_id, u.name, u.email, d.specialization, " +
            "d.experience, dept.name AS department_name " +
            "FROM doctors d " +
            "JOIN users u ON d.user_id = u.user_id " +
            "LEFT JOIN departments dept ON d.department_id = dept.department_id";

        try (Connection con = CreateDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("+----------+----------------+--------------------------+-----------------+------------+----------------+");
            System.out.println("| Doc ID   | Name           | Email                    | Specialization  | Experience  | Department    |");
            System.out.println("+----------+----------------+--------------------------+-----------------+------------+----------------+");

            while (rs.next()) {
                found = true;

                String department = rs.getString("department_name");
                if (department == null)
                    department = "Not Assigned";

                System.out.printf(
                    "| %-8d | %-14s | %-24s | %-15s | %-10d | %-14s |\n",
                    rs.getInt("doctor_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("specialization"),
                    rs.getInt("experience"),
                    department
                );
            }

            System.out.println("+----------+----------------+--------------------------+-----------------+------------+----------------+");

            if (!found) {
                System.out.println("No doctors available in the system.");
            }

        } catch (SQLException e) {
            System.out.println("SQL ERROR: " + e.getMessage());
        }
    }

}
