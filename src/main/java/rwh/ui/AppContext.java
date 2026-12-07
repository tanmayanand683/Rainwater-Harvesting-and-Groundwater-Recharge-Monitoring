package rwh.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import rwh.dao.*;
import rwh.model.Building;
import rwh.service.ReportService;
import rwh.service.TankService;

import java.util.ArrayList;
import java.util.List;

/** Shared DAOs, services and observable data used by all tabs. */
public class AppContext {
    public final BuildingDAO buildingDao = new BuildingDAO();
    public final RainfallDAO rainfallDao = new RainfallDAO();
    public final TankDAO tankDao = new TankDAO();
    public final UsageDAO usageDao = new UsageDAO();
    public final HarvestLogDAO logDao = new HarvestLogDAO();
    public final TankService tankService = new TankService(tankDao, rainfallDao, usageDao, logDao);
    public final ReportService reportService =
            new ReportService(new ReportDAO());

    public final ObservableList<Building> buildings = FXCollections.observableArrayList();
    private final List<Runnable> listeners = new ArrayList<>();

    /** Tabs register a callback that reloads their own data. */
    public void onChange(Runnable r) { listeners.add(r); }

    /** Data (rainfall, usage, tank) changed: tell every tab to reload. */
    public void notifyChange() { listeners.forEach(Runnable::run); }

    /** Buildings were added/removed: reload the list, then notify. */
    public void refresh() {
        buildings.setAll(buildingDao.findAll());
        notifyChange();
    }

    public Building building(int id) {
        for (Building b : buildings) if (b.getId() == id) return b;
        return null;
    }

    public String buildingName(int id) {
        Building b = building(id);
        return b == null ? "?" : b.getName();
    }
}
