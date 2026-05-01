import java.util.Scanner;
import java.util.regex.Pattern;

public class EmployeePayrollSystem {
    public static void main(String[] args) {
        PayrollApplication app = new PayrollApplication();
        app.start();
    }
}

interface Payable {
    double calculateGrossSalary();

    double calculateDeductions();

    double calculateNetSalary();
}

abstract class Employee implements Payable {
    private String employeeId;
    private String name;
    private String department;
    private String phoneNumber;
    private double basicSalary;

    public Employee(String employeeId, String name, String department, String phoneNumber, double basicSalary) {
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.phoneNumber = phoneNumber;
        this.basicSalary = basicSalary;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public double calculateHra() {
        return basicSalary * 0.20;
    }

    public double calculateDa() {
        return basicSalary * 0.10;
    }

    public double calculatePf() {
        return basicSalary * 0.12;
    }

    public double calculateProfessionalTax() {
        if (basicSalary >= 50000) {
            return 200;
        }
        return 100;
    }

    public double calculateDeductions() {
        return calculatePf() + calculateProfessionalTax();
    }

    public double calculateNetSalary() {
        return calculateGrossSalary() - calculateDeductions();
    }

    public abstract String getEmployeeType();
}

class PermanentEmployee extends Employee {
    private double bonus;

    public PermanentEmployee(String employeeId, String name, String department, String phoneNumber, double basicSalary, double bonus) {
        super(employeeId, name, department, phoneNumber, basicSalary);
        this.bonus = bonus;
    }

    public double calculateGrossSalary() {
        return getBasicSalary() + calculateHra() + calculateDa() + bonus;
    }

    public String getEmployeeType() {
        return "Permanent Employee";
    }

    public double getBonus() {
        return bonus;
    }
}

class ContractEmployee extends Employee {
    private int workingDays;
    private double dailyAllowance;

    public ContractEmployee(String employeeId, String name, String department, String phoneNumber, double basicSalary, int workingDays, double dailyAllowance) {
        super(employeeId, name, department, phoneNumber, basicSalary);
        this.workingDays = workingDays;
        this.dailyAllowance = dailyAllowance;
    }

    public double calculateGrossSalary() {
        return getBasicSalary() + (workingDays * dailyAllowance);
    }

    public double calculateDeductions() {
        return calculateProfessionalTax();
    }

    public String getEmployeeType() {
        return "Contract Employee";
    }

    public int getWorkingDays() {
        return workingDays;
    }

    public double getDailyAllowance() {
        return dailyAllowance;
    }
}

class PayrollRecord {
    private Employee employee;
    private double grossSalary;
    private double deductions;
    private double netSalary;

    public PayrollRecord(Employee employee) {
        this.employee = employee;
        this.grossSalary = employee.calculateGrossSalary();
        this.deductions = employee.calculateDeductions();
        this.netSalary = employee.calculateNetSalary();
    }

    public Employee getEmployee() {
        return employee;
    }

    public double getGrossSalary() {
        return grossSalary;
    }

    public double getDeductions() {
        return deductions;
    }

    public double getNetSalary() {
        return netSalary;
    }
}

class PayrollPrinter {
    public void printPayslip(PayrollRecord record) {
        Employee emp = record.getEmployee();

        System.out.println("\n========== PAYSLIP ==========");
        System.out.println("Employee ID    : " + emp.getEmployeeId());
        System.out.println("Name           : " + emp.getName());
        System.out.println("Department     : " + emp.getDepartment());
        System.out.println("Phone Number   : " + emp.getPhoneNumber());
        System.out.println("Employee Type  : " + emp.getEmployeeType());
        System.out.println("-----------------------------");
        System.out.printf("Basic Salary   : Rs. %.2f%n", emp.getBasicSalary());
        System.out.printf("Gross Salary   : Rs. %.2f%n", record.getGrossSalary());
        System.out.printf("Deductions     : Rs. %.2f%n", record.getDeductions());
        System.out.printf("Net Salary     : Rs. %.2f%n", record.getNetSalary());
        System.out.println("Salary Grade   : " + getSalaryGrade(record.getNetSalary()));
        System.out.println("=============================");
    }

