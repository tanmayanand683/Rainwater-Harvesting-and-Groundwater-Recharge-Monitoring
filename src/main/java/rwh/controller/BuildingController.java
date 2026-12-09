package rwh.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import rwh.dao.BuildingDAO;
import rwh.model.Building;
import rwh.model.RoofSurface;
import rwh.exception.InvalidInputException;

import java.util.List;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {

    private final BuildingDAO buildingDao = new BuildingDAO();

    // Retrieve all buildings
    @GetMapping
    public List<Building> getBuildings() {
        return buildingDao.findAll();
    }

    // Retrieve a particular building
    @GetMapping("/{id}")
    public Building getBuilding(@PathVariable("id") int id) {

        Building building = buildingDao.findById(id);

        if (building == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Building not found");
        }

        return building;
    }

    // Register a new building
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Building addBuilding(
            @RequestBody BuildingRequest request) {

        if (request.roofAreaSqM() == null ||
                !Double.isFinite(request.roofAreaSqM())) {
            throw new InvalidInputException("Enter a valid roof area");
        }

        Building building = new Building(
                request.name(),
                request.roofAreaSqM(),
                RoofSurface.fromType(request.roofType())
        );

        int id = buildingDao.insert(building);

        return buildingDao.findById(id);
    }

    // Delete a building
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBuilding(@PathVariable("id") int id) {

        getBuilding(id);
        buildingDao.delete(id);
    }

    // Structure of incoming JSON data
    public record BuildingRequest(
            String name,
            Double roofAreaSqM,
            String roofType
    ) {}
}