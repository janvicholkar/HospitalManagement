package hospital.Admin.BillingManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class DeleteBill {

    public static Connection con = CreateDB.getConnection();
    
    public static void deleteBill() {

    if (!CurrentUser.role.equalsIgnoreCase("admin")) {
        System.out.println("ACCESS DENIED! Only ADMIN can delete bills.");
        return;
    }

    Scanner sc = new Scanner(System.in);

    ViewAllBills.viewAllBills();

    System.out.println("\n==================== DELETE BILL ====================");

    System.out.print("Enter Bill ID to delete (0 to cancel): ");
    int billId;

    try {
        billId = sc.nextInt();
    } catch (Exception e) {
        System.out.println("Invalid input!");
        sc.nextLine();
        return;
    }

    if (billId == 0) {
        System.out.println("Delete cancelled.");
        return;
    }

    sc.nextLine(); 

    System.out.print("Are you sure you want to delete Bill ID "
                       + billId + "? (YES/NO): ");
    String choice = sc.nextLine().trim().toLowerCase();

    if (!choice.equals("yes")) {
        System.out.println("Delete cancelled.");
        return;
    }

    String sql = "DELETE FROM bills WHERE bill_id = ?";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, billId);
        int rows = ps.executeUpdate();

        if (rows > 0) {
            System.out.println("Bill deleted successfully!");
        } else {
            System.out.println("Bill ID not found!");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
