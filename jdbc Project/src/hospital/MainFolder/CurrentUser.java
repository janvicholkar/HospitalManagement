package hospital.MainFolder;

public class CurrentUser {
     public static int userId;
    public static String role;
    public static String name;
    public static String phone;
    public static int patientId;
    public static int doctorId;

    public static void clear() {
        userId = 0;
        role = null;
        name = null;
        phone = null;
        patientId = 0;
        doctorId = 0;
        
    }
}
