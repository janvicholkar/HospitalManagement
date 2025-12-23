package hospital.Admin.DepartmentManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;

public class ViewDepartment {
    
     public static void viewAllDepartments() {

    System.out.println("\n================= VIEW ALL DEPARTMENTS =================");

    String sql = "SELECT department_id, name, floor, status FROM departments";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        boolean found = false;

        System.out.println("--------------------------------------------------------------");
        System.out.printf("%-5s | %-20s | %-10s | %-10s%n",
                " ID ", " DEPARTMENT NAME ", " FLOOR ", " STATUS ");
        System.out.println("--------------------------------------------------------------");

        while (rs.next()) {
            found = true;

            int deptId = rs.getInt("department_id");
            String name = rs.getString("name");
            String floor = rs.getString("floor");
            String status = rs.getString("status"); 

            System.out.printf("%-5d | %-20s | %-10s | %-10s%n",
                    deptId, name, floor, status);
        }

        if (!found) {
            System.out.println("No departments found!");
        }

        System.out.println("--------------------------------------------------------------");

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
