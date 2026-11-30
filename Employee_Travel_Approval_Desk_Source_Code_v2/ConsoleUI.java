// Console user interface: menus, input reading and output printing.
// This layer contains NO business rules and NO SQL (modules M1-M13 menus).
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
public class ConsoleUI {
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    private final Scanner in = new Scanner(System.in);
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final EligibilityCategoryDAO categoryDAO = new EligibilityCategoryDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final TravelService travelService = new TravelService();
    private final ApprovalService approvalService = new ApprovalService();
    private final ReportService reportService = new ReportService();
    // ---------------- main menu loop ----------------
    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("============ MAIN MENU ============");
            System.out.println("1. Employee Desk");
            System.out.println("2. Manager Desk");
            System.out.println("3. Master Data");
            System.out.println("4. Reports");
            System.out.println("5. Exit");
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: employeeDesk(); break;
                    case 2: managerDesk(); break;
                    case 3: masterData(); break;
                    case 4: reports(); break;
                    case 5:
                        System.out.println("Thank you for using Employee Travel Approval Desk.");
                        running = false;
                        break;
                    default:
                        System.out.println("Error: please choose 1-5");
                }
            } catch (DataAccessException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }
    // ---------------- 1. employee desk (M4, M9) ----------------
    private void employeeDesk() throws DataAccessException {
        System.out.println("--- EMPLOYEE DESK ---");
        System.out.println("1. Submit Travel Request");
        System.out.println("2. View My Request Status");
        int choice = readInt("Enter choice: ");
        if (choice == 1) submitRequest();
        else if (choice == 2) trackStatus();
        else System.out.println("Error: invalid choice");
    }
    private void submitRequest() throws DataAccessException {
        System.out.println("--- SUBMIT TRAVEL REQUEST ---");
        int empId = readInt("Employee ID: ");
        String destination = readText("Destination: ");
        String purpose = readText("Purpose: ");
        LocalDate travelDate = readDate("Travel date (yyyy-mm-dd): ");
        LocalDate returnDate = readDate("Return date (yyyy-mm-dd): ");
        BigDecimal expense = readMoney("Estimated expense (Rs.): ");
        try {
            int id = travelService.submitRequest(empId, destination, purpose,
                                                 travelDate, returnDate, expense);
            System.out.println("Request #" + id + " saved successfully with status Pending.");
        } catch (ValidationException e) {
            System.out.println("Request rejected: " + e.getMessage());
        }
    }
    private void trackStatus() throws DataAccessException {
        int empId = readInt("Employee ID: ");
        try {
            printRequests("TRAVEL REQUESTS OF EMPLOYEE #" + empId,
                          travelService.trackStatus(empId));
        } catch (RecordNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    // ---------------- 2. manager desk (M8, M10) ----------------
    private void managerDesk() throws DataAccessException {
        System.out.println("--- MANAGER DESK ---");
        System.out.println("1. View Pending Requests");
        System.out.println("2. Approve / Reject a Request");
        System.out.println("3. Approval History of a Request");
        int choice = readInt("Enter choice: ");
        try {
            if (choice == 1) {
                printRequests("PENDING REQUESTS", approvalService.pendingRequests());
            } else if (choice == 2) {
                decideRequest();
            } else if (choice == 3) {
                printHistory();
            } else {
                System.out.println("Error: invalid choice");
            }
        } catch (RecordNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    private void decideRequest() throws DataAccessException, RecordNotFoundException {
        int requestId = readInt("Request ID: ");
        TravelRequest r = approvalService.viewRequest(requestId);
        System.out.println("Request #" + r.getRequestId() + " | " + r.getDestination()
            + " | " + r.getTravelDate() + " to " + r.getReturnDate()
            + " | Rs." + r.getEstimatedExpense() + " | " + r.getStatus());
        boolean approve = readText("Decision (approve/reject): ").equalsIgnoreCase("approve");
        String remarks = readText("Remarks: ");
        String approver = readText("Manager name: ");
        approvalService.decide(requestId, approve, approver, remarks);
        System.out.println("Request #" + requestId + " has been "
            + (approve ? "Approved" : "Rejected") + ".");
    }
    private void printHistory() throws DataAccessException {
        int requestId = readInt("Request ID: ");
        List<ApprovalHistory> history = approvalService.historyOf(requestId);
        System.out.println();
        System.out.println("APPROVAL HISTORY OF REQUEST #" + requestId);
        if (history.isEmpty()) {
            System.out.println("(no decisions recorded yet)");
            return;
        }
        for (ApprovalHistory h : history) {
            System.out.println(h.getDecisionDate().format(DTF) + " | " + h.getDecision()
                + " by " + h.getApproverName() + " | Remarks: " + h.getRemarks());
        }
    }
    // ---------------- 3. master data (M1, M2, M3) ----------------
    private void masterData() throws DataAccessException {
        System.out.println("--- MASTER DATA ---");
        System.out.println("1. Departments");
        System.out.println("2. Employees");
        System.out.println("3. Eligibility Categories");
        int choice = readInt("Enter choice: ");
        try {
            if (choice == 1) departmentMenu();
            else if (choice == 2) employeeMenu();
            else if (choice == 3) categoryMenu();
            else System.out.println("Error: invalid choice");
        } catch (RecordNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    private void departmentMenu() throws DataAccessException, RecordNotFoundException {
        System.out.println("1. Add Department  2. List Departments  3. Update Expense Limit");
        int choice = readInt("Enter choice: ");
        if (choice == 1) {
            String name = readText("Department name: ");
            BigDecimal limit = readMoney("Department expense limit (Rs.): ");
            int id = departmentDAO.insert(new Department(name, limit));
            System.out.println("Department saved with ID " + id + ".");
        } else if (choice == 2) {
            printDepartments();
        } else if (choice == 3) {
            int id = readInt("Department ID: ");
            Department d = departmentDAO.findById(id);
            d.setExpenseLimit(readMoney("New expense limit (Rs.): "));
            departmentDAO.update(d);
            System.out.println("Department " + id + " updated.");
        } else {
            System.out.println("Error: invalid choice");
        }
    }
    private void employeeMenu() throws DataAccessException, RecordNotFoundException {
        System.out.println("1. Add Employee  2. List Employees  3. Deactivate Employee");
        int choice = readInt("Enter choice: ");
        if (choice == 1) {
            String name = readText("Employee name: ");
            String email = readText("E-mail: ");
            String phone = readText("Phone: ");
            printDepartments();
            int deptId = readInt("Department ID: ");
            printCategories();
            int catId = readInt("Eligibility category ID: ");
            LocalDate joined = readDate("Joined date (yyyy-mm-dd): ");
            int id = employeeDAO.insert(new Employee(name, email, phone, deptId, catId, joined));
            System.out.println("Employee saved with ID " + id + ".");
        } else if (choice == 2) {
            printEmployees();
        } else if (choice == 3) {
            int id = readInt("Employee ID: ");
            Employee e = employeeDAO.findById(id);
            e.setActive(false);
            employeeDAO.update(e);
            System.out.println("Employee " + id + " deactivated.");
        } else {
            System.out.println("Error: invalid choice");
        }
    }
    private void categoryMenu() throws DataAccessException, RecordNotFoundException {
        System.out.println("1. Add Category  2. List Categories  3. Update Expense Limit");
        int choice = readInt("Enter choice: ");
        if (choice == 1) {
            String name = readText("Category name: ");
            BigDecimal limit = readMoney("Maximum expense limit (Rs.): ");
            int id = categoryDAO.insert(new EligibilityCategory(name, limit));
            System.out.println("Eligibility category saved with ID " + id + ".");
        } else if (choice == 2) {
            printCategories();
        } else if (choice == 3) {
            int id = readInt("Category ID: ");
            EligibilityCategory c = categoryDAO.findById(id);
            c.setMaxExpenseLimit(readMoney("New maximum expense limit (Rs.): "));
            categoryDAO.update(c);
            System.out.println("Category " + id + " updated.");
        } else {
            System.out.println("Error: invalid choice");
        }
    }
    // ---------------- 4. reports (M11, M12, M13) ----------------
    private void reports() throws DataAccessException {
        System.out.println("--- REPORTS ---");
        System.out.println("1. Pending Requests Report");
        System.out.println("2. Department-wise Expense Report");
        System.out.println("3. Employee Travel History");
        int choice = readInt("Enter choice: ");
        try {
            if (choice == 1) {
                printRequests("PENDING REQUESTS REPORT", reportService.pendingReport());
            } else if (choice == 2) {
                printRows("DEPARTMENT-WISE EXPENSE REPORT (Approved requests)",
                    new String[]{ "Department", "Trips", "Total Expense" },
                    reportService.departmentExpenseReport());
            } else if (choice == 3) {
                int empId = readInt("Employee ID: ");
                printRows("TRAVEL HISTORY OF EMPLOYEE #" + empId,
                    new String[]{ "ID", "Destination", "Travel", "Return", "Expense", "Status", "Last Decision" },
                    reportService.employeeTravelHistory(empId));
            } else {
                System.out.println("Error: invalid choice");
            }
        } catch (RecordNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    // ---------------- printing helpers ----------------
    private void printRequests(String title, List<TravelRequest> list) {
        System.out.println();
        System.out.println(title);
        if (list.isEmpty()) {
            System.out.println("(no records found)");
            return;
        }
        System.out.printf("%-4s %-14s %-11s %-11s %-11s %-9s%n",
            "ID", "Destination", "Travel", "Return", "Expense", "Status");
        for (TravelRequest r : list) {
            System.out.printf("%-4d %-14s %-11s %-11s %-11s %-9s%n",
                r.getRequestId(), r.getDestination(), r.getTravelDate(),
                r.getReturnDate(), "Rs." + r.getEstimatedExpense(), r.getStatus());
        }
    }
    private void printRows(String title, String[] header, List<String[]> rows) {
        System.out.println();
        System.out.println(title);
        if (rows.isEmpty()) {
            System.out.println("(no records found)");
            return;
        }
        System.out.println(String.join(" | ", header));
        for (String[] row : rows) System.out.println(String.join(" | ", row));
    }
    private void printDepartments() throws DataAccessException {
        List<Department> list = departmentDAO.findAll();
        System.out.println();
        System.out.println("DEPARTMENTS");
        if (list.isEmpty()) {
            System.out.println("(no records found)");
            return;
        }
        System.out.printf("%-4s %-24s %-16s%n", "ID", "Name", "Expense Limit");
        for (Department d : list) {
            System.out.printf("%-4d %-24s %-16s%n",
                d.getDeptId(), d.getDeptName(), "Rs." + d.getExpenseLimit());
        }
    }
    private void printCategories() throws DataAccessException {
        List<EligibilityCategory> list = categoryDAO.findAll();
        System.out.println();
        System.out.println("ELIGIBILITY CATEGORIES");
        if (list.isEmpty()) {
            System.out.println("(no records found)");
            return;
        }
        System.out.printf("%-4s %-24s %-16s%n", "ID", "Name", "Max Expense Limit");
        for (EligibilityCategory c : list) {
            System.out.printf("%-4d %-24s %-16s%n",
                c.getCategoryId(), c.getCategoryName(), "Rs." + c.getMaxExpenseLimit());
        }
    }
    private void printEmployees() throws DataAccessException {
        List<Employee> list = employeeDAO.findAll();
        // Quick look-up maps for readable department and category names
        Map<Integer, String> deptNames = new HashMap<>();
        for (Department d : departmentDAO.findAll()) deptNames.put(d.getDeptId(), d.getDeptName());
        Map<Integer, String> catNames = new HashMap<>();
        for (EligibilityCategory c : categoryDAO.findAll()) catNames.put(c.getCategoryId(), c.getCategoryName());
        System.out.println();
        System.out.println("EMPLOYEES");
        if (list.isEmpty()) {
            System.out.println("(no records found)");
            return;
        }
        System.out.printf("%-4s %-15s %-24s %-16s %-13s %-8s%n",
            "ID", "Name", "E-mail", "Department", "Category", "Active");
        for (Employee e : list) {
            System.out.printf("%-4d %-15s %-24s %-16s %-13s %-8s%n",
                e.getEmpId(), e.getEmpName(), e.getEmail(),
                deptNames.getOrDefault(e.getDeptId(), "?"),
                catNames.getOrDefault(e.getCategoryId(), "?"),
                e.isActive() ? "Yes" : "No");
        }
    }
    // ---------------- input helpers ----------------
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a whole number");
            }
        }
    }
    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Error: value cannot be empty");
        }
    }
    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readText(prompt), DF);
            } catch (DateTimeParseException e) {
                System.out.println("Error: use the format yyyy-mm-dd");
            }
        }
    }
    private BigDecimal readMoney(String prompt) {
        while (true) {
            try {
                BigDecimal value = new BigDecimal(readText(prompt));
                if (value.signum() < 0) {
                    System.out.println("Error: amount cannot be negative");
                    continue;
                }
                return value.setScale(2);
            } catch (NumberFormatException e) {
                System.out.println("Error: enter a valid amount, e.g. 15000.00");
            }
        }
    }
}