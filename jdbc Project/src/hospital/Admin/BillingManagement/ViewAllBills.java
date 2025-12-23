package hospital.Admin.BillingManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;
import hospital.ValidationFolder.InputValidation;

public class ViewAllBills {
    
     public static Connection con = CreateDB.getConnection();

     public static void viewAllBills() {

    if (!CurrentUser.role.equalsIgnoreCase("admin")) {
        System.out.println("ACCESS DENIED! Only ADMIN can view bills.");
        return;
    }

    String sql =
        "SELECT b.bill_id, b.patient_id, u.name AS patient_name, " +
        "b.total_amount, b.date " +
        "FROM bills b " +
        "JOIN patients p ON b.patient_id = p.patient_id " +
        "JOIN users u ON p.user_id = u.user_id " +
        "ORDER BY b.date DESC";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        System.out.println("\n==========================================================================");
        System.out.println("                         ALL GENERATED BILLS                              ");
        System.out.println("==========================================================================");
        System.out.printf("%-8s %-12s %-20s %-15s %-15s%n",
                          "Bill ID", "Patient ID", "Patient Name", "Amount (₹)", "Date");
        System.out.println("--------------------------------------------------------------------------");

        boolean found = false;

        while (rs.next()) {
            found = true;
            System.out.printf("%-8d %-12d %-20s %-15.2f %-15s%n",
                              rs.getInt("bill_id"),
                              rs.getInt("patient_id"),
                              rs.getString("patient_name"),
                              rs.getDouble("total_amount"),
                              rs.getDate("date"));
        }

        if (!found) {
            System.out.println("No bills found.");
        }

        System.out.println("==========================================================================");

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