    private String getSalaryGrade(double netSalary) {
        if (netSalary >= 80000) {
            return "A";
        } else if (netSalary >= 50000) {
            return "B";
        } else if (netSalary >= 25000) {
            return "C";
        }
        return "D";
    }
}

class SalaryProcessingThread extends Thread {
    public void run() {
        try {
            System.out.print("Processing salary");
            for (int i = 0; i < 3; i++) {
                Thread.sleep(500);
                System.out.print(".");
            }
            System.out.println();
        } catch (InterruptedException e) {
            System.out.println("\nSalary processing interrupted.");
        } finally {
            System.out.println("Salary processing completed.");
        }
    }
}

class PayrollApplication {
    private Scanner scanner;
    private Employee[] employees;
    private PayrollRecord[] payrollRecords;
    private int employeeCount;
    private Pattern employeeIdPattern;
    private Pattern phonePattern;

    public PayrollApplication() {
        this.scanner = new Scanner(System.in);
        this.employees = new Employee[20];
        this.payrollRecords = new PayrollRecord[20];
        this.employeeCount = 0;
        this.employeeIdPattern = Pattern.compile("^EMP[0-9]{3}$", Pattern.CASE_INSENSITIVE);
        this.phonePattern = Pattern.compile("^[6-9][0-9]{9}$");
    }

    public void start() {
        int choice = 0;

        do {
            System.out.println("\n===== EMPLOYEE PAYROLL SYSTEM =====");
            System.out.println("1. Add Permanent Employee");
            System.out.println("2. Add Contract Employee");
            System.out.println("3. Generate Payroll");
            System.out.println("4. Search Employee");
            System.out.println("5. View All Employees");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        addPermanentEmployee();
                        break;
                    case 2:
                        addContractEmployee();
                        break;
                    case 3:
                        generatePayroll();
                        break;
                    case 4:
                        searchEmployee();
                        break;
                    case 5:
                        viewAllEmployees();
                        break;
                    case 6:
                        System.out.println("Exiting Payroll System. Thank you!");
                        break;
                    default:
                        throw new InvalidChoiceException("Choice must be between 1 and 6.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter numbers only.");
            } catch (InvalidChoiceException | InvalidEmployeeException | PayrollException e) {
                System.out.println("Handled Exception: " + e.getMessage());
            } finally {
                if (choice != 6) {
                    System.out.println("Menu operation completed.");
                }
            }
        } while (choice != 6);
    }

    private void addPermanentEmployee() throws InvalidEmployeeException {
        if (employeeCount >= employees.length) {
            throw new InvalidEmployeeException("Employee array is full. Cannot add more employees.");
        }

        System.out.println("\n--- Add Permanent Employee ---");
        String employeeId = readEmployeeId();
        String name = readNonEmptyText("Enter name: ");
        String department = readNonEmptyText("Enter department: ");
        String phone = readPhoneNumber();
        double basicSalary = readPositiveDouble("Enter basic salary: ");
        double bonus = readPositiveDouble("Enter bonus: ");

        employees[employeeCount] = new PermanentEmployee(employeeId, name, department, phone, basicSalary, bonus);
        employeeCount++;
        System.out.println("Permanent employee added successfully.");
    }

    private void addContractEmployee() throws InvalidEmployeeException {
        if (employeeCount >= employees.length) {
            throw new InvalidEmployeeException("Employee array is full. Cannot add more employees.");
        }

        System.out.println("\n--- Add Contract Employee ---");
        String employeeId = readEmployeeId();
        String name = readNonEmptyText("Enter name: ");
        String department = readNonEmptyText("Enter department: ");
        String phone = readPhoneNumber();
        double basicSalary = readPositiveDouble("Enter fixed pay: ");
        int workingDays = readPositiveInt("Enter working days: ");
        double dailyAllowance = readPositiveDouble("Enter daily allowance: ");

        employees[employeeCount] = new ContractEmployee(employeeId, name, department, phone, basicSalary, workingDays, dailyAllowance);
        employeeCount++;
        System.out.println("Contract employee added successfully.");
    }

