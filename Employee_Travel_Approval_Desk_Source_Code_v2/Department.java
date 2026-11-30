// Model class: one department of the organisation (master data, table: Department)
import java.math.BigDecimal;
public class Department {
    private int deptId;
    private String deptName;
    private BigDecimal expenseLimit;          // reference limit used by reports
    public Department(String deptName, BigDecimal expenseLimit) {
        this.deptName = deptName;
        this.expenseLimit = expenseLimit;
    }
    // Full constructor used when the row is read back from the database
    public Department(int deptId, String deptName, BigDecimal expenseLimit) {
        this(deptName, expenseLimit);
        this.deptId = deptId;
    }
    public int getDeptId() { return deptId; }
    public String getDeptName() { return deptName; }
    public BigDecimal getExpenseLimit() { return expenseLimit; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public void setExpenseLimit(BigDecimal expenseLimit) { this.expenseLimit = expenseLimit; }
}