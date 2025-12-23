package hospital.Admin.DepartmentManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.ValidationFolder.*;

public class AddDepartment {
    public static void addDepartment() {

        System.out.println("\n================== ADD DEPARTMENT ====================");

        String deptName = InputValidation.getNameInput("Enter Department Name: ");
        if (deptName == null) return;

        Integer floor = InputValidation.getValidIntWithBack("Enter Floor Number: ");
        if (floor == null) return;

        try (Connection con = CreateDB.getConnection()) {

            String checkSql = "SELECT department_id FROM departments WHERE name = ?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setString(1, deptName);

            ResultSet rs = checkPs.executeQuery();
            if (rs.next()) {
                System.out.println("Department already exists!");
                return;
            }

            String insertSql =
                    "INSERT INTO departments(name, floor) VALUES(?, ?)";

            PreparedStatement ps = con.prepareStatement(insertSql);
            ps.setString(1, deptName);
            ps.setInt(2, floor);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("\n Department Added Successfully!");
            } else {
                System.out.println("\n Failed to add department!");
            }

        } catch (SQLException e) {
            System.out.println("SQL ERROR: " + e.getMessage());
        }
    }  
}
