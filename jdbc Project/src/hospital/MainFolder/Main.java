package hospital.MainFolder;

import java.sql.Connection;
import java.util.Scanner;

import hospital.Admin.BillingManagement.DeleteBill;
import hospital.Admin.BillingManagement.GenerateBill;
import hospital.Admin.BillingManagement.ViewAllBills;
import hospital.Admin.DepartmentManagement.AddDepartment;
import hospital.Admin.DepartmentManagement.DepartmentStatus;
import hospital.Admin.DepartmentManagement.ViewDepartment;
import hospital.Doctors.AddDiagnosisReport;
import hospital.Doctors.AddPrescription;
import hospital.Doctors.ApproveRejectAppointment;
import hospital.Doctors.UpdatePatientMedicalHistory;
import hospital.Doctors.ViewDoctorsAppointment;
import hospital.Doctors.ViewTodaysApointment;
import hospital.Patients.BookApointment;
import hospital.Patients.ViewAppointmentStatus;
import hospital.Patients.ViewAvailableDoctors;
import hospital.Patients.ViewBillingHistory;
import hospital.Patients.ViewPrescription;
import hospital.Admin.DoctorManagement.AssignDepartment;
import hospital.Admin.DoctorManagement.UpdateDoctor;
import hospital.Admin.DoctorManagement.addDoctor;
import hospital.Admin.DoctorManagement.viewAllDotors;
import hospital.Admin.InventoryManagement.AddMedicine;
import hospital.Admin.InventoryManagement.DeleteMedicine;
import hospital.Admin.InventoryManagement.SearchMedicine;
import hospital.Admin.InventoryManagement.UpdateQuantity;
import hospital.Admin.InventoryManagement.ViewAllMedicines;
import hospital.DBConnection.CreateDB;
import hospital.ValidationFolder.InputValidation;

public class Main {

    public static Connection con = CreateDB.getConnection();

     static final Scanner sc = new Scanner(System.in);
    public static void main(String[] args) {
        CreateDB.getConnection();  
        Main.Main1();

    }
  
        public static void Main1() {

    while (true) {

        System.out.println("\n===================== HOSPITAL MANAGEMENT SYSTEM =======================");
        System.out.println("1. Admin");
        System.out.println("2. Doctor");
        System.out.println("3. Patient");
        System.out.println("4. Exit");
        System.out.println("---------------------------------------------------------------------------");

        Integer ch = InputValidation.getValidIntWithBack("Enter choice: ");
        if (ch == null) return;

        switch (ch) {

            case 1:
                SelectedRole.role = "admin";
                AdminLogin.login();
                break;

            case 2:
                SelectedRole.role = "doctor";
                login.login();
                break;

            case 3:
                SelectedRole.role = "patient";
                Register.patientMenu();
                break;

            case 4:
                InputValidation.exitProgram();
                break;

            default:
                System.out.println("Invalid option!");
                break;
        }
    }
}


