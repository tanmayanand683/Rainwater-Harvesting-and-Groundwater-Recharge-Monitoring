package rwh.service;

import rwh.exception.InvalidInputException;
import rwh.model.Building;

/** Harvest (L) = roof area (m2) x rainfall (mm) x runoff coefficient. 1 mm on 1 m2 = 1 L. */
public final class HarvestCalculator {
    public static final double LITRES_PER_MM_PER_SQM = 1.0;
    public static final double MAX_RAINFALL_MM = 1000.0;   // sanity limit for a single entry

    private HarvestCalculator() { }

    /** Overload 1: raw values. */
    public static double calculate(double areaSqM, double rainfallMm, double coefficient) {
        if (areaSqM <= 0) throw new InvalidInputException("Roof area must be greater than zero");
        if (rainfallMm < 0 || rainfallMm > MAX_RAINFALL_MM)
            throw new InvalidInputException("Rainfall must be between 0 and " + (int) MAX_RAINFALL_MM + " mm");
        if (coefficient <= 0 || coefficient > 1)
            throw new InvalidInputException("Runoff coefficient must be in (0, 1]");
        return areaSqM * rainfallMm * coefficient * LITRES_PER_MM_PER_SQM;
    }

    /** Overload 2: a building and one rainfall value. */
    public static double calculate(Building building, double rainfallMm) {
        return building.calculateHarvest(rainfallMm);
    }

    /** Overload 3: a building and several rainfall readings (array). */
    public static double calculate(Building building, double[] rainfallMmReadings) {
        double total = 0;
        for (double mm : rainfallMmReadings) total += building.calculateHarvest(mm);
        return total;
    }
}
