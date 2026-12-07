package rwh.model;

/** One row of the monthly report (one building). */
public record MonthlySummary(String buildingName, double rainfallMm, double harvestedL,
                             double storedL, double usedL, double overflowL,
                             double tankUtilizationPercent) { }
