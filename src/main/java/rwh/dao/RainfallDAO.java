package rwh.dao;

import rwh.model.RainfallRecord;

import java.sql.Date;
import java.util.List;
import java.sql.Connection;

public class RainfallDAO implements DAO<RainfallRecord> {
    private static final JdbcHelper.RowMapper<RainfallRecord> MAPPER = rs -> new RainfallRecord(
            rs.getInt("id"), rs.getInt("building_id"),
            rs.getDate("rain_date").toLocalDate(), rs.getDouble("rainfall_mm"));

    @Override
    public int insert(RainfallRecord r) {
        return JdbcHelper.insert("INSERT INTO rainfall(building_id, rain_date, rainfall_mm) VALUES(?,?,?)",
                r.buildingId(), Date.valueOf(r.date()), r.rainfallMm());
    }

    public int insert(Connection c, RainfallRecord r) {
        return JdbcHelper.insert(c, "INSERT INTO rainfall(building_id, rain_date, rainfall_mm) VALUES(?,?,?)",
                r.buildingId(), Date.valueOf(r.date()), r.rainfallMm());
    }

    @Override
    public List<RainfallRecord> findAll() {
        return JdbcHelper.query("SELECT * FROM rainfall ORDER BY rain_date DESC, id DESC", MAPPER);
    }

    public List<RainfallRecord> findByMonth(int year, int month) {
        return JdbcHelper.query("SELECT * FROM rainfall WHERE rain_date >= ? AND rain_date < ?", MAPPER,
                JdbcHelper.monthStart(year, month), JdbcHelper.monthEnd(year, month));
    }

    @Override
    public void delete(int id) {
        JdbcHelper.update("DELETE FROM rainfall WHERE id = ?", id);
    }
}
