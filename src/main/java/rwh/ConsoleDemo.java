package rwh;

import rwh.exception.InsufficientWaterException;
import rwh.model.*;
import rwh.service.HarvestCalculator;

/** Console check of the core logic (no database or JavaFX needed): java rwh.ConsoleDemo */
public class ConsoleDemo {
    public static void main(String[] args) {
        Building b = new Building("Demo Block", 1000, new ConcreteRoof());
        System.out.printf("1000 m2 concrete roof, 50 mm rain -> %,.0f L%n", HarvestCalculator.calculate(b, 50));
        System.out.printf("Same via raw values                -> %,.0f L%n", HarvestCalculator.calculate(1000, 50, 0.85));
        System.out.printf("Array of readings (20, 30 mm)      -> %,.0f L%n", HarvestCalculator.calculate(b, new double[]{20, 30}));

        StorageTank tank = new StorageTank(1, 30000);
        double overflow = tank.addWater(HarvestCalculator.calculate(b, 50));
        System.out.printf("Tank 30,000 L: level %,.0f L, overflow %,.0f L, utilization %.0f%%%n",
                tank.getCurrentLevelL(), overflow, tank.getUtilizationPercent());
        try {
            tank.useWater(10000);
            System.out.printf("After using 10,000 L: %,.0f L (%.1f%%)%n", tank.getCurrentLevelL(), tank.getUtilizationPercent());
            tank.useWater(50000);
        } catch (InsufficientWaterException e) {
            System.out.println("Expected error: " + e.getMessage());
        }
    }
}
