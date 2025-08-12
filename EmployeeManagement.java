
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class EmployeeManagement {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Welcome to the Employee Management System\n");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = getUserChoice();

            switch (choice) {
                case 1 -> createEmployeeOrManager();
                case 2 -> displayAllEmployees();
                case 3 -> updateSalariesByDepartment();
                case 4 -> deleteEmployee();
                case 5 -> groupByDepartment();
                case 6 -> {
                    System.out.println("Exiting. Thank you!");
                    running = false;
                }
                default -> System.out.println(" Invalid option. Try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n MENU");
        System.out.println("1. Create Employee / Manager");
        System.out.println("2. View All Employees");
        System.out.println("3. Update Salary by Department");
        System.out.println("4. Delete Employee");
        System.out.println("5. Group Employees by Department");
        System.out.println("6. Exit");
        System.out.print("Enter your choice: ");
    }

    private static int getUserChoice() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void createEmployeeOrManager() {

        String uuid = UUID.randomUUID().toString();
        System.out.print("Is this a Manager? (yes/no): ");
        String isManager = scanner.nextLine().trim().toLowerCase();

        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine());
        System.out.print("Department: ");
        String dept = scanner.nextLine();
        System.out.print("Salary: ");
        double salary = Double.parseDouble(scanner.nextLine());

        String managerName = null;
        if(!isManager.equals("yes")){
            System.out.println("Manager Name :");
            managerName = scanner.nextLine();
            if(managerName.isEmpty()) {managerName = null;}
        }
        String sql = "INSERT INTO employees (id,name,age,dept,salary,manager) VALUES (?,?,?,?,?,?)";

        try(Connection conn = JDBCUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1,uuid);
            pstmt.setString(2,name);
            pstmt.setInt(3,age);
            pstmt.setString(4,dept);
            pstmt.setDouble(5,salary);
            pstmt.setString(6,isManager.equals("yes")? null:managerName);

            int rows = pstmt.executeUpdate();
            System.out.println(rows>0?"Employee created successfully" : "Insert failed");

        }catch (SQLException e){
            System.err.println("Error:"+e.getMessage());
        }
    }

    private static void displayAllEmployees() {
        String sql = "SELECT * FROM employees";

        try(Connection conn = JDBCUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()){

            System.out.println("\n All Employees:");
            while(rs.next()){
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String dept = rs.getString("dept");
                double salary = rs.getDouble("salary");
                String manager = rs.getString("manager");

                System.out.println(name + "-" + age + "-" + dept + "-" + salary + "-Manager:" + (manager!=null? manager:"None"));
            }
        }catch (SQLException e){
            System.err.println("Error:"+e.getMessage());
        }
    }

    private static void deleteEmployee() {

        System.out.print("Enter the name of the Employee to remove: ");
        String nameToDelete = scanner.nextLine();

        String sql = "DELETE FROM employees WHERE name = ?";

        try(Connection conn = JDBCUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){

            pstmt.setString(1,nameToDelete);
            int rowsDeleted = pstmt.executeUpdate();

            if(rowsDeleted>0){
                System.out.println("\n Employee" +nameToDelete+ "removed successfully");
            }else{
                System.out.println("\n Employee" +nameToDelete+ "not found in database.");
            }
        }catch (SQLException e){
            System.err.println("Error:" +e.getMessage());
        }
    }

    private static void updateSalariesByDepartment() {
        System.out.print("Enter department to update salaries: ");
        String dept = scanner.nextLine();

        String selectSQL = "SELECT id, name, salary FROM employees WHERE dept = ?";
        String updateSQL = "UPDATE employees SET salary = salary + 2000 WHERE dept = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSQL);
             PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {

            // Show affected employees before update
            selectStmt.setString(1, dept);
            ResultSet rs = selectStmt.executeQuery();

            boolean found = false;
            System.out.println("\nEmployees in '" + dept + "' before update:");
            while (rs.next()) {
                found = true;
                String name = rs.getString("name");
                double currentSalary = rs.getDouble("salary");
                System.out.println("- " + name + ": ₹" + currentSalary);
            }

            if (!found) {
                System.out.println("No employees found in department: " + dept);
                return;
            }
            // Perform update
            updateStmt.setString(1, dept);
            int rowsUpdated = updateStmt.executeUpdate();

            System.out.println("\nSalaries updated for " + rowsUpdated + " employees in department '" + dept + "'.");

        } catch (SQLException e) {
            System.err.println("Error during salary update: " + e.getMessage());
        }
    }

    private static void groupByDepartment() {
        String sql = "SELECT dept, name FROM employees ORDER BY dept";

        Map<String, List<String>> grouped = new LinkedHashMap<>();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String dept = rs.getString("dept");
                String name = rs.getString("name");

                grouped.computeIfAbsent(dept, k -> new ArrayList<>()).add(name);
            }

            System.out.println("\nGrouped by Department:");
            grouped.forEach((dept, names) -> {
                System.out.println(dept + ":");
                names.forEach(name -> System.out.println(" - " + name));
            });

        } catch (SQLException e) {
            System.err.println("Error during grouping: " + e.getMessage());
        }
    }
}

//transaction management,batch processing
//metadata,security,connection pooling.
