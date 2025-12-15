import java.util.*;
import java.io.*;

public class SMS 
{

    static final int MAX_STUDENTS = 100;
    // Indices: [0] Roll Number, [1] Name, [2] Email, [3] Password, [4] Marks, 
    //          [5] Total Classes, [6] Classes Attended
    static String[][] studentsData = new String[MAX_STUDENTS][7];
    static int studentCount = 0; 
    static final String STUDENT_FILE = "Students.txt";
    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) 
    {
        loadStudentsFromFile();

        System.out.println("╔═════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                                 ║");
        System.out.println("║                                                                 ║");
        System.out.println("║               █████████ ▒██████   ██████  █████████             ║");
        System.out.println("║             ▒███▒▒▒▒▒███▒▒██████ ██████ ▒███▒▒▒▒▒███            ║");
        System.out.println("║             ▒███    ▒▒▒  ▒███▒█████▒███ ▒███    ▒▒▒             ║");
        System.out.println("║             ▒▒█████████  ▒███▒▒███ ▒███ ▒▒█████████             ║");
        System.out.println("║              ▒▒▒▒▒▒▒▒███ ▒███ ▒▒▒  ▒███  ▒▒▒▒▒▒▒▒███            ║");
        System.out.println("║             ▒███    ▒███ ▒███      ▒███ ▒███    ▒███            ║");
        System.out.println("║             ▒▒█████████ ▒█████    ▒█████▒▒█████████             ║");
        System.out.println("║              ▒▒▒▒▒▒▒▒▒  ▒▒▒▒▒     ▒▒▒▒▒  ▒▒▒▒▒▒▒▒▒              ║");
        System.out.println("║                                                                 ║");
        System.out.println("║                                                                 ║");
        System.out.println("║                     STUDENT MANAGEMENT SYSTEM                   ║");
        System.out.println("║                                                                 ║");
        System.out.println("╚═════════════════════════════════════════════════════════════════╝");

        int choice;

        do {
            System.out.println("\n┌─────────────────────────────────────────┐");
            System.out.println("│               MAIN MENU                 │");
            System.out.println("├─────────────────────────────────────────┤");
            System.out.println("│                                         │");
            System.out.println("│   1. Admin Login                        │");
            System.out.println("│   2. Student Login                      │");
            System.out.println("│   3. Exit                               │");
            System.out.println("│                                         │");
            System.out.println("└─────────────────────────────────────────┘");
            System.out.print("\nChoose your option: ");
            
            if (input.hasNextInt()) {
                choice = input.nextInt();
                input.nextLine();
            } else {
                System.out.println("Invalid input. Please enter a number.");
                input.nextLine(); 
                choice = 0; 
                continue;
            }

            switch (choice) {
                case 1:
                    if (adminLogin()) {
                        adminMenu();
                    }
                    break;
                case 2:
                    String[] loggedInStudent = studentLogin();
                    if (loggedInStudent != null) {
                        studentMenu(loggedInStudent);
                    }
                    break;
                case 3:
                    saveStudentsToFile();
                    System.out.println("Exiting the system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 3);
    }
    
    // ----------------------------Login Methods-------------------------------------

    // Admin Login  
    public static boolean adminLogin() 
    {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║             ADMIN LOGIN                   ║");
        System.out.println("╚═══════════════════════════════════════════╝");

        System.out.print("Enter Username: ");
        String name = input.nextLine();

        System.out.print("Enter password: ");
        String password = input.nextLine();

        boolean userFound = false;
        boolean passwordCorrect = false;

        try
        {
            Scanner fileScanner = new Scanner(new File("Admins.txt"));

            while (fileScanner.hasNextLine())
            {
                String line = fileScanner.nextLine();

                String[] parts = line.split(",");
                
                // Check if line has proper format (username,password)
                if (parts.length < 2) {
                    System.out.println("Warning: Skipping corrupted line in admin file: " + line);
                    continue;
                }

                String fileUser = parts[0];
                String filePass = parts[1];

                if(name.equals(fileUser))
                {
                    userFound = true;
                    if(password.equals(filePass))
                    {
                        passwordCorrect = true;
                        break;
                    }
                }
            }

            fileScanner.close();
            
            if (!userFound) {
                System.out.println("Error: Username '" + name + "' not found!");
            } else if (!passwordCorrect) {
                System.out.println("Error: Incorrect password for user '" + name + "'!");
            }
            
        } catch(FileNotFoundException e) {
            System.out.println("Error: Admin credentials file not found!");
        } catch(Exception e) {
            System.out.println("Error: Problem reading admin credentials file!");
        }

        return userFound && passwordCorrect;
    }
    
    //Student Login
    public static String[] studentLogin() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║              STUDENT LOGIN                ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        System.out.print("Enter Roll Number: ");
        String rollNumber = input.nextLine();
        
        System.out.print("Enter Password: ");
        String password = input.nextLine();

        boolean rollFound = false;
        boolean passwordCorrect = false;

        // Search within the active student count
        for (int i = 0; i < studentCount; i++) {
            String[] student = studentsData[i];
            if (student[0].equals(rollNumber)) {
                rollFound = true;
                if (student[3].equals(password)) {
                    passwordCorrect = true;
                    return student; // Successful login, return the student array
                }
                break;
            }
        }
        
        // Provide specific error messages
        if (!rollFound) {
            System.out.println("Error: Roll number '" + rollNumber + "' not found!");
        } else if (!passwordCorrect) {
            System.out.println("Error: Incorrect password for roll number '" + rollNumber + "'!");
        }
        
        return null; // Login failed
    }

    // -----------------------------------------------------------------
    
    // Admin Menu and Operations

    public static void adminMenu() 
    {
        int choice;
        
        do 
        {
            System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
            System.out.println("║                         ADMIN PANEL                           ║");
            System.out.println("╠═══════════════════════════════════════════════════════════════╣");
            System.out.println("║                                                               ║");
            System.out.println("║    1. Add New Student         6. Mark Attendance              ║");
            System.out.println("║    2. View All Students       7. Add Marks                    ║");
            System.out.println("║    3. Search Student          8. Save Data to File            ║");
            System.out.println("║    4. Update Student Details  9. Change Password              ║");
            System.out.println("║    5. Enter CGPA              10. Logout                      ║");
            System.out.println("║                                                               ║");
            System.out.println("╚═══════════════════════════════════════════════════════════════╝");
    
            System.out.print("\nEnter your choice: ");
            
            if (input.hasNextInt()) 
            {
                choice = input.nextInt();
                input.nextLine();
            } 
            else 
            {
                System.out.println("Invalid input. Please enter a number.");
                input.nextLine(); 
                choice = 0; 
            }
    
            switch (choice) 
            {
                case 1:
                    addNewStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    updateStudent();
                    break;
                case 5:
                    enterMarks();
                    break;
                case 6:
                    markAttendance();
                    break;
                case 7:
                    addMarks();
                    break;
                case 8:
                    saveStudentsToFile();
                    break;
                case 9:
                    changeAdminPassword();
                    break;
                case 10:
                    System.out.println("Logging out from Admin.");
                    break;
                default:
                    if (choice != 0) 
                    {
                        System.out.println("Invalid choice. Please try again.");
                    }
            }
        } while (choice != 10);
    }
    
    // Case 1: Add New Student
    public static void addNewStudent() 
    {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║              ADD NEW STUDENT              ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        if (studentCount >= MAX_STUDENTS) {
            System.out.println("Error: Student capacity reached (" + MAX_STUDENTS + "). Cannot add more students.");
            return;
        }

        String roll = "";
        while (true) {
            try {
                System.out.print("Enter Roll Number: ");
                roll = input.nextLine();
                validateRollNumber(roll);
                if (findStudentIndex(roll) != -1) {
                    throw new IllegalArgumentException("Student with roll number " + roll + " already exists.");
                }
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        String name = "";
        while (true) {
            try {
                System.out.print("Enter Name: ");
                name = input.nextLine();
                validateName(name);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        String email = "";
        while (true) {
            try {
                System.out.print("Enter Email: ");
                email = input.nextLine();
                validateEmail(email);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.print("Set Password (for student login): ");
        String password = input.nextLine();
        
        String cgpa = "";
        while (true) {
            try {
                System.out.print("Enter CGPA of a student: ");
                cgpa = input.nextLine();
                validateCGPA(cgpa);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        
        System.out.print("Enter total classes the student should attend: ");
        String totalClasses = input.next();
        input.nextLine();
        System.out.print("Enter classes attended by the student: ");
        String classesAttended = input.next();
        input.nextLine();

        String[] newStudent = { roll, name, email, password, cgpa, totalClasses, classesAttended }; 
        
        studentsData[studentCount] = newStudent; 
        studentCount++; 

        System.out.println("Student **" + name + "** added successfully! (Total: " + studentCount + ")");
        
        // save to file
        saveStudentsToFile();
    }

    // Case 2: View All Students 
    public static void viewAllStudents() 
    {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                         ALL STUDENTS                          ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        
        if (studentCount == 0) 
        {
            System.out.println("No students registered yet.");
            return;
        }

        System.out.println("┌──────────────┬──────────────────────┬───────────────────────────┐");
        System.out.printf("│ %-12s │ %-20s │ %-25s │%n", "Roll No.", "Name", "Email");
        System.out.println("├──────────────┼──────────────────────┼───────────────────────────┤");
        for (int i = 0; i < studentCount; i++) 
        {
            String[] s = studentsData[i];
            System.out.printf("│ %-12s │ %-20s │ %-25s │%n", s[0], s[1], s[2]);
        }
        System.out.println("└──────────────┴──────────────────────┴───────────────────────────┘");
    }
    
    // Case 3: Search Student
    public static void searchStudent() 
    {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║              SEARCH STUDENT               ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.print("Enter Roll Number to search: ");
        String roll = input.nextLine();

        int index = findStudentIndex(roll);

        if (index != -1) 
        {
            String[] foundStudent = studentsData[index];
            System.out.println("\n┌─────────────────────────────────────────────────────────┐");
            System.out.println("│                   STUDENT DETAILS                       │");
            System.out.println("├─────────────────────────────────────────────────────────┤");
            System.out.println("│    Roll Number: " + String.format("%-38s", foundStudent[0]) + "  │");
            System.out.println("│    Name: " + String.format("%-46s", foundStudent[1]) + " │");
            System.out.println("│    Email: " + String.format("%-45s", foundStudent[2]) + " │");
            System.out.println("│    CGPA: " + String.format("%-46s", foundStudent[4]) + " │");
            System.out.println("│    Total Classes: " + String.format("%-36s", foundStudent[5]) + "  │");
            System.out.println("│    Classes Attended: " + String.format("%-33s", foundStudent[6]) + "  │");

            int totalClasses = Integer.parseInt(foundStudent[5]);
            int classesAttended = Integer.parseInt(foundStudent[6]);
            System.out.println("│    Attendance: " + classesAttended + " / " + totalClasses + String.format("%" + (38 - String.valueOf(classesAttended).length() - String.valueOf(totalClasses).length()) + "s", "") + "│");
            if (totalClasses > 0) 
            {
                double percentage = (double) (classesAttended / totalClasses) * 100;
                System.out.printf("│    Percentage: %.2f%%" + String.format("%" + (40 - String.valueOf(String.format("%.2f", percentage)).length()) + "s", "") + "│%n", percentage);
            }
            System.out.println("└─────────────────────────────────────────────────────────┘");
        } 
        else 
        {
            System.out.println("Student with Roll Number **" + roll + "** not found.");
        }
    }
    
    // Case 4: Update Student Details
    public static void updateStudent() 
    {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║           UPDATE STUDENT DETAILS          ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.print("Enter Roll Number of student to update: ");
        String roll = input.nextLine();

        int index = findStudentIndex(roll);

        if (index != -1) 
        {
            String[] studentToUpdate = studentsData[index];
            boolean updated = false;
            
            System.out.println("Current Name: " + studentToUpdate[1]);
            System.out.print("Enter New Name (leave blank to keep current): ");
            String newName = input.nextLine();
            if (!newName.isEmpty()) 
            {
                studentToUpdate[1] = newName; 
                updated = true;
            }
            
            System.out.println("Current Email: " + studentToUpdate[2]);
            System.out.print("Enter New Email (leave blank to keep current): ");
            String newEmail = input.nextLine();
            if (!newEmail.isEmpty()) 
            {
                studentToUpdate[2] = newEmail; 
                updated = true;
            }

            if (updated) 
            {
                System.out.println("Student details updated successfully!");
                saveStudentsToFile();
            } 
            else 
            {
                 System.out.println("No changes made.");
            }
        } 
        else 
        {
            System.out.println("Student with Roll Number **" + roll + "** not found.");
        }
    }

    // Case 5: Enter Marks
    public static void enterMarks() 
    {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║               ENTER CGPA                  ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.print("Enter Roll Number to record CGPA: ");
        String roll = input.nextLine();

        int index = findStudentIndex(roll);

        if (index != -1) 
        {
            String[] student = studentsData[index];
            System.out.print("Enter CGPA for " + student[1] + ": ");
            try 
            {
                double cgpa = input.nextDouble();
                input.nextLine();
                student[4] = String.valueOf(cgpa); // Update Marks at index 4
                System.out.println("CGPA recorded successfully for **" + student[1] + "**.");
                
                // SAVE: Data was changed, save to file
                saveStudentsToFile();
            } catch (InputMismatchException e) {
                System.out.println("Error: Invalid CGPA format. Please enter a number.");
                input.nextLine(); 
            }
        } 
        else 
        {
            System.out.println("Student with Roll Number **" + roll + "** not found.");
        }
    }
    
    // Case 6: Mark Attendance
    public static void markAttendance() 
    {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║             MARK ATTENDANCE               ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.print("Enter Roll Number to mark attendance: ");
        String roll = input.nextLine();

        int index = findStudentIndex(roll);

        if (index != -1) 
        {
            String[] student = studentsData[index];
            
            // Increment total classes (index 5)
            int totalClasses = Integer.parseInt(student[5]) + 1;
            student[5] = String.valueOf(totalClasses);

            System.out.print("Mark attendance for " + student[1] + " (y/n)? ");
            String attended = input.nextLine().trim().toLowerCase();
            
            if (attended.equals("y")) {
                // Increment classes attended (index 6)
                int classesAttended = Integer.parseInt(student[6]) + 1;
                student[6] = String.valueOf(classesAttended);
                System.out.println("Attendance marked **Present**.");
            } else {
                System.out.println("Attendance marked **Absent**.");
            }
            
            // SAVE: Data was changed, save to file
            saveStudentsToFile();
        } else {
            System.out.println("Student with Roll Number **" + roll + "** not found.");
        }
    }

    // --------------------- File Handling Section ---------------------------

    public static void saveStudentsToFile() 
    {
        try (PrintWriter writer = new PrintWriter(new File(STUDENT_FILE))) 
        {
            for (int i = 0; i < studentCount; i++) 
            {
                String[] s = studentsData[i];
                writer.println(String.join(",", s)); 
            }
            System.out.println("Data saved successfully to **" + STUDENT_FILE + "**.");
        } catch (FileNotFoundException e) {
            System.out.println("Error saving data: File **" + STUDENT_FILE + "** could not be written.");
        }
    }

    public static void loadStudentsFromFile() 
    {
        studentCount = 0; // Reset count
        try (Scanner fileScanner = new Scanner(new File(STUDENT_FILE))) 
        {
            
            while (fileScanner.hasNextLine() && studentCount < MAX_STUDENTS) 
            {
                String line = fileScanner.nextLine();
                if (!line.trim().isEmpty()) 
                {
                    String[] studentArray = line.split(",");
                    if (studentArray.length == 7) 
                    { 
                        // Assign the array to the next index and increment the count
                        studentsData[studentCount] = studentArray;
                        studentCount++;
                    }
                }
            }
            System.out.println("**" + studentCount + "** students loaded from file.");
        } catch (FileNotFoundException e) {
            System.out.println("Student data file **" + STUDENT_FILE + "** not found. Starting with an empty list.");
        }
    }
    
    // -----------------------------------------------------------------

    // Student Menu

    public static void studentMenu(String[] loggedInStudent) {
        if (loggedInStudent == null) 
            return; 

        int choice;
        String name = loggedInStudent[1];
        
        do {
            System.out.println("\n╔═══════════════════════════════════════════════════════════════╗");
            System.out.println("║                         STUDENT PORTAL                        ║");
            System.out.println("╠═══════════════════════════════════════════════════════════════╣");
            System.out.println("║                                                               ║");
            System.out.println("║                   Welcome, " + String.format("%-25s", name) + "          ║");
            System.out.println("║                                                               ║");
            System.out.println("║      1. View My Profile           5. View My Attendance       ║");
            System.out.println("║      2. View My CGPA              6. View My Marks            ║");
            System.out.println("║      3. Update My Email           7. Change Password          ║");
            System.out.println("║      4. View My Marks by Subject  8. Logout                   ║");
            System.out.println("║                                                               ║");
            System.out.println("╚═══════════════════════════════════════════════════════════════╝");
    
            System.out.print("\nEnter your choice: ");
            
            if (input.hasNextInt()) {
                choice = input.nextInt();
                input.nextLine(); 
            } else {
                System.out.println("Invalid input. Please enter a number.");
                input.nextLine(); 
                choice = 0; 
            }
    
            switch (choice) {
                case 1:
                    System.out.println("\n╔═══════════════════════════════════════════╗");
                    System.out.println("║                 MY PROFILE                ║");
                    System.out.println("╠═══════════════════════════════════════════╣");
                    System.out.println("║     Roll Number: " + String.format("%-25s", loggedInStudent[0]) + "║");
                    System.out.println("║     Name: " + String.format("%-32s", loggedInStudent[1]) + "║");
                    System.out.println("║     Email: " + String.format("%-31s", loggedInStudent[2]) + "║");
                    System.out.println("╚═══════════════════════════════════════════╝");
                    break;
                case 2:
                    System.out.println("\n╔═══════════════════════════════════════════╗");
                    System.out.println("║                 MY CGPA                   ║");
                    System.out.println("╠═══════════════════════════════════════════╣");
                    System.out.println("║     Name: " + String.format("%-32s", loggedInStudent[1]) + "║");
                    System.out.println("║     CGPA: " + String.format("%-32s", loggedInStudent[4]) + "║");
                    System.out.println("╚═══════════════════════════════════════════╝");
                    break;
                case 3:
                    System.out.println("\n╔═══════════════════════════════════════════╗");
                    System.out.println("║              UPDATE MY EMAIL              ║");
                    System.out.println("╚═══════════════════════════════════════════╝");
                    System.out.println("Current Email: " + loggedInStudent[2]);
                    System.out.print("Enter new email (leave blank to keep current): ");
                    String newEmail = input.nextLine();
                    boolean updated = false;

                    if(!newEmail.isEmpty())
                    {
                        loggedInStudent[2] = newEmail;
                        updated = true;
                    }

                    if(updated)
                    {
                        saveStudentsToFile();
                        System.out.println("Email updated successfully!");
                    }
                    else
                    {
                        System.out.println("Email is not changed.");
                    }
                    break;
                case 4:
                    viewMarksBySubject(loggedInStudent[0]);
                    break;
                case 5:
                    int totalClasses = Integer.parseInt(loggedInStudent[5]);
                    int classesAttended = Integer.parseInt(loggedInStudent[6]);
                    System.out.println("\n╔═══════════════════════════════════════════╗");
                    System.out.println("║               MY ATTENDANCE               ║");
                    System.out.println("╠═══════════════════════════════════════════╣");
                    System.out.println("║     Name: " + String.format("%-32s", loggedInStudent[1]) + "║");
                    System.out.println("║     Classes Attended: " + String.format("%-19s", classesAttended + " / " + totalClasses) + " ║");
                    if (totalClasses > 0) {
                        double percentage = (double) classesAttended / totalClasses * 100;
                       System.out.printf("║     Attendance %%: %.2f%%                  ║%n", percentage);
                    }
                    System.out.println("╚═══════════════════════════════════════════╝");
                    break;
                case 6:
                    viewAllMarks(loggedInStudent[0]);
                    break;
                case 7:
                    System.out.println("\n╔═══════════════════════════════════════════╗");
                    System.out.println("║              CHANGE PASSWORD              ║");
                    System.out.println("╚═══════════════════════════════════════════╝");
                    System.out.print("Enter current password: ");
                    String currentPass = input.nextLine();
                    if (currentPass.equals(loggedInStudent[3])) {
                        System.out.print("Enter new password (leave blank to keep current): ");
                        String newPass = input.nextLine();
                        if (!newPass.isEmpty()) {
                            loggedInStudent[3] = newPass;
                            saveStudentsToFile();
                            System.out.println("Password changed successfully!");
                        } else {
                            System.out.println("Password not changed.");
                        }

                    } else {
                        System.out.println("Incorrect current password.");
                    }
                    break;
                case 8:
                    System.out.println("Logging out from Student.");
                    break;
                default:
                    if (choice != 0) {
                        System.out.println("Invalid choice. Please try again.");
                    }
            }
        } while (choice != 8);
    }

    // Change Admin Password
    public static void changeAdminPassword() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║            CHANGE ADMIN PASSWORD          ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.print("Enter current username: ");
        String username = input.nextLine();
        System.out.print("Enter current password: ");
        String currentPass = input.nextLine();
        
        try {
            String[] lines = new String[100];
            int lineCount = 0;
            Scanner fileScanner = new Scanner(new File("Admins.txt"));
            boolean found = false;
            
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                
                if (parts.length >= 2 && parts[0].equals(username) && parts[1].equals(currentPass)) {
                    System.out.print("Enter new password: ");
                    String newPass = input.nextLine();
                    lines[lineCount++] = username + "," + newPass;
                    found = true;
                } else {
                    lines[lineCount++] = line;
                }
            }
            fileScanner.close();
            
            if (found) {
                PrintWriter writer = new PrintWriter("Admins.txt");
                for (int i = 0; i < lineCount; i++) {
                    writer.println(lines[i]);
                }
                writer.close();
                System.out.println("Password changed successfully!");
            } else {
                System.out.println("Invalid username or password.");
            }
            
        } catch (FileNotFoundException e) {
            System.out.println("Admin file not found.");
        } catch (Exception e) {
            System.out.println("Error changing password.");
        }
    }

    // Marks Management Functions
    public static void addMarks() {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║                ADD MARKS                  ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.print("Enter Roll Number: ");
        String rollNo = input.nextLine();
        
        int index = findStudentIndex(rollNo);
        if (index == -1) {
            System.out.println("Student with Roll Number " + rollNo + " not found.");
            return;
        }
        
        String studentName = studentsData[index][1];
        System.out.println("Adding marks for: " + studentName);
        
        String[] subjects = {"Programming Fundamentals", "ICT", "Functional English", "Sociology", "Civics", "Islamic Studies"};
        System.out.println("\nSelect subject:");
        for (int i = 0; i < subjects.length; i++) {
            System.out.println((i + 1) + ". " + subjects[i]);
        }
        
        System.out.print("Enter subject number: ");
        int subjectChoice = input.nextInt();
        input.nextLine();
        
        if (subjectChoice < 1 || subjectChoice > subjects.length) {
            System.out.println("Invalid subject choice.");
            return;
        }
        
        System.out.print("Enter marks (0-100): ");
        double marks = input.nextDouble();
        input.nextLine();
        
        if (marks < 0 || marks > 100) {
            System.out.println("Invalid marks. Please enter between 0-100.");
            return;
        }
        
        saveMarksToFile(rollNo, studentName, subjects[subjectChoice - 1], marks);
        System.out.println("Marks added successfully!");
    }
    
    public static void saveMarksToFile(String rollNo, String name, String subject, double marks) {
        try {
            File file = new File("StudentsMarks.txt");
            String[] lines = new String[1000];
            int lineCount = 0;
            
            if (file.exists()) {
                Scanner fileScanner = new Scanner(file);
                while (fileScanner.hasNextLine()) {
                    lines[lineCount++] = fileScanner.nextLine();
                }
                fileScanner.close();
            } else {
                lines[lineCount++] = "RollNo,Name,ProgrammingFundamentals,ICT,FunctionalEnglish,Sociology,Civics,IslamicStudies";
            }
            
            boolean studentFound = false;
            for (int i = 1; i < lineCount; i++) {
                String[] parts = lines[i].split(",");
                if (parts[0].equals(rollNo)) {
                    String[] subjects = {"Programming Fundamentals", "ICT", "Functional English", "Sociology", "Civics", "Islamic Studies"};
                    for (int j = 0; j < subjects.length; j++) {
                        if (subjects[j].equals(subject)) {
                            if (parts.length <= j + 2) {
                                String[] newParts = new String[8];
                                System.arraycopy(parts, 0, newParts, 0, parts.length);
                                for (int k = parts.length; k < 8; k++) {
                                    newParts[k] = "";
                                }
                                parts = newParts;
                            }
                            parts[j + 2] = String.valueOf(marks);
                            lines[i] = String.join(",", parts);
                            break;
                        }
                    }
                    studentFound = true;
                    break;
                }
            }
            
            if (!studentFound) {
                String newLine = rollNo + "," + name + ",,,,,";
                String[] subjects = {"Programming Fundamentals", "ICT", "Functional English", "Sociology", "Civics", "Islamic Studies"};
                String[] parts = newLine.split(",");
                String[] newParts = new String[8];
                System.arraycopy(parts, 0, newParts, 0, parts.length);
                for (int k = parts.length; k < 8; k++) {
                    newParts[k] = "";
                }
                for (int j = 0; j < subjects.length; j++) {
                    if (subjects[j].equals(subject)) {
                        newParts[j + 2] = String.valueOf(marks);
                        break;
                    }
                }
                lines[lineCount++] = String.join(",", newParts);
            }
            
            PrintWriter writer = new PrintWriter(file);
            for (int i = 0; i < lineCount; i++) {
                writer.println(lines[i]);
            }
            writer.close();
            
        } catch (Exception e) {
            System.out.println("Error saving marks: " + e.getMessage());
        }
    }
    
    public static void viewMarksBySubject(String rollNo) {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║            VIEW MARKS BY SUBJECT          ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        String[] subjects = {"Programming Fundamentals", "ICT", "Functional English", "Sociology", "Civics", "Islamic Studies"};
        System.out.println("Select subject:");
        for (int i = 0; i < subjects.length; i++) {
            System.out.println((i + 1) + ". " + subjects[i]);
        }
        
        System.out.print("Enter subject number: ");
        int subjectChoice = input.nextInt();
        input.nextLine();
        
        if (subjectChoice < 1 || subjectChoice > subjects.length) {
            System.out.println("Invalid subject choice.");
            return;
        }
        
        try {
            Scanner fileScanner = new Scanner(new File("StudentsMarks.txt"));
            boolean found = false;
            
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                
                if (parts[0].equals(rollNo)) {
                    System.out.println("\n╔═══════════════════════════════════════════╗");
                    System.out.println("║                  MARKS                    ║");
                    System.out.println("╠═══════════════════════════════════════════╣");
                    System.out.println("║ Student: " + String.format("%-32s", parts[1]) + " ║");
                    String mark = (parts.length > subjectChoice + 1 && !parts[subjectChoice + 1].isEmpty()) ? 
                                 parts[subjectChoice + 1] : "Not Available";
                    System.out.println("║ Marks: " + String.format("%-34s", mark) + " ║");
                    System.out.println("╚═══════════════════════════════════════════╝");
                    found = true;
                    break;
                }
            }
            fileScanner.close();
            
            if (!found) {
                System.out.println("No marks found for this student.");
            }
            
        } catch (FileNotFoundException e) {
            System.out.println("Marks file not found.");
        }
    }
    
    public static void viewAllMarks(String rollNo) {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║              ALL SUBJECT MARKS            ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        
        try {
            Scanner fileScanner = new Scanner(new File("StudentsMarks.txt"));
            boolean found = false;
            
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                
                if (parts[0].equals(rollNo)) {
                    System.out.println("Student: " + parts[1]);
                    System.out.println("─────────────────────────────────────────");
                    
                    String[] subjects = {"Programming Fundamentals", "ICT", "Functional English", "Sociology", "Civics", "Islamic Studies"};
                    for (int i = 0; i < subjects.length; i++) {
                        String mark = (parts.length > i + 2 && !parts[i + 2].isEmpty()) ? 
                                     parts[i + 2] : "Not Available";
                        System.out.println(subjects[i] + ": " + mark);
                    }
                    found = true;
                    break;
                }
            }
            fileScanner.close();
            
            if (!found) {
                System.out.println("No marks found for this student.");
            }
            
        } catch (FileNotFoundException e) {
            System.out.println("Marks file not found.");
        }
    }

    // ----------------------------Find Index of a Student -------------------------------------

    // Returns the index of the student array in studentsData, or -1 if not found.
    public static int findStudentIndex(String rollNumber) 
    {
        for (int i = 0; i < studentCount; i++) 
        {
            if (studentsData[i][0].equals(rollNumber)) 
            {
                return i;
            }
        }
        return -1;
    }

    // ----------------------------Validation Methods -------------------------------------

    public static void validateRollNumber(String rollNumber) throws IllegalArgumentException {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number cannot be empty.");
        }
        if (!rollNumber.matches("^[A-Za-z0-9-]+$")) {
            throw new IllegalArgumentException("Roll number can only contain letters, numbers, and hyphens.");
        }
        if (rollNumber.length() < 3) {
            throw new IllegalArgumentException("Roll number must be at least 3 characters long.");
        }
    }

    public static void validateName(String name) throws IllegalArgumentException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (!name.matches("^[a-zA-Z\\s]+$")) {
            throw new IllegalArgumentException("Name can only contain letters and spaces.");
        }
        if (name.length() < 2) {
            throw new IllegalArgumentException("Name must be at least 2 characters long.");
        }
    }

    public static void validateEmail(String email) throws IllegalArgumentException {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if (!email.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format. Please use format: example@domain.com");
        }
    }

    public static void validateCGPA(String cgpa) throws IllegalArgumentException {
        if (cgpa == null || cgpa.trim().isEmpty()) {
            throw new IllegalArgumentException("CGPA cannot be empty.");
        }
        try {
            double cgpaValue = Double.parseDouble(cgpa);
            if (cgpaValue < 0.0 || cgpaValue > 4.0) {
                throw new IllegalArgumentException("CGPA must be between 0.0 and 4.0.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("CGPA must be a valid number (e.g., 3.5).");
        }
    }
}
