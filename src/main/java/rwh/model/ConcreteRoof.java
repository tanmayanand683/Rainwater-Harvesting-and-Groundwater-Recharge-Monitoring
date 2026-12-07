package rwh.model;

public class ConcreteRoof extends RoofSurface {
    public static final double COEFFICIENT = 0.85;
    public ConcreteRoof() { super("Concrete", COEFFICIENT); }
}
