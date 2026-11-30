// Data Access Object for the Approval_History table (read access).
// The insert happens inside TravelRequestDAO.decideRequest() so that the
// decision and the history row are stored in ONE transaction.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class ApprovalHistoryDAO {
    public List<ApprovalHistory> findByRequest(int requestId) throws DataAccessException {
        List<ApprovalHistory> list = new ArrayList<>();
        String sql = "SELECT * FROM Approval_History WHERE request_id = ? ORDER BY history_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ApprovalHistory(rs.getInt("history_id"), rs.getInt("request_id"),
                                                 rs.getString("approver_name"),
                                                 rs.getString("decision"), rs.getString("remarks"),
                                                 rs.getTimestamp("decision_date").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read approval history", e);
        }
        return list;
    }
}