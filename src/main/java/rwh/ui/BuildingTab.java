package rwh.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import rwh.model.Building;
import rwh.model.RoofSurface;

/** Requirement 1: register buildings and their rooftop areas. */
public class BuildingTab extends Tab {
    public BuildingTab(AppContext ctx) {
        super("Buildings");
        setClosable(false);

        TextField name = new TextField();
        name.setPromptText("Building name");
        TextField area = new TextField();
        area.setPromptText("Roof area (m²)");
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("Concrete", "Metal", "Tile"));
        type.getSelectionModel().selectFirst();
        Button add = new Button("Register building");
        Button delete = new Button("Delete selected");

        TableView<Building> table = new TableView<>(ctx.buildings);
        table.getColumns().add(UiUtil.<Building>col("ID", b -> String.valueOf(b.getId())));
        table.getColumns().add(UiUtil.<Building>col("Name", Building::getName));
        table.getColumns().add(UiUtil.<Building>col("Roof area (m²)", b -> String.format("%,.1f", b.getRoofAreaSqM())));
        table.getColumns().add(UiUtil.<Building>col("Roof type", b -> b.getRoof().getType()));
        table.getColumns().add(UiUtil.<Building>col("Runoff coefficient", b -> String.format("%.2f", b.getRoof().getRunoffCoefficient())));

        add.setOnAction(e -> UiUtil.run(() -> {
            Building b = new Building(name.getText(), UiUtil.number(area, "Roof area"),
                    RoofSurface.fromType(type.getValue()));
            ctx.buildingDao.insert(b);
            name.clear();
            area.clear();
            ctx.refresh();
        }));

        delete.setOnAction(e -> UiUtil.run(() -> {
            Building sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { UiUtil.info("Select a building in the table first."); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + sel.getName() + "\" with its tank, rainfall and usage records?");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                ctx.buildingDao.delete(sel.getId());
                ctx.refresh();
            }
        }));

        HBox form = new HBox(10, name, area, type, add, delete);
        VBox root = new VBox(12, new Label("Register a building and its rooftop catchment"), form, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setPadding(new Insets(15));
        setContent(root);
    }
}
