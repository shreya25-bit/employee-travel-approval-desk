// Data Access Object for the Travel_Request table. This class also contains
// the transactional decision method and the two report queries (M12, M13).
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class TravelRequestDAO {
    public int insert(TravelRequest r) throws DataAccessException {
        String sql = "INSERT INTO Travel_Request (emp_id, destination, purpose, travel_date, return_date, estimated_expense) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";       // status defaults to 'Pending'
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getEmpId());
            ps.setString(2, r.getDestination());
            ps.setString(3, r.getPurpose());
            ps.setDate(4, Date.valueOf(r.getTravelDate()));
            ps.setDate(5, Date.valueOf(r.getReturnDate()));
            ps.setBigDecimal(6, r.getEstimatedExpense());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save travel request", e);
        }
    }
    public TravelRequest findById(int requestId) throws DataAccessException, RecordNotFoundException {
        String sql = "SELECT * FROM Travel_Request WHERE request_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new RecordNotFoundException("No travel request found with ID " + requestId);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not search travel requests", e);
        }
    }
    // All requests of one employee (status tracking M9)
    public List<TravelRequest> findByEmployee(int empId) throws DataAccessException {
        List<TravelRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM Travel_Request WHERE emp_id = ? ORDER BY travel_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read travel requests", e);
        }
        return list;
    }
    // Manager work queue (M8, M11): newest first
    public List<TravelRequest> findPending() throws DataAccessException {
        List<TravelRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM Travel_Request WHERE status = 'Pending' ORDER BY request_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Could not read pending requests", e);
        }
        return list;
    }
    // Overlap detection (M7): an existing Pending/Approved request of the same
    // employee clashes when it starts on/before the new return date and ends
    // on/after the new travel date (classic interval-overlap test, BR-05).
    public List<TravelRequest> findOverlapping(int empId, LocalDate travelDate, LocalDate returnDate)
            throws DataAccessException {
        List<TravelRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM Travel_Request WHERE emp_id = ? "
                   + "AND status IN ('Pending','Approved') "
                   + "AND travel_date <= ? AND return_date >= ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setDate(2, Date.valueOf(returnDate));
            ps.setDate(3, Date.valueOf(travelDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check overlapping travel", e);
        }
        return list;
    }
    // ---------- M8 + M10: one transaction that stores the decision ----------
    // The status update and the history row are saved together or not at all.
    public boolean decideRequest(int requestId, String decision,
                                 String approverName, String remarks) throws DataAccessException {
        String sqlStatus  = "UPDATE Travel_Request SET status = ? WHERE request_id = ? AND status = 'Pending'";
        String sqlHistory = "INSERT INTO Approval_History (request_id, approver_name, decision, remarks) VALUES (?, ?, ?, ?)";
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);                        // start transaction
            int rows;
            try (PreparedStatement ps = con.prepareStatement(sqlStatus)) {
                ps.setString(1, decision);
                ps.setInt(2, requestId);
                rows = ps.executeUpdate();
            }
            if (rows == 0) {                                 // unknown id or already decided
                con.rollback();
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sqlHistory)) {
                ps.setInt(1, requestId);
                ps.setString(2, approverName);
                ps.setString(3, decision);
                ps.setString(4, remarks);
                ps.executeUpdate();
            }
            con.commit();                                    // both writes saved together
            return true;
        } catch (SQLException e) {
            if (con != null) try { con.rollback(); } catch (SQLException ignored) { }
            throw new DataAccessException("Decision could not be saved", e);
        } finally {
            if (con != null) try { con.setAutoCommit(true); con.close(); } catch (SQLException ignored) { }
        }
    }
    // ---------- M12: department-wise approved expense (JOIN + GROUP BY) ----------
    public List<String[]> approvedExpenseByDepartment() throws DataAccessException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT d.dept_name, COUNT(*) AS trips, SUM(r.estimated_expense) AS total "
                   + "FROM Travel_Request r "
                   + "JOIN Employee e ON r.emp_id = e.emp_id "
                   + "JOIN Department d ON e.dept_id = d.dept_id "
                   + "WHERE r.status = 'Approved' "
                   + "GROUP BY d.dept_name ORDER BY d.dept_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{ rs.getString("dept_name"),
                                       String.valueOf(rs.getLong("trips")),
                                       "Rs." + rs.getBigDecimal("total") });
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not build department expense report", e);
        }
        return rows;
    }
    // ---------- M13: one employee's requests with the latest decision ----------
    public List<String[]> findEmployeeHistory(int empId) throws DataAccessException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT r.request_id, r.destination, r.travel_date, r.return_date, "
                   + "r.estimated_expense, r.status, "
                   + "IFNULL((SELECT CONCAT(h.decision, ': ', h.remarks) FROM Approval_History h "
                   + "        WHERE h.request_id = r.request_id "
                   + "        ORDER BY h.history_id DESC LIMIT 1), 'No decision yet') AS last_decision "
                   + "FROM Travel_Request r WHERE r.emp_id = ? ORDER BY r.travel_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{ "#" + rs.getInt("request_id"),
                                           rs.getString("destination"),
                                           rs.getDate("travel_date").toString(),
                                           rs.getDate("return_date").toString(),
                                           "Rs." + rs.getBigDecimal("estimated_expense"),
                                           rs.getString("status"),
                                           rs.getString("last_decision") });
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not build employee travel history", e);
        }
        return rows;
    }
    private TravelRequest mapRow(ResultSet rs) throws SQLException {
        return new TravelRequest(rs.getInt("request_id"), rs.getInt("emp_id"),
                                 rs.getString("destination"), rs.getString("purpose"),
                                 rs.getDate("travel_date").toLocalDate(),
                                 rs.getDate("return_date").toLocalDate(),
                                 rs.getBigDecimal("estimated_expense"),
                                 rs.getString("status"),
                                 rs.getTimestamp("created_date") == null ? null
                                         : rs.getTimestamp("created_date").toLocalDateTime());
    }
}