    private void generatePayroll() throws PayrollException {
        if (employeeCount == 0) {
            throw new PayrollException("No employees found. Add employees before generating payroll.");
        }

        SalaryProcessingThread salaryThread = new SalaryProcessingThread();
        salaryThread.start();

        try {
            salaryThread.join();
        } catch (InterruptedException e) {
            throw new PayrollException("Payroll generation interrupted.");
        }

        System.out.println("Salary thread alive after join(): " + salaryThread.isAlive());

        PayrollPrinter printer = new PayrollPrinter();
        for (int i = 0; i < employeeCount; i++) {
            payrollRecords[i] = new PayrollRecord(employees[i]);
            printer.printPayslip(payrollRecords[i]);
        }
    }

    private void searchEmployee() throws InvalidEmployeeException {
        String employeeId = readEmployeeId();
        int index = findEmployeeIndex(employeeId);

        if (index == -1) {
            throw new InvalidEmployeeException("Employee ID not found.");
        }

        Employee emp = employees[index];
        System.out.println("\nEmployee Found:");
        System.out.println("ID         : " + emp.getEmployeeId());
        System.out.println("Name       : " + emp.getName());
        System.out.println("Department : " + emp.getDepartment());
        System.out.println("Type       : " + emp.getEmployeeType());
    }

    private void viewAllEmployees() throws PayrollException {
        if (employeeCount == 0) {
            throw new PayrollException("No employees available.");
        }

        System.out.println("\n--- Employee List ---");
        for (int i = 0; i < employeeCount; i++) {
            System.out.println((i + 1) + ". " + employees[i].getEmployeeId() + " - "
                    + employees[i].getName() + " - " + employees[i].getEmployeeType());
        }
    }

    private String readEmployeeId() throws InvalidEmployeeException {
        System.out.print("Enter employee ID (format EMP001): ");
        String employeeId = scanner.nextLine().trim().toUpperCase();

        if (!employeeIdPattern.matcher(employeeId).matches()) {
            throw new InvalidEmployeeException("Employee ID must match regex format EMP followed by 3 digits.");
        }

        if (findEmployeeIndex(employeeId) != -1) {
            throw new InvalidEmployeeException("Employee ID already exists.");
        }

        return employeeId;
    }

    private String readPhoneNumber() throws InvalidEmployeeException {
        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine().trim();

        if (!phonePattern.matcher(phone).matches()) {
            throw new InvalidEmployeeException("Phone number must be 10 digits and start with 6, 7, 8, or 9.");
        }

        return phone;
    }

    private String readNonEmptyText(String message) throws InvalidEmployeeException {
        System.out.print(message);
        String text = scanner.nextLine().trim();

        if (text.length() == 0) {
            throw new InvalidEmployeeException("Input cannot be empty.");
        }

        return text;
    }

    private double readPositiveDouble(String message) throws InvalidEmployeeException {
        try {
            System.out.print(message);
            double value = Double.parseDouble(scanner.nextLine());

            if (value < 0) {
                throw new InvalidEmployeeException("Amount cannot be negative.");
            }

            return value;
        } catch (NumberFormatException e) {
            throw new InvalidEmployeeException("Amount must be a valid number.");
        }
    }

    private int readPositiveInt(String message) throws InvalidEmployeeException {
        try {
            System.out.print(message);
            int value = Integer.parseInt(scanner.nextLine());

            if (value < 0) {
                throw new InvalidEmployeeException("Value cannot be negative.");
            }

            return value;
        } catch (NumberFormatException e) {
            throw new InvalidEmployeeException("Value must be a valid integer.");
        }
    }

    private int findEmployeeIndex(String employeeId) {
        for (int i = 0; i < employeeCount; i++) {
            if (employees[i].getEmployeeId().equalsIgnoreCase(employeeId)) {
                return i;
            }
        }
        return -1;
    }
}

class InvalidChoiceException extends Exception {
    public InvalidChoiceException(String message) {
        super(message);
    }
}

class InvalidEmployeeException extends Exception {
    public InvalidEmployeeException(String message) {
        super(message);
    }
}

class PayrollException extends Exception {
    public PayrollException(String message) {
        super(message);
    }
}
