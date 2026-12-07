package rwh.dao;

import rwh.model.Building;
import rwh.model.RoofSurface;

import java.util.List;

public class BuildingDAO implements DAO<Building> {
    private static final JdbcHelper.RowMapper<Building> MAPPER = rs -> new Building(
            rs.getInt("id"), rs.getString("name"), rs.getDouble("roof_area"),
            RoofSurface.fromType(rs.getString("roof_type")));

    @Override
    public int insert(Building b) {
        return JdbcHelper.insert("INSERT INTO building(name, roof_area, roof_type) VALUES(?,?,?)",
                b.getName(), b.getRoofAreaSqM(), b.getRoof().getType());
    }

    @Override
    public List<Building> findAll() {
        return JdbcHelper.query("SELECT * FROM building ORDER BY name", MAPPER);
    }

    public Building findById(int id) {
        List<Building> list = JdbcHelper.query("SELECT * FROM building WHERE id = ?", MAPPER, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** Related tank / rainfall / usage rows are removed by ON DELETE CASCADE. */
    @Override
    public void delete(int id) {
        JdbcHelper.update("DELETE FROM building WHERE id = ?", id);
    }
}
