// Model class: one travel request with its lifecycle status
// (transactional data, table: Travel_Request)
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
public class TravelRequest {
    // The status vocabulary is fixed by business rule BR-08
    public static final String PENDING = "Pending";
    public static final String APPROVED = "Approved";
    public static final String REJECTED = "Rejected";
    private int requestId;
    private int empId;
    private String destination;
    private String purpose;
    private LocalDate travelDate;
    private LocalDate returnDate;
    private BigDecimal estimatedExpense;
    private String status;
    private LocalDateTime createdDate;
    // Constructor for a NEW request: status always starts as Pending (BR-06)
    public TravelRequest(int empId, String destination, String purpose,
                         LocalDate travelDate, LocalDate returnDate, BigDecimal estimatedExpense) {
        this.empId = empId;
        this.destination = destination;
        this.purpose = purpose;
        this.travelDate = travelDate;
        this.returnDate = returnDate;
        this.estimatedExpense = estimatedExpense;
        this.status = PENDING;
    }
    // Full constructor used when the row is read back from the database
    public TravelRequest(int requestId, int empId, String destination, String purpose,
                         LocalDate travelDate, LocalDate returnDate,
                         BigDecimal estimatedExpense, String status, LocalDateTime createdDate) {
        this(empId, destination, purpose, travelDate, returnDate, estimatedExpense);
        this.requestId = requestId;
        this.status = status;
        this.createdDate = createdDate;
    }
    // Classic interval-overlap test used by validation rule BR-05:
    // two date ranges overlap when each starts before the other one ends
    public boolean overlaps(TravelRequest other) {
        return !this.travelDate.isAfter(other.returnDate)
            && !other.travelDate.isAfter(this.returnDate);
    }
    public int getRequestId() { return requestId; }
    public int getEmpId() { return empId; }
    public String getDestination() { return destination; }
    public String getPurpose() { return purpose; }
    public LocalDate getTravelDate() { return travelDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BigDecimal getEstimatedExpense() { return estimatedExpense; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedDate() { return createdDate; }
}