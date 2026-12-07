package rwh.model;

import rwh.exception.InsufficientWaterException;
import rwh.exception.InvalidInputException;

/** Storage tank with a fixed capacity and a changing water level (all values in litres). */
public class StorageTank {
    private final int id;
    private final int buildingId;
    private final double capacityL;
    private double currentLevelL;

    public StorageTank(int buildingId, double capacityL) {
        this(0, buildingId, capacityL, 0);
    }

    public StorageTank(int id, int buildingId, double capacityL, double currentLevelL) {
        if (capacityL <= 0) throw new InvalidInputException("Tank capacity must be greater than zero");
        if (currentLevelL < 0) throw new InvalidInputException("Water level cannot be negative");
        this.id = id;
        this.buildingId = buildingId;
        this.capacityL = capacityL;
        this.currentLevelL = Math.min(currentLevelL, capacityL);
    }

    /** Adds water and returns the overflow in litres (0 when everything fits). */
    public double addWater(double litres) {
        if (litres < 0) throw new InvalidInputException("Cannot add a negative volume");
        double space = capacityL - currentLevelL;
        if (litres <= space) {
            currentLevelL += litres;
            return 0;
        }
        currentLevelL = capacityL;
        return litres - space;
    }

    public void useWater(double litres) throws InsufficientWaterException {
        if (litres <= 0) throw new InvalidInputException("Usage must be greater than zero");
        if (litres > currentLevelL)
            throw new InsufficientWaterException(String.format(
                    "Only %,.0f L available in the tank, but %,.0f L requested", currentLevelL, litres));
        currentLevelL -= litres;
    }

    public int getId() { return id; }
    public int getBuildingId() { return buildingId; }
    public double getCapacityL() { return capacityL; }
    public double getCurrentLevelL() { return currentLevelL; }
    public double getAvailableSpaceL() { return capacityL - currentLevelL; }
    public double getUtilizationPercent() { return currentLevelL / capacityL * 100.0; }
    public boolean isFull() { return currentLevelL >= capacityL; }
}
