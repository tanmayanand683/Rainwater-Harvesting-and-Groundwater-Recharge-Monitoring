package rwh.model;

import rwh.exception.InvalidInputException;
import rwh.service.Calculable;
import rwh.service.HarvestCalculator;

/** A registered building with its rooftop catchment. */
public class Building implements Calculable {
    private final int id;
    private final String name;
    private final double roofAreaSqM;
    private final RoofSurface roof;

    /** New building, not yet saved (id 0 - the database assigns the real id). */
    public Building(String name, double roofAreaSqM, RoofSurface roof) {
        this(0, name, roofAreaSqM, roof);
    }

    /** Building loaded from the database. */
    public Building(int id, String name, double roofAreaSqM, RoofSurface roof) {
        if (name == null || name.isBlank())
            throw new InvalidInputException("Building name is required");
        if (roofAreaSqM <= 0)
            throw new InvalidInputException("Roof area must be greater than zero");
        if (roof == null)
            throw new InvalidInputException("Roof type is required");
        this.id = id;
        this.name = name.trim();
        this.roofAreaSqM = roofAreaSqM;
        this.roof = roof;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getRoofAreaSqM() { return roofAreaSqM; }
    public RoofSurface getRoof() { return roof; }

    @Override
    public double calculateHarvest(double rainfallMm) {
        return HarvestCalculator.calculate(roofAreaSqM, rainfallMm, roof.getRunoffCoefficient());
    }

    @Override public String toString() { return name; }
}
