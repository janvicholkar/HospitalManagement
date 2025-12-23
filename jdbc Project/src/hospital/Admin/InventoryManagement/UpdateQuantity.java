package hospital.Admin.InventoryManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;
import hospital.ValidationFolder.InputValidation;

public class UpdateQuantity {

    public static Connection con = CreateDB.getConnection();
    
    public static void updateMedicineQuantity() {

    if (!CurrentUser.role.equalsIgnoreCase("admin")) {
        System.out.println("ACCESS DENIED! Only ADMIN can update medicine quantity.");
        return;
    }

    System.out.println("\n======================== MEDICINE STOCK LIST ========================\n");

    try (Connection con = CreateDB.getConnection()) {

        String listSql = "SELECT medicine_id, name, stock FROM medicines ORDER BY medicine_id";
        PreparedStatement psList = con.prepareStatement(listSql);
        ResultSet rsList = psList.executeQuery();

        System.out.println("┌──────────────┬────────────────────┬────────────────┐");
        System.out.printf("│ %-12s │ %-18s │ %-14s │%n",
                "Medicine ID", "Medicine Name", "Current Stock");
        System.out.println("├──────────────┼────────────────────┼────────────────┤");

        boolean found = false;
        while (rsList.next()) {
            found = true;
            System.out.printf("│ %-12d │ %-18s │ %-14d │%n",
                    rsList.getInt("medicine_id"),
                    rsList.getString("name"),
                    rsList.getInt("stock"));
        }

        if (!found) {
            System.out.println("│ No medicines found                               │");
            System.out.println("└────────────────────────────────────────────────┘");
            return;
        }

        System.out.println("└──────────────┴────────────────────┴────────────────┘");

        Integer medicineId =
            InputValidation.getValidIntWithBack("\nEnter Medicine ID to update: ");
        if (medicineId == null) return;

        Integer addStock =
            InputValidation.getValidIntWithBack("Enter Quantity to ADD: ");
        if (addStock == null) return;

        if (addStock <= 0) {
            System.out.println("Quantity must be greater than 0!");
            return;
        }
        
        String checkSql =
            "SELECT name, stock FROM medicines WHERE medicine_id = ?";
        PreparedStatement cps = con.prepareStatement(checkSql);
        cps.setInt(1, medicineId);
        ResultSet rs = cps.executeQuery();

        if (!rs.next()) {
            System.out.println("Medicine not found!");
            return;
        }

        String name = rs.getString("name");
        int oldStock = rs.getInt("stock");
        int newStock = oldStock + addStock;

        String updateSql =
            "UPDATE medicines SET stock = ? WHERE medicine_id = ?";
        PreparedStatement ups = con.prepareStatement(updateSql);
        ups.setInt(1, newStock);
        ups.setInt(2, medicineId);

        int rows = ups.executeUpdate();

        if (rows > 0) {

            System.out.println("\n MEDICINE STOCK UPDATED SUCCESSFULLY!\n");

            System.out.println("┌──────────────┬────────────────────┬──────────────┬──────────────┐");
            System.out.printf("│ %-12s │ %-18s │ %-12s │ %-12s │%n",
                    "Medicine ID", "Medicine Name", "Old Stock", "New Stock");
            System.out.println("├──────────────┼────────────────────┼──────────────┼──────────────┤");
            System.out.printf("│ %-12d │ %-18s │ %-12d │ %-12d │%n",
                    medicineId, name, oldStock, newStock);
            System.out.println("└──────────────┴────────────────────┴──────────────┴──────────────┘");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
