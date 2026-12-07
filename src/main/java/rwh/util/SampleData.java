package rwh.util;

import rwh.dao.BuildingDAO;
import rwh.exception.InsufficientWaterException;
import rwh.model.*;
import rwh.service.TankService;

import java.time.LocalDate;

/** Loads demo buildings, tanks, rainfall and usage so the app can be shown immediately. */
public final class SampleData {
    private SampleData() { }

    /** @return false if the database already contains buildings (nothing is added). */
    public static boolean load(BuildingDAO buildingDao, TankService tankService) {
        if (!buildingDao.findAll().isEmpty()) return false;

        String[] names = {"Main Academic Block", "Hostel A", "Central Library"};
        double[] areas = {1200, 800, 500};
        RoofSurface[] roofs = {new ConcreteRoof(), new MetalRoof(), new TileRoof()};
        double[] capacities = {60000, 40000, 25000};
        int[] rainDays = {3, 10, 17, 24};
        double[] rainMm = {18.0, 42.5, 65.0, 30.0};

        LocalDate today = LocalDate.now();
        for (int i = 0; i < names.length; i++) {
            Building b = new Building(names[i], areas[i], roofs[i]);
            b = new Building(buildingDao.insert(b), b.getName(), b.getRoofAreaSqM(), b.getRoof());
            tankService.saveTank(b.getId(), capacities[i]);

            for (int monthsAgo = 2; monthsAgo >= 0; monthsAgo--) {
                LocalDate month = today.minusMonths(monthsAgo);
                for (int d = 0; d < rainDays.length; d++) {
                    LocalDate date = month.withDayOfMonth(Math.min(rainDays[d], month.lengthOfMonth()));
                    if (date.isAfter(today)) continue;
                    tankService.recordRainfall(b, date, rainMm[d] * (1 - 0.15 * monthsAgo));
                }
                LocalDate useDate = month.withDayOfMonth(Math.min(26, month.lengthOfMonth()));
                if (useDate.isAfter(today)) useDate = today;
                try {
                    tankService.recordUsage(b, useDate, capacities[i] * 0.25, "Gardening");
                    tankService.recordUsage(b, useDate, capacities[i] * 0.10, "Flushing");
                } catch (InsufficientWaterException ignored) {
                    // tank was too low for this demo draw-down; skip it
                }
            }
        }
        return true;
    }
}
