package rwh.dao;

import rwh.model.StorageTank;

import java.util.List;
import java.sql.Connection;

public class TankDAO implements DAO<StorageTank> {
    private static final JdbcHelper.RowMapper<StorageTank> MAPPER = rs -> new StorageTank(
            rs.getInt("id"), rs.getInt("building_id"), rs.getDouble("capacity"), rs.getDouble("current_level"));

    /** Insert, or update capacity/level if the building already has a tank (one tank per building). */
    @Override
    public int insert(StorageTank t) {
        return JdbcHelper.insert(
                "INSERT INTO tank(building_id, capacity, current_level) VALUES(?,?,?) " +
                "ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id), capacity = ?, current_level = ?",
                t.getBuildingId(), t.getCapacityL(), t.getCurrentLevelL(),
                t.getCapacityL(), t.getCurrentLevelL());
    }

    public int insert(Connection c, StorageTank t) {
        return JdbcHelper.insert(c, 
                "INSERT INTO tank(building_id, capacity, current_level) VALUES(?,?,?) " +
                "ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id), capacity = ?, current_level = ?",
                t.getBuildingId(), t.getCapacityL(), t.getCurrentLevelL(),
                t.getCapacityL(), t.getCurrentLevelL());
    }

    @Override
    public List<StorageTank> findAll() {
        return JdbcHelper.query("SELECT * FROM tank ORDER BY building_id", MAPPER);
    }

    public StorageTank findByBuilding(int buildingId) {
        List<StorageTank> list = JdbcHelper.query("SELECT * FROM tank WHERE building_id = ?", MAPPER, buildingId);
        return list.isEmpty() ? null : list.get(0);
    }

    public void updateLevel(int tankId, double level) {
        JdbcHelper.update("UPDATE tank SET current_level = ? WHERE id = ?", level, tankId);
    }

    /** Lock the building row before any read-modify-write operation, even if no tank exists yet. */
    public void lockBuilding(Connection c, int buildingId) {
        if (JdbcHelper.query(c, "SELECT id FROM building WHERE id = ? FOR UPDATE",
                rs -> rs.getInt(1), buildingId).isEmpty()) {
            throw new rwh.exception.InvalidInputException("Building no longer exists");
        }
    }

    public StorageTank findByBuilding(Connection c, int buildingId) {
        List<StorageTank> list = JdbcHelper.query(c, "SELECT * FROM tank WHERE building_id = ? FOR UPDATE", MAPPER, buildingId);
        return list.isEmpty() ? null : list.get(0);
    }

    public void updateLevel(Connection c, int tankId, double level) {
        JdbcHelper.update(c, "UPDATE tank SET current_level = ? WHERE id = ?", level, tankId);
    }

    @Override
    public void delete(int id) {
        JdbcHelper.update("DELETE FROM tank WHERE id = ?", id);
    }
}
