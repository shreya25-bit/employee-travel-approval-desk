// Model class: one row of the approval history (append-only decision log,
// table: Approval_History)
import java.time.LocalDateTime;
public class ApprovalHistory {
    private int historyId;
    private int requestId;
    private String approverName;
    private String decision;                  // Approved / Rejected
    private String remarks;
    private LocalDateTime decisionDate;
    public ApprovalHistory(int requestId, String approverName, String decision, String remarks) {
        this.requestId = requestId;
        this.approverName = approverName;
        this.decision = decision;
        this.remarks = remarks;
    }
    // Full constructor used when the row is read back from the database
    public ApprovalHistory(int historyId, int requestId, String approverName,
                           String decision, String remarks, LocalDateTime decisionDate) {
        this(requestId, approverName, decision, remarks);
        this.historyId = historyId;
        this.decisionDate = decisionDate;
    }
    public int getHistoryId() { return historyId; }
    public int getRequestId() { return requestId; }
    public String getApproverName() { return approverName; }
    public String getDecision() { return decision; }
    public String getRemarks() { return remarks; }
    public LocalDateTime getDecisionDate() { return decisionDate; }
}