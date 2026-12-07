package rwh.util;

import rwh.model.MonthlySummary;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/** File handling: writes reports to TXT / CSV files. */
public final class FileExporter {
    private FileExporter() { }

    public static void exportText(String path, String content) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.print(content);
        }
    }

    public static void exportCsv(String path, List<MonthlySummary> rows) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("Building,Rainfall (mm),Harvested (L),Stored (L),Used (L),Overflow (L),Tank utilization (%)");
            for (MonthlySummary r : rows) {
                pw.printf("\"%s\",%.1f,%.1f,%.1f,%.1f,%.1f,%.1f%n",
                        r.buildingName().replace("\"", "\"\""), r.rainfallMm(), r.harvestedL(),
                        r.storedL(), r.usedL(), r.overflowL(), r.tankUtilizationPercent());
            }
        }
    }
}
