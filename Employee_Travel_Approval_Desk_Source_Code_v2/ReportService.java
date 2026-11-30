// The three operational reports (modules M11, M12, M13).
import java.util.List;
public class ReportService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final TravelRequestDAO requestDAO = new TravelRequestDAO();
    // M11: pending requests report
    public List<TravelRequest> pendingReport() throws DataAccessException {
        return requestDAO.findPending();
    }
    // M12: department-wise expense of Approved requests (SQL GROUP BY)
    public List<String[]> departmentExpenseReport() throws DataAccessException {
        return requestDAO.approvedExpenseByDepartment();
    }
    // M13: one employee's complete travel history with decisions
    public List<String[]> employeeTravelHistory(int empId)
            throws DataAccessException, RecordNotFoundException {
        employeeDAO.findById(empId);          // ensures the employee exists
        return requestDAO.findEmployeeHistory(empId);
    }
}