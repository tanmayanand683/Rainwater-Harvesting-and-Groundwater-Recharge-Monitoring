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
import rwh.model.RainfallRecord;
import rwh.service.HarvestCalculator;

import java.time.LocalDate;

/** Requirements 2 and 3: record rainfall and estimate harvest potential. */
public class RainfallTab extends Tab {
    public RainfallTab(AppContext ctx) {
        super("Rainfall");
        setClosable(false);

        ComboBox<Building> buildingBox = new ComboBox<>(ctx.buildings);
        buildingBox.setPromptText("Building");
        DatePicker date = new DatePicker(LocalDate.now());
        TextField mm = new TextField();
        mm.setPromptText("Rainfall (mm)");
        Label estimate = new Label("Estimated harvest: -");
        Button record = new Button("Record rainfall");

        Runnable updateEstimate = () -> {
            Building b = buildingBox.getValue();
            try {
                double v = Double.parseDouble(mm.getText().trim());
                estimate.setText(b == null ? "Estimated harvest: -" : String.format(
                        "Estimated harvest: %,.0f L  (%,.1f m² × %.1f mm × %.2f)",
                        HarvestCalculator.calculate(b, v), b.getRoofAreaSqM(), v, b.getRoof().getRunoffCoefficient()));
            } catch (RuntimeException ex) {
                estimate.setText("Estimated harvest: -");
            }
        };
        mm.textProperty().addListener((o, ov, nv) -> updateEstimate.run());
        buildingBox.valueProperty().addListener((o, ov, nv) -> updateEstimate.run());

        ObservableList<RainfallRecord> rows = FXCollections.observableArrayList();
        TableView<RainfallRecord> table = new TableView<>(rows);
        table.getColumns().add(UiUtil.<RainfallRecord>col("Date", r -> r.date().toString()));
        table.getColumns().add(UiUtil.<RainfallRecord>col("Building", r -> ctx.buildingName(r.buildingId())));
        table.getColumns().add(UiUtil.<RainfallRecord>col("Rainfall (mm)", r -> String.format("%.1f", r.rainfallMm())));
        table.getColumns().add(UiUtil.<RainfallRecord>col("Potential harvest (L)", r -> {
            Building b = ctx.building(r.buildingId());
            return b == null ? "-" : String.format("%,.0f", b.calculateHarvest(r.rainfallMm()));
        }));

        record.setOnAction(e -> UiUtil.run(() -> {
            double v = UiUtil.number(mm, "Rainfall");
            HarvestLog log = ctx.tankService.recordRainfall(buildingBox.getValue(), date.getValue(), v);
            mm.clear();
            ctx.notifyChange();
            UiUtil.info(String.format("Harvested: %,.0f L%nStored in tank: %,.0f L%nOverflow: %,.0f L%s",
                    log.harvestedL(), log.storedL(), log.overflowL(),
                    log.overflowL() > 0 ? "\n\nTank is full - direct the overflow to a recharge pit." : ""));
        }));

        ctx.onChange(() -> rows.setAll(ctx.rainfallDao.findAll()));

        HBox form = new HBox(10, buildingBox, date, mm, record);
        VBox root = new VBox(12, new Label("Record rainfall measurements"), form, estimate, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setPadding(new Insets(15));
        setContent(root);
    }
}
