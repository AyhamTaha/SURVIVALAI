package com.surviveai.ui;

import com.surviveai.metrics.AlgorithmStats;
import com.surviveai.metrics.BarScale;
import com.surviveai.metrics.ComparisonReport;
import java.util.List;
import java.util.Map;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Results screen: the algorithms side by side on the same problem (table + two bar charts).
 * Display only; the numbers come from {@link com.surviveai.metrics.BenchmarkRunner}.
 */
final class ResultsWindow {

    private ResultsWindow() {}

    /**
     * @param title        e.g. "Level 2 - Open field: from (1, 1) to (20, 10)"
     * @param report       measured results
     * @param energyChecks per algorithm name: outcome of following its path with the level's energy rules
     */
    static void show(String title, ComparisonReport report, Map<String, String> energyChecks, String stylesheet) {
        Label heading = new Label("Algorithm comparison");
        heading.getStyleClass().add("ai-heading");
        Label sub = new Label(title);
        sub.getStyleClass().add("ai-muted");

        TableView<AlgorithmStats> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(210);
        table.setFixedCellSize(34);
        table.setMinHeight(210);
        table.getColumns().add(column("Algorithm", 90, AlgorithmStats::name));
        table.getColumns().add(column("Path found", 80, s -> s.found() ? "yes" : "no"));
        table.getColumns().add(column("Path length", 90, s -> s.found() ? String.valueOf(s.pathLength()) : "-"));
        table.getColumns().add(column("Extra moves", 90, s -> {
            int extra = report.extraMoves(s);
            return extra >= 0 ? "+" + extra : "-";
        }));
        table.getColumns().add(column("Cells expanded", 110, s -> String.valueOf(s.nodesExpanded())));
        table.getColumns().add(column("Median time", 100, s -> ComparisonReport.formatNanos(s.medianNanos())));
        table.getColumns().add(column("Shortest guaranteed", 130, s -> s.guaranteesShortestPath() ? "yes" : "no"));
        table.getColumns().add(column("Energy check", 200, s -> energyChecks.getOrDefault(s.name(), "-")));
        table.getItems().addAll(report.stats());

        HBox charts = new HBox(12,
                chart("Cells expanded (fewer = less work)", report.stats(), AlgorithmStats::nodesExpanded),
                chart("Path length (moves)", report.stats(), s -> Math.max(0, s.pathLength())));
        charts.getChildren().forEach(c -> HBox.setHgrow(c, Priority.ALWAYS));

        Label method = new Label("Timing: median of " + report.measuredRuns() + " runs after " + report.warmupRuns()
                + " discarded warm-up runs per algorithm, recording off. Counts are exact and repeatable; times on"
                + " maps this small are only microseconds, so treat them as indicative. Extra moves = path length"
                + " minus the shortest path found by BFS / A*. Energy check = what happens if the character walks"
                + " that path with this level's energy rules.");
        method.getStyleClass().add("ai-muted");
        method.setWrapText(true);

        VBox root = new VBox(10, heading, sub, table, charts, method);
        root.getStyleClass().add("ai-panel");
        root.setStyle("-fx-border-width: 0;");

        Stage stage = new Stage();
        stage.setTitle("SURVIVE: AI - Results");
        Scene scene = new Scene(root, 980, 674);
        scene.getStylesheets().add(stylesheet);
        stage.setScene(scene);
        stage.show();
    }

    private static TableColumn<AlgorithmStats, String> column(
            String name, double width, java.util.function.Function<AlgorithmStats, String> value) {
        TableColumn<AlgorithmStats, String> c = new TableColumn<>(name);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        c.setPrefWidth(width);
        c.setSortable(false);
        return c;
    }

    private static BarChart<String, Number> chart(
            String title, List<AlgorithmStats> stats, java.util.function.ToIntFunction<AlgorithmStats> value) {
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(260);
        // One huge value (iterative deepening counts every depth limit) would flatten the other bars: it is cut off
        // just above the next largest and its real number is written under it.
        BarScale scale = BarScale.of(stats.stream().mapToInt(value).toArray());
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (AlgorithmStats s : stats) {
            int v = value.applyAsInt(s);
            series.getData().add(new XYChart.Data<>(scale.isCut(v) ? s.name() + " (cut: " + v + ")" : s.name(), scale.height(v)));
        }
        chart.getData().add(series);
        return chart;
    }
}
