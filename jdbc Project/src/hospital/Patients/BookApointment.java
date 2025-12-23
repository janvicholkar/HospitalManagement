package hospital.Patients;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.MainFolder.CurrentUser;
import hospital.ValidationFolder.InputValidation;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.sql.Statement;


public class BookApointment {
      
  public static void BookApointment() {

    if (!CurrentUser.role.equalsIgnoreCase("patient")) {
        System.out.println("ACCESS DENIED! Only PATIENT can book appointments.");
        return;
    }

    Scanner sc = new Scanner(System.in);

    int doctorId = 0;
    LocalDate apptDate;
    LocalTime apptTime;

    try (Connection con = CreateDB.getConnection()) {

        String doctorListSql =
            "SELECT d.doctor_id, u.name, d.specialization " +
            "FROM doctors d " +
            "JOIN users u ON d.user_id = u.user_id";

        PreparedStatement psList = con.prepareStatement(doctorListSql);
        ResultSet rsList = psList.executeQuery();

        System.out.println("\n============================== DOCTOR LIST ==============================\n");

        System.out.println(
"┌───────────┬────────────────────┬────────────────────┐");
        System.out.printf(
"│ %-9s │ %-18s │ %-18s │%n",
"Doctor ID", "Doctor Name", "Specialization");
        System.out.println(
"├───────────┼────────────────────┼────────────────────┤");

        boolean foundDoctor = false;

        while (rsList.next()) {
            foundDoctor = true;

            System.out.printf(
"│ %-9d │ %-18s │ %-18s │%n",
                rsList.getInt("doctor_id"),
                "Dr. " + rsList.getString("name"),
                rsList.getString("specialization")
            );
        }

        if (!foundDoctor) {
            System.out.println("│ No doctors found                                      │");
            System.out.println("└──────────────────────────────────────────────────────┘");
            return;
        }

        System.out.println(
"└───────────┴────────────────────┴────────────────────┘");


        System.out.println("\n========================= BOOK APPOINTMENT ==========================");

        System.out.print("Enter Doctor ID from above list: ");
        doctorId = sc.nextInt();

        System.out.print("Enter Date (YYYY-MM-DD): ");
        apptDate = LocalDate.parse(sc.next());

        System.out.print("Enter Appointment Hour (0-23): ");
        int hour = sc.nextInt();

        System.out.print("Enter Appointment Minute (0-59): ");
        int minute = sc.nextInt();

        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            System.out.println("Invalid time!");
            return;
        }

        apptTime = LocalTime.of(hour, minute);

        String patientSql =
            "SELECT patient_id FROM patients WHERE user_id = ?";

        PreparedStatement psPatient = con.prepareStatement(patientSql);
        psPatient.setInt(1, CurrentUser.userId);

        ResultSet rsPatient = psPatient.executeQuery();
        if (!rsPatient.next()) {
            System.out.println("Patient profile not found!");
            return;
        }

        int patientId = rsPatient.getInt("patient_id");

        String checkSql =
            "SELECT 1 FROM appointments " +
            "WHERE doctor_id = ? AND date = ? AND time = ?";

        PreparedStatement psCheck = con.prepareStatement(checkSql);
        psCheck.setInt(1, doctorId);
        psCheck.setObject(2, apptDate);
        psCheck.setObject(3, apptTime);

        ResultSet rsCheck = psCheck.executeQuery();
        if (rsCheck.next()) {
            System.out.println("This time slot is already booked!");
            return;
        }

        String insertSql =
            "INSERT INTO appointments (doctor_id, patient_id, date, time, status) " +
            "VALUES (?, ?, ?, ?, 'PENDING')";

        PreparedStatement psInsert =
            con.prepareStatement(insertSql, java.sql.Statement.RETURN_GENERATED_KEYS);

        psInsert.setInt(1, doctorId);
        psInsert.setInt(2, patientId);
        psInsert.setObject(3, apptDate);
        psInsert.setObject(4, apptTime);

        psInsert.executeUpdate();

        ResultSet rsKey = psInsert.getGeneratedKeys();
        int apptId = 0;
        if (rsKey.next()) apptId = rsKey.getInt(1);

        System.out.println("\n============================ APPOINTMENT BOOKED ===========================\n");

        System.out.println("┌──────────────┬──────────────────────┐");
        System.out.printf ("│ %-12s │ %-20s │%n", "Field", "Value");
        System.out.println("├──────────────┼──────────────────────┤");
        System.out.printf ("│ %-12s │ %-20d │%n", "Appt ID", apptId);
        System.out.printf ("│ %-12s │ %-20s │%n", "Patient", CurrentUser.name);
        System.out.printf ("│ %-12s │ %-20d │%n", "Doctor ID", doctorId);
        System.out.printf ("│ %-12s │ %-20s │%n", "Date", apptDate);
        System.out.printf ("│ %-12s │ %-20s │%n", "Time", apptTime);
        System.out.printf ("│ %-12s │ %-20s │%n", "Status", "PENDING");
        System.out.println("└──────────────┴──────────────────────┘");

    } catch (Exception e) {
        System.out.println("ERROR: " + e.getMessage());
    }
}

}



