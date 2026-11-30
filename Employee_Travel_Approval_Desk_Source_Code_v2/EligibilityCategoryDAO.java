// Data Access Object for the Eligibility_Category table
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
public class EligibilityCategoryDAO {
    public int insert(EligibilityCategory c) throws DataAccessException {
        String sql = "INSERT INTO Eligibility_Category (category_name, max_expense_limit) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCategoryName());
            ps.setBigDecimal(2, c.getMaxExpenseLimit());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save eligibility category", e);
        }
    }
    public List<EligibilityCategory> findAll() throws DataAccessException {
        List<EligibilityCategory> list = new ArrayList<>();
        String sql = "SELECT * FROM Eligibility_Category ORDER BY category_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Could not read eligibility categories", e);
        }
        return list;
    }
    public EligibilityCategory findById(int categoryId)
            throws DataAccessException, RecordNotFoundException {
        String sql = "SELECT * FROM Eligibility_Category WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new RecordNotFoundException("No eligibility category found with ID " + categoryId);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not search eligibility categories", e);
        }
    }
    public boolean update(EligibilityCategory c) throws DataAccessException {
        String sql = "UPDATE Eligibility_Category SET category_name = ?, max_expense_limit = ? WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCategoryName());
            ps.setBigDecimal(2, c.getMaxExpenseLimit());
            ps.setInt(3, c.getCategoryId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not update eligibility category", e);
        }
    }
    private EligibilityCategory mapRow(ResultSet rs) throws SQLException {
        return new EligibilityCategory(rs.getInt("category_id"), rs.getString("category_name"),
                                       rs.getBigDecimal("max_expense_limit"));
    }
}