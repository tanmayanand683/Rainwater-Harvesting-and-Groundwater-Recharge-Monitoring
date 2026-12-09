package rwh.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import rwh.dao.TankDAO;
import rwh.model.StorageTank;
import rwh.service.TankService;
import rwh.exception.InvalidInputException;

import java.util.List;

@RestController
@RequestMapping("/api/tanks")
public class TankController {

    private final TankDAO tankDao = new TankDAO();
    private final TankService tankService;

    public TankController(TankService tankService) {
        this.tankService = tankService;
    }

    // Retrieve all tanks
    @GetMapping
    public List<StorageTank> getTanks() {
        return tankDao.findAll();
    }

    // Retrieve tank associated with a building
    @GetMapping("/{buildingId}")
    public StorageTank getTank(
            @PathVariable("buildingId") int buildingId) {

        StorageTank tank = tankDao.findByBuilding(buildingId);

        if (tank == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Tank not found");
        }

        return tank;
    }

    // Create a tank or update its capacity
    @PostMapping
    public StorageTank saveTank(
            @RequestBody TankRequest request) {

        if (request.capacityL() == null ||
                !Double.isFinite(request.capacityL()) ||
                request.capacityL() <= 0) {

            throw new InvalidInputException("Enter a valid capacity");
        }

        return tankService.saveTank(
                request.buildingId(),
                request.capacityL()
        );
    }

    public record TankRequest(
            int buildingId,
            Double capacityL
    ) {}
}