package rwh.model;

import java.time.LocalDate;

public record RainfallRecord(int id, int buildingId, LocalDate date, double rainfallMm) { }
