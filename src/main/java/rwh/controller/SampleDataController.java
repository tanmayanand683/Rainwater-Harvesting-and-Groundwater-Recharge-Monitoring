package rwh.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import rwh.dao.BuildingDAO;
import rwh.service.TankService;
import rwh.util.SampleData;
import java.util.Map;

/** Reuses the same sample-data loader as the desktop application. */
@RestController
public class SampleDataController {
    private final BuildingDAO buildingDao = new BuildingDAO();
    private final TankService tankService;

    public SampleDataController(TankService tankService) {
        this.tankService = tankService;
    }

    @PostMapping("/api/sample-data")
    public synchronized ResponseEntity<Map<String, String>> loadSampleData() {
        if (!SampleData.load(buildingDao, tankService)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "error", "Sample data can only be loaded into an empty database."));
        }
        return ResponseEntity.ok(Map.of("message", "Sample data loaded successfully"));
    }
}
