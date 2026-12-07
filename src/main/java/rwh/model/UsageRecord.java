package rwh.model;

import java.time.LocalDate;

public record UsageRecord(int id, int buildingId, LocalDate date, double litres, String purpose) { }
