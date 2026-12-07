package rwh.model;

import rwh.exception.InvalidInputException;

/** Base class for roof materials; each subclass supplies its own runoff coefficient. */
public abstract class RoofSurface {
    private final String type;
    private final double runoffCoefficient;

    protected RoofSurface(String type, double runoffCoefficient) {
        this.type = type;
        this.runoffCoefficient = runoffCoefficient;
    }

    public String getType() { return type; }
    public double getRunoffCoefficient() { return runoffCoefficient; }

    /** Factory used when loading a roof type from the database / UI. */
    public static RoofSurface fromType(String type) {
        if (type == null) throw new InvalidInputException("Roof type is required");
        switch (type.trim().toLowerCase()) {
            case "concrete": return new ConcreteRoof();
            case "metal":    return new MetalRoof();
            case "tile":     return new TileRoof();
            default: throw new InvalidInputException("Unknown roof type: " + type);
        }
    }

    @Override public String toString() { return type; }
}
