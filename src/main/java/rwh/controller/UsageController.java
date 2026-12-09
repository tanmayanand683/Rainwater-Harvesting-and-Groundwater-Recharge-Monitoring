package rwh.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import rwh.dao.BuildingDAO;
import rwh.dao.UsageDAO;
import rwh.model.Building;
import rwh.model.UsageRecord;
import rwh.service.TankService;
import rwh.exception.InsufficientWaterException;
import rwh.exception.InvalidInputException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usage")
public class UsageController {

    private final UsageDAO usageDao = new UsageDAO();
    private final BuildingDAO buildingDao = new BuildingDAO();
    private final TankService tankService;

    public UsageController(TankService tankService) {
        this.tankService = tankService;
    }

    // Retrieve all usage records
    @GetMapping
    public List<UsageRecord> getUsageRecords() {
        return usageDao.findAll();
    }

    // Record water consumption
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> recordUsage(
            @RequestBody UsageRequest request)
            throws InsufficientWaterException {

        if (request.litres() == null ||
                !Double.isFinite(request.litres()) ||
                request.litres() <= 0) {

            throw new InvalidInputException("Enter valid water usage");
        }

        Building building =
                buildingDao.findById(request.buildingId());

        if (building == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Building not found");
        }

        tankService.recordUsage(
                building,
                request.date(),
                request.litres(),
                request.purpose()
        );

        return Map.of(
                "message", "Water usage recorded successfully"
        );
    }

    public record UsageRequest(
            int buildingId,
            LocalDate date,
            Double litres,
            String purpose
    ) {}
}