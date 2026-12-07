package rwh.service;

import rwh.dao.ReportDAO;
import rwh.model.MonthlySummary;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/** Formats the monthly report using SQL-aggregated data. */
public class ReportService implements Reportable {
    private final ReportDAO reportDao;

    public ReportService(ReportDAO reportDao) { this.reportDao = reportDao; }

    public List<MonthlySummary> monthlySummaries(int year, int month) {
        return reportDao.monthlySummaries(year, month);
    }

    public double[] yearlyHarvest(int year) { return reportDao.yearlyHarvest(year); }
    public double[] yearlyUsage(int year) { return reportDao.yearlyUsage(year); }

    @Override
    public String generateReport(int year, int month) {
        List<MonthlySummary> rows = monthlySummaries(year, month);
        StringBuilder sb = new StringBuilder();
        sb.append("MONTHLY WATER HARVESTING REPORT - ")
          .append(Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH)).append(' ').append(year)
          .append("\n").append("=".repeat(100)).append('\n');
        sb.append(String.format("%-24s %10s %12s %12s %12s %12s %8s%n",
                "Building", "Rain (mm)", "Harvest (L)", "Stored (L)", "Used (L)", "Overflow (L)", "Tank %"));
        sb.append("-".repeat(100)).append('\n');

        double rain = 0, harvest = 0, stored = 0, used = 0, overflow = 0, utilSum = 0;
        for (MonthlySummary r : rows) {
            sb.append(String.format("%-24s %10.1f %,12.0f %,12.0f %,12.0f %,12.0f %7.1f%%%n",
                    trim(r.buildingName(), 24), r.rainfallMm(), r.harvestedL(), r.storedL(),
                    r.usedL(), r.overflowL(), r.tankUtilizationPercent()));
            rain += r.rainfallMm(); harvest += r.harvestedL(); stored += r.storedL();
            used += r.usedL(); overflow += r.overflowL(); utilSum += r.tankUtilizationPercent();
        }
        sb.append("-".repeat(100)).append('\n');
        sb.append(String.format("%-24s %10.1f %,12.0f %,12.0f %,12.0f %,12.0f %7.1f%%%n",
                "TOTAL", rain, harvest, stored, used, overflow, rows.isEmpty() ? 0 : utilSum / rows.size()));
        sb.append('\n');
        if (harvest > 0) {
            sb.append(String.format("Storage efficiency : %.1f%% of harvested water was stored%n", stored / harvest * 100));
            sb.append(String.format("Overflow           : %,.0f L (%.1f%%) - route to a recharge pit/well to restore groundwater%n",
                    overflow, overflow / harvest * 100));
        } else {
            sb.append("No rainfall harvested in this month.\n");
        }
        sb.append("Average current tank utilization shown in the Tank % column.\n");
        return sb.toString();
    }

    private static String trim(String s, int max) { return s.length() <= max ? s : s.substring(0, max - 1) + "~"; }
}
