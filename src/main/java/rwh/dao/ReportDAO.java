package rwh.dao;

import java.util.List;

import rwh.model.MonthlySummary;

/** SQL-backed reporting: the database performs joins and aggregation. */
public class ReportDAO {
    public List<MonthlySummary> monthlySummaries(int year, int month) {
        return JdbcHelper.query("""
                SELECT b.name, COALESCE(m.rainfall_mm, 0) AS rainfall_mm,
                       COALESCE(m.harvested, 0) AS harvested,
                       COALESCE(m.`stored`, 0) AS `stored`,
                       COALESCE(m.litres_used, 0) AS litres_used,
                       COALESCE(m.overflow, 0) AS overflow,
                       COALESCE(100.0 * t.current_level / NULLIF(t.capacity, 0), 0) AS utilization
                FROM building b
                LEFT JOIN monthly_water_summary m ON b.id = m.building_id
                    AND m.report_year = ? AND m.report_month = ?
                LEFT JOIN tank t ON b.id = t.building_id
                ORDER BY b.name, b.id
                """, rs -> new MonthlySummary(rs.getString("name"), rs.getDouble("rainfall_mm"),
                rs.getDouble("harvested"), rs.getDouble("stored"), rs.getDouble("litres_used"),
                rs.getDouble("overflow"), rs.getDouble("utilization")), year, month);
    }

    private record MonthTotals(int month, double harvested, double used) { }

    private List<MonthTotals> yearlyTotals(int year) {
        return JdbcHelper.query("""
                SELECT report_month, SUM(harvested) AS harvested, SUM(litres_used) AS used
                FROM monthly_water_summary WHERE report_year = ?
                GROUP BY report_month ORDER BY report_month
                """, rs -> new MonthTotals(rs.getInt("report_month"), rs.getDouble("harvested"),
                rs.getDouble("used")), year);
    }

    public double[] yearlyHarvest(int year) {
        double[] totals = new double[12];
        for (MonthTotals row : yearlyTotals(year)) totals[row.month() - 1] = row.harvested();
        return totals;
    }

    public double[] yearlyUsage(int year) {
        double[] totals = new double[12];
        for (MonthTotals row : yearlyTotals(year)) totals[row.month() - 1] = row.used();
        return totals;
    }
}
