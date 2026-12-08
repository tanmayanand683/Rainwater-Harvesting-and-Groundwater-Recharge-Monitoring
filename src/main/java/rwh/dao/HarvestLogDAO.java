package rwh.dao;

import java.sql.Connection;
import java.sql.Date;
import java.util.List;

import rwh.model.HarvestLog;

public class HarvestLogDAO implements DAO<HarvestLog> {
    private static final JdbcHelper.RowMapper<HarvestLog> MAPPER = rs -> new HarvestLog(
            rs.getInt("id"), rs.getInt("building_id"), rs.getDate("log_date").toLocalDate(),
            rs.getDouble("harvested"), rs.getDouble("stored"), rs.getDouble("overflow"));

    @Override
    public int insert(HarvestLog h) {
        return JdbcHelper.insert(
                "INSERT INTO harvest_log(building_id, log_date, harvested, `stored`, overflow) VALUES(?,?,?,?,?)",
                h.buildingId(), Date.valueOf(h.date()), h.harvestedL(), h.storedL(), h.overflowL());
    }

    public int insert(Connection c, HarvestLog h) {
        return JdbcHelper.insert(c, 
                "INSERT INTO harvest_log(building_id, log_date, harvested, `stored`, overflow) VALUES(?,?,?,?,?)",
                h.buildingId(), Date.valueOf(h.date()), h.harvestedL(), h.storedL(), h.overflowL());
    }

    @Override
    public List<HarvestLog> findAll() {
        return JdbcHelper.query("SELECT * FROM harvest_log ORDER BY log_date DESC, id DESC", MAPPER);
    }

    public List<HarvestLog> findByMonth(int year, int month) {
        return JdbcHelper.query("SELECT * FROM harvest_log WHERE log_date >= ? AND log_date < ?", MAPPER,
                JdbcHelper.monthStart(year, month), JdbcHelper.monthEnd(year, month));
    }

    public List<HarvestLog> findByYear(int year) {
        return JdbcHelper.query("SELECT * FROM harvest_log WHERE log_date >= ? AND log_date < ?", MAPPER,
                JdbcHelper.yearStart(year), JdbcHelper.yearEnd(year));
    }

    @Override
    public void delete(int id) {
        JdbcHelper.update("DELETE FROM harvest_log WHERE id = ?", id);
    }
}
