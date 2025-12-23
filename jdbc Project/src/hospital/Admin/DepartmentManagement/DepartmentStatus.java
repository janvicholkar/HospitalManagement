package hospital.Admin.DepartmentManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.ValidationFolder.InputValidation;

public class DepartmentStatus {
    
    public static void changeDepartmentStatus() {

    System.out.println("\n==================== CHANGE DEPARTMENT STATUS ====================");

    String viewSql = "SELECT department_id, name, floor, status FROM departments";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement viewPs = con.prepareStatement(viewSql);
         ResultSet rs = viewPs.executeQuery()) {

        boolean found = false;

        
        System.out.println("\n+------+----------------------+------------+------------+");
        System.out.printf("| %-4s | %-20s | %-10s | %-10s |%n",
                "ID", "DEPARTMENT NAME", "FLOOR", "STATUS");
        System.out.println("+------+----------------------+------------+------------+");

        
        while (rs.next()) {
            found = true;
            System.out.printf("| %-4d | %-20s | %-10s | %-10s |%n",
                    rs.getInt("department_id"),
                    rs.getString("name"),
                    rs.getString("floor"),
                    rs.getString("status"));
        }

        System.out.println("+------+----------------------+------------+------------+");

        if (!found) {
            System.out.println("No departments found!");
            return;
        }

        Integer deptId =
            InputValidation.getValidIntWithBack(
                "\nEnter Department ID to change status (or type BACK): ");
        if (deptId == null) return;

        String getStatusSql =
            "SELECT status FROM departments WHERE department_id=?";

        PreparedStatement getPs = con.prepareStatement(getStatusSql);
        getPs.setInt(1, deptId);

        ResultSet rsStatus = getPs.executeQuery();

        if (!rsStatus.next()) {
            System.out.println("Department ID not found!");
            return;
        }

        String currentStatus = rsStatus.getString("status");

        String newStatus =
            currentStatus.equalsIgnoreCase("ACTIVE") ? "INACTIVE" : "ACTIVE";

        String updateSql =
            "UPDATE departments SET status=? WHERE department_id=?";

        PreparedStatement updatePs = con.prepareStatement(updateSql);
        updatePs.setString(1, newStatus);
        updatePs.setInt(2, deptId);

        int rows = updatePs.executeUpdate();

        if (rows > 0) {
            System.out.println("\nSTATUS UPDATED SUCCESSFULLY");
            System.out.println("────────────────────────────────────────");
            System.out.println(" Department ID : " + deptId);
            System.out.println(" Old Status    : " + currentStatus);
            System.out.println(" New Status    : " + newStatus);
            System.out.println("────────────────────────────────────────");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
