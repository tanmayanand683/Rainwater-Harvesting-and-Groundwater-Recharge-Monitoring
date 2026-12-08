package rwh.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import rwh.exception.DataAccessException;
import rwh.util.DBConnection;
import rwh.util.SampleData;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        try {
            DBConnection.init();
        } catch (DataAccessException e) {
            e.printStackTrace();
            UiUtil.error(e.getMessage());
            return;
        }
        AppContext ctx = new AppContext();

        TabPane tabs = new TabPane(new BuildingTab(ctx), new RainfallTab(ctx), new TankTab(ctx),
                new UsageTab(ctx), new ReportTab(ctx));

        Label title = new Label("Rainwater Harvesting & Groundwater Recharge Monitor");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Button sample = new Button("Load sample data");
        sample.setOnAction(e -> UiUtil.run(() -> {
            if (SampleData.load(ctx.buildingDao, ctx.tankService)) ctx.refresh();
            else UiUtil.info("Sample data can only be loaded into an empty database.");
        }));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, title, spacer, sample);
        header.setPadding(new Insets(10, 15, 0, 15));

        BorderPane root = new BorderPane(tabs);
        root.setTop(header);

        ctx.refresh();   // initial load for every tab

        stage.setTitle("Rainwater Harvesting System");
        stage.setScene(new Scene(root, 1100, 740));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
