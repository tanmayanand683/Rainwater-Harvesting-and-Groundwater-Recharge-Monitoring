package rwh.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import rwh.model.Building;
import rwh.model.HarvestLog;
import rwh.model.StorageTank;

import java.time.LocalDate;

/** Requirements 4 and 6: tank capacity/level, storage utilization and overflow. */
public class TankTab extends Tab {
    public TankTab(AppContext ctx) {
        super("Storage Tank");
        setClosable(false);

        ComboBox<Building> buildingBox = new ComboBox<>(ctx.buildings);
        buildingBox.setPromptText("Building");
        TextField capacity = new TextField();
        capacity.setPromptText("Tank capacity (L)");
        Button save = new Button("Create / update tank");

        ProgressBar bar = new ProgressBar(0);
        bar.setPrefWidth(420);
        Label levelLabel = new Label("Select a building to see its tank");
        Label statusLabel = new Label();
        Label overflowLabel = new Label();

        ObservableList<StorageTank> rows = FXCollections.observableArrayList();
        TableView<StorageTank> table = new TableView<>(rows);
        table.getColumns().add(UiUtil.<StorageTank>col("Building", t -> ctx.buildingName(t.getBuildingId())));
        table.getColumns().add(UiUtil.<StorageTank>col("Capacity (L)", t -> String.format("%,.0f", t.getCapacityL())));
        table.getColumns().add(UiUtil.<StorageTank>col("Current level (L)", t -> String.format("%,.0f", t.getCurrentLevelL())));
        table.getColumns().add(UiUtil.<StorageTank>col("Free space (L)", t -> String.format("%,.0f", t.getAvailableSpaceL())));
        table.getColumns().add(UiUtil.<StorageTank>col("Utilization", t -> String.format("%.1f%%", t.getUtilizationPercent())));

        Runnable show = () -> {
            Building b = buildingBox.getValue();
            if (b == null) { bar.setProgress(0); levelLabel.setText("Select a building to see its tank"); statusLabel.setText(""); overflowLabel.setText(""); return; }
            StorageTank t = ctx.tankDao.findByBuilding(b.getId());
            if (t == null) {
                bar.setProgress(0);
                levelLabel.setText("No tank registered for " + b.getName() + " - enter a capacity and create one.");
                statusLabel.setText("");
            } else {
                bar.setProgress(t.getUtilizationPercent() / 100.0);
                levelLabel.setText(String.format("%,.0f L of %,.0f L stored (%.1f%% utilization)",
                        t.getCurrentLevelL(), t.getCapacityL(), t.getUtilizationPercent()));
                statusLabel.setText(statusFor(t.getUtilizationPercent()));
            }
            LocalDate now = LocalDate.now();
            double overflow = 0;
            for (HarvestLog l : ctx.logDao.findByMonth(now.getYear(), now.getMonthValue()))
                if (l.buildingId() == b.getId()) overflow += l.overflowL();
            overflowLabel.setText(String.format("Overflow this month: %,.0f L%s", overflow,
                    overflow > 0 ? "  (available for groundwater recharge)" : ""));
        };

        buildingBox.valueProperty().addListener((o, ov, nv) -> show.run());
        ctx.onChange(() -> { rows.setAll(ctx.tankDao.findAll()); show.run(); });

        save.setOnAction(e -> UiUtil.run(() -> {
            Building b = buildingBox.getValue();
            if (b == null) { UiUtil.info("Select a building first."); return; }
            ctx.tankService.saveTank(b.getId(), UiUtil.number(capacity, "Capacity"));
            capacity.clear();
            ctx.notifyChange();
        }));

        HBox form = new HBox(10, buildingBox, capacity, save);
        VBox root = new VBox(12, new Label("Maintain storage tank capacity and water levels"),
                form, bar, levelLabel, statusLabel, overflowLabel, new Separator(), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setPadding(new Insets(15));
        setContent(root);
    }

    private static String statusFor(double pct) {
        if (pct >= 100) return "⚠ FULL - any further rain will overflow";
        if (pct >= 80) return "Nearly full";
        if (pct < 20) return "Low - conserve water";
        return "Normal";
    }
}
