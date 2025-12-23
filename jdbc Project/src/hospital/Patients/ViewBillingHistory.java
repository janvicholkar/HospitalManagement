package hospital.Patients;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;

public class ViewBillingHistory {
    
    public static Connection con = CreateDB.getConnection();

   public static void viewMyBillingHistory() {

    if (!CurrentUser.role.equalsIgnoreCase("patient")) {
        System.out.println("ACCESS DENIED! Only PATIENT can view billing history.");
        return;
    }

    try (Connection con = CreateDB.getConnection()) {

        int patientId = -1;

        String pidSql = "SELECT patient_id FROM patients WHERE user_id = ?";
        PreparedStatement psPid = con.prepareStatement(pidSql);
        psPid.setInt(1, CurrentUser.userId);

        ResultSet rsPid = psPid.executeQuery();
        if (rsPid.next()) {
            patientId = rsPid.getInt("patient_id");
        } else {
            System.out.println("Patient record not found!");
            return;
        }

        String sql =
            "SELECT b.bill_id, b.total_amount, b.date, " +
            "pu.name AS patient_name, " +
            "du.name AS doctor_name, " +
            "m.name AS medicine_name, bi.quantity, bi.price " +
            "FROM bills b " +
            "JOIN patients p ON b.patient_id = p.patient_id " +
            "JOIN users pu ON p.user_id = pu.user_id " +
            "LEFT JOIN prescriptions pr ON pr.patient_id = p.patient_id " +
            "LEFT JOIN doctors d ON pr.doctor_id = d.doctor_id " +
            "LEFT JOIN users du ON d.user_id = du.user_id " +
            "LEFT JOIN bill_items bi ON b.bill_id = bi.bill_id " +
            "LEFT JOIN medicines m ON bi.medicine_id = m.medicine_id " +
            "WHERE b.patient_id = ? " +
            "ORDER BY b.date DESC";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, patientId);

        ResultSet rs = ps.executeQuery();

        System.out.println("\n======================= YOUR BILLING HISTORY =======================\n");

        boolean found = false;
        int lastBillId = -1;

        while (rs.next()) {
            found = true;

            int billId = rs.getInt("bill_id");

            // New bill block
            if (billId != lastBillId) {
                System.out.println("--------------------------------------------------");
                System.out.println("Bill ID      : " + billId);
                System.out.println("Patient Name : " + rs.getString("patient_name"));
                System.out.println("Doctor Name  : " +
                        (rs.getString("doctor_name") != null
                                ? "Dr. " + rs.getString("doctor_name")
                                : "N/A"));
                System.out.println("Bill Date    : " + rs.getDate("date"));
                System.out.println("----- TOTAL AMOUNT -----");
                lastBillId = billId;
            }

            if (rs.getString("medicine_name") != null) {
                System.out.println(
                    "• " + rs.getString("medicine_name") +
                    " | Qty: " + rs.getInt("quantity") +
                    " | Price: ₹" + rs.getDouble("price")
                );
            }

            System.out.println("Total Amount : ₹" + rs.getDouble("total_amount"));
        }

        if (!found) {
            System.out.println("No billing records found!");
        }

        System.out.println("\n==============================================================");

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
