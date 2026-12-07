package rwh.service;

public interface Calculable {
    /** Rainwater harvest potential in litres for the given rainfall in millimetres. */
    double calculateHarvest(double rainfallMm);
}
