package hospital.Admin.DoctorManagement;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.ValidationFolder.*;

public class UpdateDoctor{
   
     public static void updateDoctorDetails() {

    System.out.println("\n========================== UPDATE DOCTOR DETAILS ============================");

    try (Connection con = CreateDB.getConnection()) {

        String listSql =
            "SELECT d.doctor_id, d.user_id, u.name AS doctor_name, " +
            "d.specialization, d.experience, d.department_id, " +
            "dep.name AS department_name " +
            "FROM doctors d " +
            "JOIN users u ON d.user_id = u.user_id " +
            "LEFT JOIN departments dep ON d.department_id = dep.department_id " +
            "ORDER BY d.doctor_id";

        PreparedStatement psList = con.prepareStatement(listSql);
        ResultSet rsList = psList.executeQuery();

        System.out.println("\n========================= DOCTOR LIST =========================\n");
        System.out.println("+-----------+----------------------+---------+----------------------+------------+---------------+----------------------+");
        System.out.printf("| %-9s | %-20s | %-7s | %-20s | %-10s | %-13s | %-20s |%n",
                "Doctor ID", "Doctor Name", "User ID",
                "Specialization", "Experience",
                "Department ID", "Department Name");
        System.out.println("+-----------+----------------------+---------+----------------------+------------+---------------+----------------------+");

        boolean found = false;

        while (rsList.next()) {
            found = true;
            System.out.printf("| %-9d | %-20s | %-7d | %-20s | %-10d | %-13d | %-20s |%n",
                    rsList.getInt("doctor_id"),
                    "Dr. " + rsList.getString("doctor_name"),
                    rsList.getInt("user_id"),
                    rsList.getString("specialization"),
                    rsList.getInt("experience"),
                    rsList.getInt("department_id"),
                    rsList.getString("department_name")
            );
        }

        if (!found) {
            System.out.printf("| %-123s |%n", "No doctors found");
            System.out.println("+-----------+----------------------+---------+----------------------+------------+---------------+----------------------+");
            return;
        }

        System.out.println("+-----------+----------------------+---------+----------------------+------------+---------------+----------------------+");

        Integer doctorId =
            InputValidation.getValidIntWithBack("\nEnter Doctor ID to update: ");
        if (doctorId == null) return;

        String checkDoctor = "SELECT * FROM doctors WHERE doctor_id = ?";
        PreparedStatement psCheck = con.prepareStatement(checkDoctor);
        psCheck.setInt(1, doctorId);

        ResultSet drs = psCheck.executeQuery();
        if (!drs.next()) {
            System.out.println("Doctor not found!");
            return;
        }

        String specialization =
            InputValidation.getNameInput("Enter New Specialization: ");
        if (specialization == null) return;

        Integer experience =
            InputValidation.getValidIntWithBack("Enter Experience (years): ");
        if (experience == null) return;

        Integer deptId =
            InputValidation.getValidIntWithBack("Enter New Department ID: ");
        if (deptId == null) return;

        String updateSql =
            "UPDATE doctors SET specialization=?, experience=?, department_id=? " +
            "WHERE doctor_id=?";

        PreparedStatement ups = con.prepareStatement(updateSql);
        ups.setString(1, specialization.toLowerCase());
        ups.setInt(2, experience);
        ups.setInt(3, deptId);
        ups.setInt(4, doctorId);

        int rows = ups.executeUpdate();

        if (rows > 0) {
            
System.out.println("\n=========================== DOCTOR UPDATED SUCCESSFULLY ===========================\n");

System.out.println("┌────────────────────┬────────────────────────────┐");
System.out.printf ("│ %-18s │ %-26s │%n", "Field", "Value");
System.out.println("├────────────────────┼────────────────────────────┤");

System.out.printf ("│ %-18s │ %-26d │%n", "Doctor ID", doctorId);
System.out.printf ("│ %-18s │ %-26s │%n", "Specialization", specialization);
System.out.printf ("│ %-18s │ %-26s │%n", "Experience", experience + " years");
System.out.printf ("│ %-18s │ %-26d │%n", "Department ID", deptId);

System.out.println("└────────────────────┴────────────────────────────┘");

        } else {
            System.out.println("Update failed!");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

}