package hospital.Admin.DoctorManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.*;
import hospital.ValidationFolder.*;

public class addDoctor {
    
public static Connection con = CreateDB.getConnection();
    
     public static void addDoctor() {

    if (!CurrentUser.role.equalsIgnoreCase("admin")) {
        System.out.println("ACCESS DENIED! Only ADMIN can add doctors.");
        return;
    }

    System.out.println("\n========================= ADD DOCTOR =============================");

    String name = InputValidation.getNameInput("Enter Doctor Name: ");
    if (name == null) return;

    String email = InputValidation.getEmailInput("Enter Doctor Email: ");
    if (email == null) return;

    String password = InputValidation.getPasswordInput("Enter Password: ");
    if (password == null) return;

    Scanner sc = new Scanner(System.in);

    System.out.print("Enter Specialization: ");
    String specialization = sc.nextLine();

    Integer experience =
        InputValidation.getValidIntWithBack("Enter Experience (years): ");
    if (experience == null) return;

    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    try {
        con = CreateDB.getConnection();
        con.setAutoCommit(false);

        String deptListSql =
            "SELECT department_id, name FROM departments WHERE status='ACTIVE' ORDER BY department_id";

        ps = con.prepareStatement(deptListSql);
        rs = ps.executeQuery();

        System.out.println("\n==================== DEPARTMENT LIST ====================\n");
        System.out.println("+---------------+---------------------------+");
        System.out.printf("| %-13s | %-25s |%n", "Department ID", "Department Name");
        System.out.println("+---------------+---------------------------+");

        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.printf("| %-13d | %-25s |%n",
                    rs.getInt("department_id"),
                    rs.getString("name"));
        }

        if (!found) {
            System.out.println("| No active departments found               |");
            System.out.println("+---------------+---------------------------+");
            con.rollback();
            return;
        }

        System.out.println("+---------------+---------------------------+");

        System.out.print("\nEnter Department ID OR Department Name: ");
        String deptInput = sc.nextLine().trim();

        int departmentId;

        String deptSql;
        PreparedStatement deptPs;

        if (deptInput.matches("\\d+")) {

            deptSql =
                "SELECT department_id FROM departments WHERE department_id=? AND status='ACTIVE'";
            deptPs = con.prepareStatement(deptSql);
            deptPs.setInt(1, Integer.parseInt(deptInput));
        } else {
            
            deptSql =
                "SELECT department_id FROM departments WHERE LOWER(name)=? AND status='ACTIVE'";
            deptPs = con.prepareStatement(deptSql);
            deptPs.setString(1, deptInput.toLowerCase());
        }

        rs = deptPs.executeQuery();

        if (!rs.next()) {
            System.out.println("Invalid or inactive department!");
            con.rollback();
            return;
        }

        departmentId = rs.getInt("department_id");

        String userSql =
            "INSERT INTO users(name, email, password, role) VALUES (?,?,?,?)";

        ps = con.prepareStatement(userSql, java.sql.Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, password);
        ps.setString(4, "doctor");
        ps.executeUpdate();

        rs = ps.getGeneratedKeys();
        if (!rs.next()) {
            con.rollback();
            System.out.println("Failed to create doctor user!");
            return;
        }

        int userId = rs.getInt(1);

        String doctorSql =
            "INSERT INTO doctors(user_id, specialization, experience, department_id) " +
            "VALUES (?,?,?,?)";

        ps = con.prepareStatement(doctorSql);
        ps.setInt(1, userId);
        ps.setString(2, specialization);
        ps.setInt(3, experience);
        ps.setInt(4, departmentId);
        ps.executeUpdate();

        con.commit();

        System.out.println("\n========================== DOCTOR ADDED SUCCESSFULLY ==========================\n");
        System.out.println("+-----------------+----------------------------------+");
        System.out.printf("| %-15s | %-32s |%n", "Field", "Value");
        System.out.println("+-----------------+----------------------------------+");
        System.out.printf("| %-15s | %-32d |%n", "User ID", userId);
        System.out.printf("| %-15s | %-32s |%n", "Name", name);
        System.out.printf("| %-15s | %-32s |%n", "Specialization", specialization);
        System.out.printf("| %-15s | %-32s |%n", "Experience", experience + " years");
        System.out.printf("| %-15s | %-32d |%n", "Department ID", departmentId);
        System.out.println("+-----------------+----------------------------------+");

    } catch (SQLException e) {
        try {
            if (con != null) con.rollback();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
