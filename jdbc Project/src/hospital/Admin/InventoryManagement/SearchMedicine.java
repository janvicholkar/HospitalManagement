package hospital.Admin.InventoryManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;

public class SearchMedicine {
    
    public static Connection con = CreateDB.getConnection();

    public static void searchMedicine() {

    System.out.println("\n================= SEARCH MEDICINE =================");

    Scanner sc = new Scanner(System.in);
    System.out.print("Enter Medicine ID or Medicine Name: ");
    String input = sc.nextLine().trim();

    String sql =
        "SELECT medicine_id, name, stock, price FROM medicines " +
        "WHERE medicine_id = ? OR LOWER(name) LIKE ?";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        try {
            ps.setInt(1, Integer.parseInt(input));
        } catch (NumberFormatException e) {
            ps.setInt(1, -1);
        }

        ps.setString(2, "%" + input.toLowerCase() + "%");

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        System.out.println("\n┌─────────────┬────────────────────┬──────────┬────────────┐");
        System.out.printf ("│ %-11s │ %-18s │ %-8s │ %-10s │%n",
                            "Medicine ID", "Medicine Name", "Stock", "Price");
        System.out.println("├─────────────┼────────────────────┼──────────┼────────────┤");

        while (rs.next()) {
            found = true;

            System.out.printf ("│ %-11d │ %-18s │ %-8d │ ₹%-9.2f │%n",
                                rs.getInt("medicine_id"),
                                rs.getString("name"),
                                rs.getInt("stock"),
                                rs.getDouble("price"));
        }

        if (found) {
            System.out.println("└─────────────┴────────────────────┴──────────┴────────────┘");
        } else {
            System.out.println("No medicine found!");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
