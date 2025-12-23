package hospital.ValidationFolder;

import java.util.Scanner;

public class InputValidation {
    private static Scanner sc = new Scanner(System.in);


    public static String getNameInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = sc.nextLine().trim();

            if (name.equalsIgnoreCase("back"))
                return null;

            if (name.length() <= 3 || !name.matches("[a-zA-Z ]+")) {
                System.out.println(" Invalid Name! Only letters allowed & min 2 characters.");
                continue;
            }
            return name;
        }
    }

    public static String getEmailInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String email = sc.nextLine().trim();

            if (email.equalsIgnoreCase("back"))
                return null;

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                System.out.println(" Invalid Email! Enter correct format like abc@gmail.com");
                continue;
            }
            return email;
        }
    }

    public static String getPasswordInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String pass = sc.nextLine().trim();

            if (pass.equalsIgnoreCase("back"))
                return null;

            if (pass.length() < 4 || pass.contains(" ")) {
                System.out.println(" Weak password! Minimum  4 chars required, no spaces.");
                continue;
            }
            return pass;
        }
    }
    
public static String getRoleInput(String prompt) {
    while (true) {
        System.out.print(prompt);
        String role = sc.nextLine().trim().toLowerCase();

        if (role.equalsIgnoreCase("back"))
            return null;

        if (!(role.equals("admin") || role.equals("doctor") || role.equals("patient"))) {
            System.out.println(" Invalid Role! Only 'admin', 'doctor', or 'patient' allowed.");
            continue;
        }

        return role;
    }
}   

   public static Integer getValidIntWithBack(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            if (input.equalsIgnoreCase("back")) {
                return null;
            }

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(" Invalid number! Please enter a valid integer or type 'back' to return.");
            }
        }
    }

    public static String getStringInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = sc.nextLine().trim();

            if (name.equalsIgnoreCase("back"))
                return null;

            if (name.length() <= 3 || !name.matches("[a-zA-Z ]+")) {
                System.out.println(" Invalid Name! Only letters allowed & min 3 characters.");
                continue;
            }
            return name;
        }
    }

     public static String getPasswordInput2(String prompt) {
        while (true) {
            System.out.print(prompt);
            String pass = sc.nextLine().trim();

            if (pass.equalsIgnoreCase("back"))
                return null;

            if (pass.length() < 4 || pass.contains(" ")) {
                System.out.println("Your Password is incorrect. Please Enter Valid Password");
                continue;
            }
            return pass;
        }
    }

     public static void exitProgram() {
    System.out.println("\n============================================");
    System.out.println("     THANK YOU FOR USING HMS");
    System.out.println("==============================================");
    System.exit(0);
}

}
