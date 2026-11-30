// Data Access Object for the Department table

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {

    public int insert(Department d) throws DataAccessException {
        String sql = "INSERT INTO Department (dept_name, expense_limit) VALUES (?, ?)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            ps.setString(1, d.getDeptName());
            ps.setBigDecimal(2, d.getExpenseLimit());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            return -1;

        } catch (SQLException e) {
            throw new DataAccessException("Could not save department", e);
        }
    }

    public List<Department> findAll() throws DataAccessException {

        List<Department> list = new ArrayList<>();

        String sql = "SELECT * FROM Department ORDER BY dept_id";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            throw new DataAccessException("Could not read departments", e);
        }

        return list;
    }

    public Department findById(int deptId)
            throws DataAccessException, RecordNotFoundException {

        String sql = "SELECT * FROM Department WHERE dept_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, deptId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }

                throw new RecordNotFoundException(
                        "No department found with ID " + deptId);
            }

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not search departments", e);
        }
    }

    public boolean update(Department d) throws DataAccessException {

        String sql =
                "UPDATE Department " +
                "SET dept_name = ?, expense_limit = ? " +
                "WHERE dept_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, d.getDeptName());
            ps.setBigDecimal(2, d.getExpenseLimit());
            ps.setInt(3, d.getDeptId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException(
                    "Could not update department", e);
        }
    }

    private Department mapRow(ResultSet rs) throws SQLException {

        return new Department(
                rs.getInt("dept_id"),
                rs.getString("dept_name"),
                rs.getBigDecimal("expense_limit")
        );
    }
}