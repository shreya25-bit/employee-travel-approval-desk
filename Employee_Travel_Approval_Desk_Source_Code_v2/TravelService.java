// Business logic for submitting and tracking travel requests.
// Every rule of the organisation is enforced here (modules M4-M7, M9).
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public class TravelService {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final EligibilityCategoryDAO categoryDAO = new EligibilityCategoryDAO();
    private final TravelRequestDAO requestDAO = new TravelRequestDAO();
    // ---------- M4: accept a request only after ALL validations pass ----------
    public int submitRequest(int empId, String destination, String purpose,
                             LocalDate travelDate, LocalDate returnDate, BigDecimal expense)
            throws ValidationException, DataAccessException {
        Employee emp;
        try {
            emp = employeeDAO.findById(empId);
        } catch (RecordNotFoundException e) {
            throw new ValidationException("Employee #" + empId + " does not exist");
        }
        if (!emp.isActive()) {
            throw new ValidationException("Employee #" + empId + " is inactive; "
                                        + "only active employees can submit requests");
        }
        validateDates(travelDate, returnDate);                  // M5
        validateExpenseLimit(emp.getCategoryId(), expense);     // M6
        validateNoOverlap(empId, travelDate, returnDate);       // M7
        TravelRequest request = new TravelRequest(empId, destination, purpose,
                                                  travelDate, returnDate, expense);
        return requestDAO.insert(request);                      // saved with status Pending
    }
    // ---------- M5: travel date validation (BR-03) ----------
    private void validateDates(LocalDate travelDate, LocalDate returnDate)
            throws ValidationException {
        if (travelDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Travel date " + travelDate + " is in the past");
        }
        if (returnDate.isBefore(travelDate)) {
            throw new ValidationException("Return date " + returnDate
                                        + " is before travel date " + travelDate);
        }
    }
    // ---------- M6: expense limit validation (BR-04, uses BigDecimal) ----------
    private void validateExpenseLimit(int categoryId, BigDecimal expense)
            throws ValidationException, DataAccessException {
        EligibilityCategory category;
        try {
            category = categoryDAO.findById(categoryId);
        } catch (RecordNotFoundException e) {
            throw new ValidationException("Employee has no valid eligibility category");
        }
        if (expense.compareTo(category.getMaxExpenseLimit()) > 0) {
            throw new ValidationException("Estimated expense Rs." + expense
                + " exceeds the limit Rs." + category.getMaxExpenseLimit()
                + " of category '" + category.getCategoryName() + "'");
        }
    }
    // ---------- M7: overlapping travel detection (BR-05) ----------
    private void validateNoOverlap(int empId, LocalDate travelDate, LocalDate returnDate)
            throws ValidationException, DataAccessException {
        List<TravelRequest> clashes = requestDAO.findOverlapping(empId, travelDate, returnDate);
        if (!clashes.isEmpty()) {
            TravelRequest clash = clashes.get(0);
            throw new ValidationException("Dates overlap with request #" + clash.getRequestId()
                + " (" + clash.getTravelDate() + " to " + clash.getReturnDate() + ")");
        }
    }
    // ---------- M9: status tracking for one employee ----------
    public List<TravelRequest> trackStatus(int empId)
            throws DataAccessException, RecordNotFoundException {
        employeeDAO.findById(empId);          // ensures the employee exists
        return requestDAO.findByEmployee(empId);
    }
}