package rwh.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import rwh.model.Building;
import rwh.model.StorageTank;
import rwh.model.UsageRecord;

import java.time.LocalDate;

/** Requirement 5: record rainwater usage (water is drawn from the tank). */
public class UsageTab extends Tab {
    public UsageTab(AppContext ctx) {
        super("Usage");
        setClosable(false);

        ComboBox<Building> buildingBox = new ComboBox<>(ctx.buildings);
        buildingBox.setPromptText("Building");
        DatePicker date = new DatePicker(LocalDate.now());
        TextField litres = new TextField();
        litres.setPromptText("Litres used");
        ComboBox<String> purpose = new ComboBox<>(FXCollections.observableArrayList(
                "Gardening", "Flushing", "Cleaning", "Laundry", "Drinking (treated)", "Other"));
        purpose.setEditable(true);
        purpose.getSelectionModel().selectFirst();
        Button record = new Button("Record usage");
        Label available = new Label();

        ObservableList<UsageRecord> rows = FXCollections.observableArrayList();
        TableView<UsageRecord> table = new TableView<>(rows);
        table.getColumns().add(UiUtil.<UsageRecord>col("Date", u -> u.date().toString()));
        table.getColumns().add(UiUtil.<UsageRecord>col("Building", u -> ctx.buildingName(u.buildingId())));
        table.getColumns().add(UiUtil.<UsageRecord>col("Litres", u -> String.format("%,.0f", u.litres())));
        table.getColumns().add(UiUtil.<UsageRecord>col("Purpose", UsageRecord::purpose));

        Runnable showAvailable = () -> {
            Building b = buildingBox.getValue();
            if (b == null) { available.setText(""); return; }
            StorageTank t = ctx.tankDao.findByBuilding(b.getId());
            available.setText(t == null ? "No tank registered for this building"
                    : String.format("Water available in tank: %,.0f L", t.getCurrentLevelL()));
        };
        buildingBox.valueProperty().addListener((o, ov, nv) -> showAvailable.run());
        ctx.onChange(() -> { rows.setAll(ctx.usageDao.findAll()); showAvailable.run(); });

        record.setOnAction(e -> UiUtil.run(() -> {
            ctx.tankService.recordUsage(buildingBox.getValue(), date.getValue(),
                    UiUtil.number(litres, "Litres used"), purpose.getEditor().getText());
            litres.clear();
            ctx.notifyChange();
        }));

        HBox form = new HBox(10, buildingBox, date, litres, purpose, record);
        VBox root = new VBox(12, new Label("Record rainwater usage"), form, available, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setPadding(new Insets(15));
        setContent(root);
    }
}
