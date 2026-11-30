// Model class: one employee linked to a department and an eligibility category
// (master data, table: Employee)
import java.time.LocalDate;
public class Employee {
    private int empId;
    private String empName;
    private String email;
    private String phone;
    private int deptId;
    private int categoryId;
    private LocalDate joinedDate;
    private boolean active;                   // BR-02: only active employees may travel
    public Employee(String empName, String email, String phone,
                    int deptId, int categoryId, LocalDate joinedDate) {
        this.empName = empName;
        this.email = email;
        this.phone = phone;
        this.deptId = deptId;
        this.categoryId = categoryId;
        this.joinedDate = joinedDate;
        this.active = true;
    }
    // Full constructor used when the row is read back from the database
    public Employee(int empId, String empName, String email, String phone,
                    int deptId, int categoryId, LocalDate joinedDate, boolean active) {
        this(empName, email, phone, deptId, categoryId, joinedDate);
        this.empId = empId;
        this.active = active;
    }
    public int getEmpId() { return empId; }
    public String getEmpName() { return empName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getDeptId() { return deptId; }
    public int getCategoryId() { return categoryId; }
    public LocalDate getJoinedDate() { return joinedDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}