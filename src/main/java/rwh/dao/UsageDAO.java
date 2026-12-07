package rwh.dao;

import rwh.model.UsageRecord;

import java.sql.Date;
import java.util.List;
import java.sql.Connection;

public class UsageDAO implements DAO<UsageRecord> {
    private static final JdbcHelper.RowMapper<UsageRecord> MAPPER = rs -> new UsageRecord(
            rs.getInt("id"), rs.getInt("building_id"), rs.getDate("use_date").toLocalDate(),
            rs.getDouble("litres"), rs.getString("purpose"));

    @Override
    public int insert(UsageRecord u) {
        return JdbcHelper.insert("INSERT INTO usage_log(building_id, use_date, litres, purpose) VALUES(?,?,?,?)",
                u.buildingId(), Date.valueOf(u.date()), u.litres(), u.purpose());
    }

    public int insert(Connection c, UsageRecord u) {
        return JdbcHelper.insert(c, "INSERT INTO usage_log(building_id, use_date, litres, purpose) VALUES(?,?,?,?)",
                u.buildingId(), Date.valueOf(u.date()), u.litres(), u.purpose());
    }

    @Override
    public List<UsageRecord> findAll() {
        return JdbcHelper.query("SELECT * FROM usage_log ORDER BY use_date DESC, id DESC", MAPPER);
    }

    public List<UsageRecord> findByMonth(int year, int month) {
        return JdbcHelper.query("SELECT * FROM usage_log WHERE use_date >= ? AND use_date < ?", MAPPER,
                JdbcHelper.monthStart(year, month), JdbcHelper.monthEnd(year, month));
    }

    public List<UsageRecord> findByYear(int year) {
        return JdbcHelper.query("SELECT * FROM usage_log WHERE use_date >= ? AND use_date < ?", MAPPER,
                JdbcHelper.yearStart(year), JdbcHelper.yearEnd(year));
    }

    @Override
    public void delete(int id) {
        JdbcHelper.update("DELETE FROM usage_log WHERE id = ?", id);
    }
}
