package hospital.MainFolder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import hospital.DBConnection.CreateDB;
import hospital.ValidationFolder.InputValidation;

public class Register {
     
    public static void register() {

    System.out.println("\n================= PATIENT REGISTRATION =================");

    String name = InputValidation.getNameInput("Enter Name: ");
    if (name == null) return;

    String email = InputValidation.getEmailInput("Enter Email: ");
    if (email == null) return;

    String password = InputValidation.getPasswordInput("Enter Password: ");
    if (password == null) return;

    Integer age =
        InputValidation.getValidIntWithBack("Enter Age: ");
    if (age == null) return;

    System.out.print("Enter Blood Group: ");
    Scanner sc = new Scanner(System.in);
    String bloodGroup = sc.nextLine();

    System.out.print("Enter Address: ");
    String address = sc.nextLine();

    System.out.print("Enter Phone Number: ");
    String phone = sc.nextLine();

    Connection con = null;
    PreparedStatement userPs = null;
    PreparedStatement patientPs = null;
    ResultSet rs = null;

    try {
        con = CreateDB.getConnection();
        con.setAutoCommit(false);  

        String userSql =
            "INSERT INTO users(name, email, password, role) VALUES (?,?,?,?)";

        userPs = con.prepareStatement(
            userSql, java.sql.Statement.RETURN_GENERATED_KEYS);

        userPs.setString(1, name);
        userPs.setString(2, email);
        userPs.setString(3, password);
        userPs.setString(4, "patient");

        userPs.executeUpdate();

        rs = userPs.getGeneratedKeys();
        if (!rs.next()) {
            con.rollback();
            System.out.println("User creation failed!");
            return;
        }

        int userId = rs.getInt(1);

        String patientSql =
            "INSERT INTO patients(user_id, age, blood_group, address, phone) " +
            "VALUES (?,?,?,?,?)";

        patientPs = con.prepareStatement(patientSql);

        patientPs.setInt(1, userId);
        patientPs.setInt(2, age);
        patientPs.setString(3, bloodGroup);
        patientPs.setString(4, address);
        patientPs.setString(5, phone);

        patientPs.executeUpdate();

        con.commit();   

        System.out.println("PATIENT REGISTERED SUCCESSFULLY!");
        System.out.println("-------------------------------------------------------");
        System.out.println(" User ID     : " + userId);
        System.out.println(" Name        : " + name);
        System.out.println(" Email       : " + email);
        System.out.println(" Age         : " + age);
        System.out.println(" Blood Group : " + bloodGroup);
        System.out.println(" Phone       : " + phone);
        System.out.println("-------------------------------------------------------");
        System.out.println("Please login to continue.");

    } catch (SQLException e) {
        try {
            if (con != null) con.rollback();   
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        System.out.println("SQL ERROR: " + e.getMessage());

    } finally {
        try {
            if (rs != null) rs.close();
            if (userPs != null) userPs.close();
            if (patientPs != null) patientPs.close();
            if (con != null) con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}


 public static void patientMenu() {

    while (true) {
        System.out.println("\n========================== PATIENT MENU =========================");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Back");
        System.out.println("===================================================================");

        Integer ch = InputValidation.getValidIntWithBack("Enter choice: ");
        if (ch == null) return;

        switch (ch) {

            case 1:
                register();   
                break;

            case 2:
                login.login();
                break;

            case 3:
              Main.Main1();
                return;

            default:
                System.out.println("Invalid option!");
                break;
        }
    }
}

}