         public static void admin() {

        while (true) {
            System.out.println("\n========================== ADMIN MENU ===========================");
            System.out.println("1. Manage Doctors");
            System.out.println("2. Manage Departments");
            System.out.println("3. Manage Medicines");
            System.out.println("4. Manage Bills");
            System.out.println("5. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("--------------------------------------------------------------------");
            
            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
             if(ch == null)
            return;
          
             switch(ch){

                 case 1: 
                   Main.ManageDoctor();
                   break;

                 case 2:
                   Main.ManageDepartment();
                   break;

                 case 3:
                    Main.ManageMedicines();
                    break;  

                 case 4:
                    Main.ManageBill();
                    break;   

                 case 5:
                   Main.Main1();
                   break;
                   
                 default :
                 System.out.println("Invalid Choise..!");  
                 sc.close();
             }
        }      
}

    public static void doctor() {

        while (true) {
            System.out.println("\n========================== DOCTOR MENU ===========================");
            System.out.println("1. Today's appointment");
            System.out.println("2. Add Prescription");
            System.out.println("3. Update Patient History");
            System.out.println("4. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("---------------------------------------------------------------------");
            
            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
             return;

            switch(ch){

                case 1:
                 Main.Appointments();
                 break;

                case 2:
                 AddPrescription.addPrescription();
                 break;  

                case 3:
                 Main.PatientHistory();
                 break;   
                 
                case 4:
                    Main.Main1();
                    break; 

                default:
                    System.out.println("Unknown Role Found..!");
                    sc.close();
            }

        }
    }

        public static void patient() {

        while (true) {
            System.out.println("\n========================== PATIENT MENU ============================");
            System.out.println("1. View Doctors");
            System.out.println("2. Appointment Area");
            System.out.println("3. View Prescription");
            System.out.println("4. View Bills ");
            System.out.println("5. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("-----------------------------------------------------------------------");
            
            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
             return;

            switch(ch){
                 
                case 1:
                    ViewAvailableDoctors.viewAvailableDoctors();
                    break;

                case 2:
                    Main.BookApointments();
                    break;    

                case 3:
                   ViewPrescription.viewPrescriptions();
                   break;   
                   
                case 4:
                    ViewBillingHistory.viewMyBillingHistory();
                    break;   

                case 5:
                    Main.Main1();
                    break;
                    
                default:
                    System.out.println("Invalid Choise..!");    
                    sc.close();

                   
            }
        }   
    }  
    
     public static void ManageDoctor(){
         
        while(true){
              
            System.out.println("\n========================== Doctor Management ==========================");
            System.out.println("1. Add Doctor");
            System.out.println("2. Update Doctor Details");
            System.out.println("3. View All Doctors");
            System.out.println("4. Assign Doctor To Department");
            System.out.println("5. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("--------------------------------------------------------------------------");

            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
             if(ch == null)
            return;

             switch(ch){
                 
                case 1: 
                 addDoctor.addDoctor();
                 break;

                case 2:
                 UpdateDoctor.updateDoctorDetails();
                 break; 

                case 3:
                 viewAllDotors.viewAllDoctors();
                 break;   

                case 4:
                 AssignDepartment.assignDoctorToDepartment();
                 break;  

                case 5:
                 Main.Main1();
                 break;  

                default:
                 System.out.println("Unknown Role Found..!"); 
                sc.close();
             }
        }
        
     }

     public static void ManageDepartment(){
         
         while(true){
            System.out.println("\n======================== Department Management ======================");
            System.out.println("1. Add Department");
            System.out.println("2. View All Departments");
            System.out.println("3. Delete Department");
            System.out.println("4. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("------------------------------------------------------------------------");

            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
            return;

            switch(ch){

                case 1: 
                 AddDepartment.addDepartment();
                 break;

                case 2: 
                 ViewDepartment.viewAllDepartments();
                 break;

                case 3:
                 DepartmentStatus.changeDepartmentStatus();
                 break;

                case 4:
                   Main.Main1();
                 break;    

                default:
                    System.out.println("Invalid Option!"); 
                    sc.close();
            }
        }
    }

    public static void ManageMedicines(){

        while(true){

            System.out.println("\n==================== Medicine / Inventory Management ===================");
            System.out.println("1. Add medicine");
            System.out.println("2. Update quantity");
            System.out.println("3. View all medicines");
            System.out.println("4. Delete medicine");
            System.out.println("5. Search Medicine");
            System.out.println("6. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("---------------------------------------------------------------------------");

            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
            return;

            switch(ch){

                case 1:
                  AddMedicine.addMedicine();
                  break;  

                case 2:
                  UpdateQuantity.updateMedicineQuantity();
                  break;    

                case 3:
                    ViewAllMedicines.viewAllMedicines();
                    break;  

                case 4: 
                    DeleteMedicine.deleteMedicine();   
                    break; 

                case 5:
                    SearchMedicine.searchMedicine();
                    break;    

                case 6:
                     Main.Main1();
                    break;
                  
                default :
                System.out.println("Invalid Choise..!");
                sc.close();
            }
        }
    } 

    public static void ManageBill(){

        while(true){
             
             System.out.println("============================ Billing Management ============================");
             System.out.println("1. Generate Bill");
             System.out.println("2. View All Bills");
             System.out.println("3. Delete Bills");
             System.out.println("4. Logout");
             System.out.println("Write 'BACK' to go to the previous menu");
             System.out.println("----------------------------------------------------------------------------");

            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
            return;
            
            switch(ch){

                case 1:
                  GenerateBill.generateBill();
                  break;  

                case 2:  
                  ViewAllBills.viewAllBills();
                  break;

                case 3:
                  DeleteBill.deleteBill();
                  break;  
                  
                case 4:
                  Main.Main1();
                  break;
                  
                default :
                System.out.println("Invalid Choise..!");  
                sc.close();
            }
        }
    }
    

    public static void Appointments(){

        while(true){

            System.out.println("============================ Appointment Management ============================");
            System.out.println("1. View Today's Appointment");
            System.out.println("2. Approve/reject Appoinment");
            System.out.println("3. View All Appointment");
            System.out.println("4. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("----------------------------------------------------------------------------");

            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
            return;

            switch(ch){

                case 1:
                  ViewTodaysApointment.viewTodaysAppointments();
                  break;  

                case 2:
                  ApproveRejectAppointment.approveRejectAppointment();
                  break;

                case 3:
                  ViewDoctorsAppointment.viewDoctorAppointments();
                  break;    

                case 4:
                  Main.Main1();
                  break;

                default :
                System.out.println("Invalid Choise..!");
                sc.close();  
            }
        }
    }


    public static void BookApointments(){

        while(true){

            System.out.println("================================ BOOK APPOINTMENT ===============================");
            System.out.println("1. View appointment status");
            System.out.println("2. Book Appointment");
            System.out.println("2. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("----------------------------------------------------------------------------------");

            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
            return;

            switch(ch){

                case 1:
                  ViewAppointmentStatus.viewAppointmentStatus();
                  break;

                case 2:
                  BookApointment.BookApointment();
                  break;

                case 3:
                  Main.Main1();
                  break;

                default:
                  System.out.println("Invalid Choise..!");
                  sc.close();
            }
        }
    }

    public static void PatientHistory(){

        while(true){

            System.out.println("============================ Patient History Management ============================");
            System.out.println("1. Add Diagnosis Report");
            System.out.println("2. Update Patient Medical History");
            System.out.println("3. Logout");
            System.out.println("Write 'BACK' to go to the previous menu");
            System.out.println("-------------------------------------------------------------------------------------");

            Integer ch = InputValidation.getValidIntWithBack("Enter choice NO.: ");
            if(ch == null)
            return;

            switch(ch){

                case 1:
                  AddDiagnosisReport.addDiagnosisReport();
                  break;

                case 2:
                  UpdatePatientMedicalHistory.updatePatientMedicalHistory();
                  break;

                case 3:
                    Main.Main1();
                    break;  

                default:
                  System.out.println("Invalid Choise..!");
                  sc.close();
            }
        }
    }
}

