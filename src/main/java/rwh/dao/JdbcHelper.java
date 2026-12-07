package rwh.dao;

import rwh.exception.DataAccessException;
import rwh.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Small JDBC helper so each DAO only contains SQL and a row mapper. */
final class JdbcHelper {
    @FunctionalInterface
    interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    private JdbcHelper() { }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    /** INSERT; returns generated key. */
    static int insert(String sql, Object... params) {
        try (Connection c = DBConnection.get()) { return insert(c, sql, params); }
        catch (SQLException e) { throw error(e); }
    }

    static int insert(Connection c, String sql, Object... params) {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) { throw error(e); }
    }

    /** UPDATE / DELETE. */
    static void update(String sql, Object... params) {
        try (Connection c = DBConnection.get()) { update(c, sql, params); }
        catch (SQLException e) { throw error(e); }
    }

    static void update(Connection c, String sql, Object... params) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            ps.executeUpdate();
        } catch (SQLException e) { throw error(e); }
    }

    /** SELECT mapped to a list. */
    static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = DBConnection.get()) { return query(c, sql, mapper, params); }
        catch (SQLException e) { throw error(e); }
    }

    static <T> List<T> query(Connection c, String sql, RowMapper<T> mapper, Object... params) {
        List<T> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapper.map(rs));
            }
        } catch (SQLException e) { throw error(e); }
        return result;
    }

    private static DataAccessException error(SQLException e) {
        return new DataAccessException("Database error: " + e.getMessage(), e);
    }

    /** Half-open DATE ranges allow MySQL to use the date indexes. */
    static java.sql.Date monthStart(int year, int month) {
        return java.sql.Date.valueOf(java.time.LocalDate.of(year, month, 1));
    }
    static java.sql.Date monthEnd(int year, int month) {
        return java.sql.Date.valueOf(java.time.LocalDate.of(year, month, 1).plusMonths(1));
    }
    static java.sql.Date yearStart(int year) { return monthStart(year, 1); }
    static java.sql.Date yearEnd(int year) { return monthStart(year + 1, 1); }
}
