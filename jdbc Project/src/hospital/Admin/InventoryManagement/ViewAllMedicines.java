package hospital.Admin.InventoryManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;

public class ViewAllMedicines {
    
    public static Connection con = CreateDB.getConnection();

    public static void viewAllMedicines() {

    System.out.println("\n=========================== VIEW ALL MEDICINES ============================\n");

    String sql =
        "SELECT medicine_id, name, stock, price FROM medicines ORDER BY medicine_id";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        boolean found = false;

        System.out.println("┌──────────────┬────────────────────┬──────────────┬──────────────┐");
        System.out.printf ("│ %-12s │ %-18s │ %-12s │ %-12s │%n",
                            "Medicine ID", "Medicine Name", "Stock", "Price");
        System.out.println("├──────────────┼────────────────────┼──────────────┼──────────────┤");

        while (rs.next()) {
            found = true;

            int id = rs.getInt("medicine_id");
            String name = rs.getString("name");
            int stock = rs.getInt("stock");
            double price = rs.getDouble("price");

            System.out.printf ("│ %-12d │ %-18s │ %-12d │ ₹%-11.2f │%n",
                                id, name, stock, price);
        }

        if (!found) {
            System.out.printf ("│ %-60s │%n", "No medicines found!");
        }

        System.out.println("└──────────────┴────────────────────┴──────────────┴──────────────┘");

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
