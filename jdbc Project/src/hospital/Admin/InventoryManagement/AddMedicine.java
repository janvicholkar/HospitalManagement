package hospital.Admin.InventoryManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;
import hospital.ValidationFolder.InputValidation;

public class AddMedicine {

    public static Connection con = CreateDB.getConnection();
      
    public static void addMedicine() {

    if (!CurrentUser.role.equalsIgnoreCase("admin")) {
        System.out.println("ACCESS DENIED! Only ADMIN can add medicines.");
        return;
    }

    System.out.println("\n======================== ADD MEDICINE ===========================");

    String name = InputValidation.getNameInput("Enter Medicine Name: ");
    if (name == null) return;

    Integer stock =
        InputValidation.getValidIntWithBack("Enter Stock Quantity: ");
    if (stock == null) return;

    Double price = null;
    Scanner sc = new Scanner(System.in);

    while (true) {
        System.out.print("Enter Price: ");
        try {
            price = sc.nextDouble();

            if (price <= 0) {
                System.out.println("Price must be greater than 0!");
                continue;
            }
            break;

        } catch (Exception e) {
            System.out.println("Invalid price! Enter numbers only.");
            sc.nextLine();
        }
    }

    String sql =
        "INSERT INTO medicines(name, stock, price) VALUES (?,?,?)";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, name);
        ps.setInt(2, stock);
        ps.setDouble(3, price);

        int rows = ps.executeUpdate();

        if (rows > 0) {

            System.out.println("MEDICINE ADDED SUCCESSFULLY!\n");

            System.out.println("┌──────────────────────┬──────────────┬──────────────┐");
            System.out.printf ("│ %-20s │ %-12s │ %-12s │%n",
                                "MEDICINE NAME", "STOCK", "PRICE (₹)");
            System.out.println("├──────────────────────┼──────────────┼──────────────┤");
            System.out.printf ("│ %-20s │ %-12d │ %-12.2f │%n",
                                name, stock, price);
            System.out.println("└──────────────────────┴──────────────┴──────────────┘");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}


