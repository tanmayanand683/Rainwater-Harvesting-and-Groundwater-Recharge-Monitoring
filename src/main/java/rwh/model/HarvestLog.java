package rwh.model;

import java.time.LocalDate;

/** Outcome of one rainfall event: how much was harvested, stored in the tank and overflowed. */
public record HarvestLog(int id, int buildingId, LocalDate date,
                         double harvestedL, double storedL, double overflowL) { }
