package hospital.Admin.BillingManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;
import hospital.ValidationFolder.InputValidation;

public class GenerateBill {

    public static Connection con = CreateDB.getConnection();

    public static void generateBill() {

    if (!CurrentUser.role.equalsIgnoreCase("admin")) {
        System.out.println("ACCESS DENIED! Only ADMIN can generate bills.");
        return;
    }

    Scanner sc = new Scanner(System.in);

    try (Connection con = CreateDB.getConnection()) {

        String apptSql =
            "SELECT a.appointment_id, u1.name AS patient_name, u2.name AS doctor_name " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id = p.patient_id " +
            "JOIN users u1 ON p.user_id = u1.user_id " +
            "JOIN doctors d ON a.doctor_id = d.doctor_id " +
            "JOIN users u2 ON d.user_id = u2.user_id " +
            "WHERE a.status='APPROVED'";

        ResultSet ars = con.prepareStatement(apptSql).executeQuery();

        System.out.println("\n============= APPROVED APPOINTMENTS =============\n");
        System.out.println("┌──────────┬──────────────────┬──────────────────┐");
        System.out.printf ("│ %-8s │ %-16s │ %-16s │%n",
                            "Appt ID", "Patient Name", "Doctor Name");
        System.out.println("├──────────┼──────────────────┼──────────────────┤");

        boolean found = false;
        while (ars.next()) {
            found = true;
            System.out.printf ("│ %-8d │ %-16s │ %-16s │%n",
                    ars.getInt("appointment_id"),
                    ars.getString("patient_name"),
                    "Dr. " + ars.getString("doctor_name"));
        }

        if (!found) {
            System.out.println("No approved appointments.");
            return;
        }

        System.out.println("└──────────┴──────────────────┴──────────────────┘");

        Integer appointmentId =
            InputValidation.getValidIntWithBack("\nEnter Appointment ID: ");
        if (appointmentId == null) return;


        String presSql =
            "SELECT medicine_list FROM prescriptions WHERE appointment_id=?";

        PreparedStatement pps = con.prepareStatement(presSql);
        pps.setInt(1, appointmentId);
        ResultSet prs = pps.executeQuery();

        if (!prs.next()) {
            System.out.println("Prescription not added yet for this appointment!");
            System.out.println("Please ask doctor to add prescription first.");
            return;
        }

        String medicineList = prs.getString("medicine_list");

        if (medicineList == null || medicineList.trim().isEmpty()) {
            System.out.println("Prescription is NULL / empty!");
            System.out.println("Billing cannot be generated.");
            return;
        }

        String infoSql =
            "SELECT u1.name AS patient_name, u2.name AS doctor_name, p.patient_id " +
            "FROM appointments a " +
            "JOIN patients p ON a.patient_id=p.patient_id " +
            "JOIN users u1 ON p.user_id=u1.user_id " +
            "JOIN doctors d ON a.doctor_id=d.doctor_id " +
            "JOIN users u2 ON d.user_id=u2.user_id " +
            "WHERE a.appointment_id=?";

        PreparedStatement ips = con.prepareStatement(infoSql);
        ips.setInt(1, appointmentId);
        ResultSet irs = ips.executeQuery();
        irs.next();

        int patientId = irs.getInt("patient_id");
        String patientName = irs.getString("patient_name");
        String doctorName = irs.getString("doctor_name");

        double totalAmount = 0;
        StringBuilder billDetails = new StringBuilder();

        String[] meds = medicineList.split(",");

        for (String m : meds) {

            String[] parts = m.trim().split("-");
            String medName = parts[0].trim();

            String qtyStr = parts[1].replaceAll("[^0-9]", "");
            int qty = Integer.parseInt(qtyStr);

            String priceSql =
                "SELECT price FROM medicines WHERE LOWER(name)=?";

            PreparedStatement mps = con.prepareStatement(priceSql);
            mps.setString(1, medName.toLowerCase());
            ResultSet mrs = mps.executeQuery();

            if (!mrs.next()) continue;

            double price = mrs.getDouble("price");
            double amount = price * qty;
            totalAmount += amount;

            billDetails.append(
                medName + " x" + qty + " = ₹" +
                String.format("%.2f", amount) + "\n"
            );
        }

        String billSql =
            "INSERT INTO bills(patient_id, total_amount, date) VALUES (?,?,CURDATE())";

        PreparedStatement bps = con.prepareStatement(billSql);
        bps.setInt(1, patientId);
        bps.setDouble(2, totalAmount);
        bps.executeUpdate();

        System.out.println("\n==================== FINAL BILL ====================");
        System.out.println("Patient Name : " + patientName);
        System.out.println("Doctor Name  : Dr. " + doctorName);
        System.out.println("Appointment  : " + appointmentId);
        System.out.println("--------------------------------------------------");
        System.out.println("Medicines:");
        System.out.println(billDetails);
        System.out.println("--------------------------------------------------");
        System.out.println("TOTAL AMOUNT : ₹" + String.format("%.2f", totalAmount));
        System.out.println("BILL DATE    : " + java.time.LocalDate.now());
        System.out.println("===================================================");

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}
