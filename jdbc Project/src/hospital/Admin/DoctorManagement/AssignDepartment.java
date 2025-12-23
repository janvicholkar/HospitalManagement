package hospital.Admin.DoctorManagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.ValidationFolder.*;

public class AssignDepartment {
    
     public static void assignDoctorToDepartment() {

    System.out.println("\n===================== ASSIGN DOCTOR TO DEPARTMENT ===========================");

    try (Connection con = CreateDB.getConnection()) {

        String doctorSql =
            "SELECT d.doctor_id, u.name, d.specialization " +
            "FROM doctors d " +
            "JOIN users u ON d.user_id = u.user_id " +
            "ORDER BY d.doctor_id";

        PreparedStatement psDoctor = con.prepareStatement(doctorSql);
        ResultSet rsDoctor = psDoctor.executeQuery();

        System.out.println("\n============================== DOCTOR LIST ==============================\n");
        System.out.println("+-----------+-------------------------+----------------------+");
        System.out.printf("| %-9s | %-23s | %-20s |%n",
                "Doctor ID", "Doctor Name", "Specialization");
        System.out.println("+-----------+-------------------------+----------------------+");

        boolean doctorFound = false;

        while (rsDoctor.next()) {
            doctorFound = true;
            System.out.printf("| %-9d | %-23s | %-20s |%n",
                    rsDoctor.getInt("doctor_id"),
                    "Dr. " + rsDoctor.getString("name"),
                    rsDoctor.getString("specialization")
            );
        }

        if (!doctorFound) {
            System.out.printf("| %-55s |%n", "No doctors found");
            System.out.println("+-----------+-------------------------+----------------------+");
            return;
        }

        System.out.println("+-----------+-------------------------+----------------------+");

        String deptListSql =
            "SELECT department_id, name FROM departments WHERE status = 'ACTIVE' ORDER BY department_id";

        PreparedStatement psDept = con.prepareStatement(deptListSql);
        ResultSet rsDept = psDept.executeQuery();

        System.out.println("\n============================ DEPARTMENT LIST ============================\n");
        System.out.println("+---------------+---------------------------+");
        System.out.printf("| %-13s | %-25s |%n", "Department ID", "Department Name");
        System.out.println("+---------------+---------------------------+");

        boolean deptFound = false;

        while (rsDept.next()) {
            deptFound = true;
            System.out.printf("| %-13d | %-25s |%n",
                    rsDept.getInt("department_id"),
                    rsDept.getString("name")
            );
        }

        if (!deptFound) {
            System.out.printf("| %-41s |%n", "No active departments found");
            System.out.println("+---------------+---------------------------+");
            return;
        }

        System.out.println("+---------------+---------------------------+");

        Integer doctorId = InputValidation.getValidIntWithBack(
                "\nEnter Doctor ID from above list: ");
        if (doctorId == null) return;

        Integer deptId = InputValidation.getValidIntWithBack(
                "Enter Department ID from above list: ");
        if (deptId == null) return;

        String checkDoctorSql = "SELECT specialization FROM doctors WHERE doctor_id = ?";
        PreparedStatement checkDoctorPs = con.prepareStatement(checkDoctorSql);
        checkDoctorPs.setInt(1, doctorId);
        ResultSet checkDoctorRs = checkDoctorPs.executeQuery();

        if (!checkDoctorRs.next()) {
            System.out.println("Doctor not found!");
            return;
        }

        String specialization = checkDoctorRs.getString("specialization");

        String checkDeptSql =
            "SELECT name FROM departments WHERE department_id = ? AND status = 'ACTIVE'";
        PreparedStatement checkDeptPs = con.prepareStatement(checkDeptSql);
        checkDeptPs.setInt(1, deptId);
        ResultSet checkDeptRs = checkDeptPs.executeQuery();

        if (!checkDeptRs.next()) {
            System.out.println("Department not found or inactive!");
            return;
        }

        String departmentName = checkDeptRs.getString("name");

        String updateSql =
            "UPDATE doctors SET department_id = ? WHERE doctor_id = ?";
        PreparedStatement ups = con.prepareStatement(updateSql);
        ups.setInt(1, deptId);
        ups.setInt(2, doctorId);

        int rows = ups.executeUpdate();

        if (rows > 0) {

            System.out.println("\n======================== DOCTOR ASSIGNED SUCCESSFULLY =======================\n");

            System.out.println("+-------------+----------------------+----------------------+------------------+");
            System.out.printf("| %-11s | %-20s | %-20s | %-16s |%n",
                    "Doctor ID", "Specialization", "Department", "Department ID");
            System.out.println("+-------------+----------------------+----------------------+------------------+");
            System.out.printf("| %-11d | %-20s | %-20s | %-16d |%n",
                    doctorId,
                    specialization,
                    departmentName,
                    deptId);
            System.out.println("+-------------+----------------------+----------------------+------------------+");
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

} 