// Manager-side business logic: the decision workflow (modules M8, M10).
import java.util.List;
public class ApprovalService {
    private final TravelRequestDAO requestDAO = new TravelRequestDAO();
    private final ApprovalHistoryDAO historyDAO = new ApprovalHistoryDAO();
    // ---------- M8: the manager's work queue ----------
    public List<TravelRequest> pendingRequests() throws DataAccessException {
        return requestDAO.findPending();
    }
    public TravelRequest viewRequest(int requestId)
            throws DataAccessException, RecordNotFoundException {
        return requestDAO.findById(requestId);
    }
    // ---------- M8 + M10: approve or reject a pending request ----------
    // The storage itself (status update + history row in ONE transaction)
    // lives in TravelRequestDAO.decideRequest().
    public void decide(int requestId, boolean approve, String approverName, String remarks)
            throws DataAccessException, RecordNotFoundException {
        String decision = approve ? TravelRequest.APPROVED : TravelRequest.REJECTED;
        boolean decided = requestDAO.decideRequest(requestId, decision, approverName, remarks);
        if (!decided) {
            throw new RecordNotFoundException("Request #" + requestId
                + " is not pending (already decided or unknown)");
        }
    }
    // ---------- M10: decision log of one request ----------
    public List<ApprovalHistory> historyOf(int requestId) throws DataAccessException {
        return historyDAO.findByRequest(requestId);
    }
}