package hospital.Admin.InventoryManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class DeleteMedicine {
    
     public static Connection con = CreateDB.getConnection();

    public static void deleteMedicine() {

    if (!CurrentUser.role.equalsIgnoreCase("admin")) {
        System.out.println("ACCESS DENIED! Only ADMIN can delete medicines.");
        return;
    }

    System.out.println("\n========================= MEDICINE LIST ============================");

    String showSql = "SELECT medicine_id, name, price FROM medicines";
    String deleteSql = "DELETE FROM medicines WHERE medicine_id = ?";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement showPs = con.prepareStatement(showSql);
         ResultSet rs = showPs.executeQuery()) {

        boolean found = false;

        System.out.println("ID\tNAME\t\tPRICE");
        System.out.println("--------------------------------------");

        while (rs.next()) {
            found = true;
            System.out.println(
                rs.getInt("medicine_id") + "\t" +
                rs.getString("name") + "\t\t" +
                rs.getDouble("price")
            );
        }

        if (!found) {
            System.out.println("No medicines available!");
            return;
        }

        Scanner sc = new Scanner(System.in);
        System.out.print("\nEnter Medicine ID to delete (type 'back' to return): ");
        String input = sc.nextLine().trim();

        if (input.equalsIgnoreCase("back")) {
            return;
        }

        int medicineId;
        try {
            medicineId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Enter Medicine ID or 'back'.");
            return;
        }

        System.out.print("Are you sure you want to delete this medicine? (Y/N): ");
        char confirm = sc.next().charAt(0);

        if (confirm != 'Y' && confirm != 'y') {
            System.out.println("Delete operation cancelled.");
            return;
        }

        PreparedStatement deletePs = con.prepareStatement(deleteSql);
        deletePs.setInt(1, medicineId);

        int rows = deletePs.executeUpdate();

        if (rows > 0) {
            System.out.println("MEDICINE DELETED SUCCESSFULLY!");
        } else {
            System.out.println("Medicine ID not found!");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
