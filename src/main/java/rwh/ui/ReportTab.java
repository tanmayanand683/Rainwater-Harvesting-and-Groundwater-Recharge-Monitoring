package rwh.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import rwh.model.MonthlySummary;
import rwh.util.FileExporter;

import java.io.File;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Requirement 7: monthly report, yearly chart and export to TXT/CSV. */
public class ReportTab extends Tab {
    private List<MonthlySummary> currentRows = new ArrayList<>();
    private String currentText = "";

    public ReportTab(AppContext ctx) {
        super("Reports");
        setClosable(false);

        int thisYear = LocalDate.now().getYear();
        ComboBox<Integer> year = new ComboBox<>();
        for (int y = thisYear - 5; y <= thisYear; y++) year.getItems().add(y);
        year.setValue(thisYear);
        ComboBox<Integer> month = new ComboBox<>();
        for (int m = 1; m <= 12; m++) month.getItems().add(m);
        month.setValue(LocalDate.now().getMonthValue());

        Button generate = new Button("Generate report");
        Button exportCsv = new Button("Export CSV");
        Button exportTxt = new Button("Export TXT");

        TextArea out = new TextArea();
        out.setEditable(false);
        out.setStyle("-fx-font-family: monospace;");
        out.setPrefRowCount(12);

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Litres");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Harvested vs used water (all buildings)");
        chart.setPrefHeight(300);
        chart.setAnimated(false);

        Runnable generateReport = () -> UiUtil.run(() -> {
            Integer y = year.getValue();
            Integer m = month.getValue();
            if (y == null || m == null) return;
            currentRows = ctx.reportService.monthlySummaries(y, m);
            currentText = ctx.reportService.generateReport(y, m);
            out.setText(currentText);

            double[] harvest = ctx.reportService.yearlyHarvest(y);
            double[] usage = ctx.reportService.yearlyUsage(y);
            XYChart.Series<String, Number> sHarvest = new XYChart.Series<>();
            sHarvest.setName("Harvested");
            XYChart.Series<String, Number> sUsage = new XYChart.Series<>();
            sUsage.setName("Used");
            for (int i = 0; i < 12; i++) {
                String label = Month.of(i + 1).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                sHarvest.getData().add(new XYChart.Data<>(label, harvest[i]));
                sUsage.getData().add(new XYChart.Data<>(label, usage[i]));
            }
            chart.getData().setAll(FXCollections.observableArrayList(sHarvest, sUsage));
        });

        generate.setOnAction(e -> generateReport.run());
        ctx.onChange(generateReport);

        exportCsv.setOnAction(e -> UiUtil.run(() -> {
            File f = choose(exportCsv, "csv", year.getValue(), month.getValue());
            if (f != null) { FileExporter.exportCsv(f.getPath(), currentRows); UiUtil.info("Saved " + f.getName()); }
        }));
        exportTxt.setOnAction(e -> UiUtil.run(() -> {
            File f = choose(exportTxt, "txt", year.getValue(), month.getValue());
            if (f != null) { FileExporter.exportText(f.getPath(), currentText); UiUtil.info("Saved " + f.getName()); }
        }));

        HBox controls = new HBox(10, new Label("Year"), year, new Label("Month"), month,
                generate, exportCsv, exportTxt);
        VBox root = new VBox(12, new Label("Monthly water harvesting report"), controls, out, chart);
        VBox.setVgrow(chart, Priority.ALWAYS);
        root.setPadding(new Insets(15));
        setContent(root);
    }

    private static File choose(Button owner, String ext, Integer year, Integer month) {
        FileChooser fc = new FileChooser();
        fc.setInitialFileName(String.format("rwh_report_%d_%02d.%s", year, month, ext));
        return fc.showSaveDialog(owner.getScene().getWindow());
    }
}
