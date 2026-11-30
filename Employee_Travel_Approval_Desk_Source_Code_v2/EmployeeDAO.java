// Data Access Object for the Employee table
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
public class EmployeeDAO {
    public int insert(Employee e) throws DataAccessException {
        String sql = "INSERT INTO Employee (emp_name, email, phone, dept_id, category_id, joined_date, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, 1)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getEmpName());
            ps.setString(2, e.getEmail());
            ps.setString(3, e.getPhone());
            ps.setInt(4, e.getDeptId());
            ps.setInt(5, e.getCategoryId());
            ps.setDate(6, Date.valueOf(e.getJoinedDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not save employee (duplicate e-mail?)", ex);
        }
    }
    public List<Employee> findAll() throws DataAccessException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM Employee ORDER BY emp_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException ex) {
            throw new DataAccessException("Could not read employees", ex);
        }
        return list;
    }
    public Employee findById(int empId) throws DataAccessException, RecordNotFoundException {
        String sql = "SELECT * FROM Employee WHERE emp_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new RecordNotFoundException("No employee found with ID " + empId);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Could not search employees", ex);
        }
    }
    public boolean update(Employee e) throws DataAccessException {
        String sql = "UPDATE Employee SET emp_name = ?, email = ?, phone = ?, dept_id = ?, "
                   + "category_id = ?, is_active = ? WHERE emp_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getEmpName());
            ps.setString(2, e.getEmail());
            ps.setString(3, e.getPhone());
            ps.setInt(4, e.getDeptId());
            ps.setInt(5, e.getCategoryId());
            ps.setBoolean(6, e.isActive());
            ps.setInt(7, e.getEmpId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Could not update employee", ex);
        }
    }
    private Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(rs.getInt("emp_id"), rs.getString("emp_name"), rs.getString("email"),
                            rs.getString("phone"), rs.getInt("dept_id"), rs.getInt("category_id"),
                            rs.getDate("joined_date") == null ? null : rs.getDate("joined_date").toLocalDate(),
                            rs.getBoolean("is_active"));
    }
}