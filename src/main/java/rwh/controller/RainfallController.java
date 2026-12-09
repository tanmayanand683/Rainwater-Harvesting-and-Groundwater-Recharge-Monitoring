package rwh.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import rwh.dao.BuildingDAO;
import rwh.dao.RainfallDAO;
import rwh.dao.HarvestLogDAO;
import rwh.model.Building;
import rwh.model.HarvestLog;
import rwh.model.RainfallRecord;
import rwh.service.TankService;
import rwh.service.HarvestCalculator;
import rwh.exception.InvalidInputException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rainfall")
public class RainfallController {

    private final BuildingDAO buildingDao = new BuildingDAO();
    private final RainfallDAO rainfallDao = new RainfallDAO();
    private final HarvestLogDAO harvestDao = new HarvestLogDAO();
    private final TankService tankService;

    public RainfallController(TankService tankService) {
        this.tankService = tankService;
    }

    // Retrieve rainfall records
    @GetMapping
    public List<RainfallRecord> getRainfallRecords() {
        return rainfallDao.findAll();
    }

    // Retrieve harvesting history
    @GetMapping("/harvests")
    public List<HarvestLog> getHarvestRecords() {
        return harvestDao.findAll();
    }

    // Estimate harvesting potential
    @GetMapping("/estimate")
    public double estimateHarvest(
            @RequestParam("buildingId") int buildingId,
            @RequestParam("rainfallMm") double rainfallMm) {

        validateRainfall(rainfallMm);

        Building building = findBuilding(buildingId);

        return HarvestCalculator.calculate(building, rainfallMm);
    }

    // Record rainfall and update the tank
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HarvestResult recordRainfall(
            @RequestBody RainfallRequest request) {

        validateRainfall(request.rainfallMm());

        Building building = findBuilding(request.buildingId());

        HarvestLog log = tankService.recordRainfall(
                building,
                request.date(),
                request.rainfallMm()
        );

        return new HarvestResult(
                log.harvestedL(),
                log.storedL(),
                log.overflowL()
        );
    }

    private Building findBuilding(int id) {

        Building building = buildingDao.findById(id);

        if (building == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Building not found");
        }

        return building;
    }

    private void validateRainfall(Double rainfallMm) {

        if (rainfallMm == null ||
                !Double.isFinite(rainfallMm)) {
            throw new InvalidInputException("Enter valid rainfall");
        }
    }

    public record RainfallRequest(
            int buildingId,
            LocalDate date,
            Double rainfallMm
    ) {}

    public record HarvestResult(
            double harvestedL,
            double storedL,
            double overflowL
    ) {}
}