package hospital.MainFolder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hospital.DBConnection.CreateDB;
import hospital.ValidationFolder.InputValidation;

public class AdminLogin {

    public static Connection con = CreateDB.getConnection();
    
     public static void login() {

    System.out.println("\n============================  ADMIN LOGIN PAGE ===============================");

    String selectedRole = SelectedRole.role;

    if (selectedRole == null) {
        System.out.println("Role not selected!");
        Main.Main1();
        return;
    }

    System.out.println("LOGIN AS : " + selectedRole.toUpperCase());

    String email = InputValidation.getEmailInput("Enter Email : ");
    if (email == null) return;

    String password = InputValidation.getPasswordInput2("Enter Password : ");
    if (password == null) return; 
    else {
         System.out.println();
    }

    String sql =
        "SELECT * FROM users WHERE email=? AND password=? AND role=?";

    try (Connection con = CreateDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, email);
        ps.setString(2, password);
        ps.setString(3, selectedRole);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            int userId  = rs.getInt("user_id");
            String name = rs.getString("name");

            CurrentUser.userId = userId;
            CurrentUser.name   = name;
            CurrentUser.role   = selectedRole;

            System.out.println("LOGIN SUCCESSFUL!");
            System.out.println("=========================== User Details ==============================");
            System.out.println(" USER ID : " + userId);
            System.out.println(" NAME    : " + name);
            System.out.println(" ROLE    : " + selectedRole);
            System.out.println("------------------------------------------------------------------------");

            openRoleMenu(selectedRole);

        } else {

            System.out.println("ACCESS DENIED!");
            System.out.println("Email/Password is NOT valid for role: "
                               + selectedRole.toUpperCase());
            System.out.println("You cannot login with a different role.\n");

            System.out.println("1. Try Again");
            System.out.println("2. Back to Main Menu");
            System.out.println("-------------------------------------------------------------------------");

            Integer ch =
                InputValidation.getValidIntWithBack("Enter choice: ");
            if (ch == null) return;

            if (ch == 1) {
                login();
            } else {
                Main.Main1();
            }
        }

    } catch (SQLException e) {
        System.out.println("SQL ERROR: " + e.getMessage());
    }
}

     static void openRoleMenu(String role) {

        switch (role.toLowerCase()) {

            case "admin":
                Main.admin();     
                break;

            case "doctor":
                Main.doctor();    
                break;

            case "patient":
                Main.patient();   
                break;

            default:
                System.out.println("Unknown Role Found!");
                Main.Main1();
        }
    }
}
