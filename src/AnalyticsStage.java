/*
    Kamal Tarif 212009492
    Maria Matar 214655508
    Ghazal abu shibly 326333176
    Ali Tellawi 323829119
    Adham safadi  021549134
    hhhhhhhhhhhhhhhhhh
 */

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class AnalyticsStage extends Stage {

    private BorderPane mainLayout;
    private StackPane chartContainer;
    private TextField searchField1, searchField2;
    private ContextMenu suggestions1, suggestions2;
    private Label infoLabel;

    private ToggleGroup searchTypeGroup;
    private RadioButton rbCountry, rbRegion;
    private boolean isDualMode = false;

    private List<String> allItems = new ArrayList<>();
    private final String DB_URL = "jdbc:mysql://localhost:3306/kamaldb?useSSL=false&serverTimezone=UTC";
    private final String DB_USER = "root";
    private final String DB_PASS = "1234";

    private double worldWater, worldAir, val1Water, val1Air, val2Water, val2Air;
    private String name1 = "", name2 = "";

    public AnalyticsStage() {
        this.setTitle("Environmental Analytics - Pro Dashboard");

        mainLayout = new BorderPane();
        mainLayout.setLeft(createSidebar());
        mainLayout.setTop(createTopBar());

        chartContainer = new StackPane();
        chartContainer.setPadding(new Insets(20));
        mainLayout.setCenter(chartContainer);

        infoLabel = new Label("Ready for Analysis.");
        mainLayout.setBottom(new StackPane(infoLabel));

        this.setScene(new Scene(mainLayout, 1200, 800));
        updateSuggestionsList();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-background-color: #2c3e50;");

        Label lblScope = new Label("SEARCH SCOPE");
        lblScope.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        searchTypeGroup = new ToggleGroup();
        rbCountry = new RadioButton("Country-wise");
        rbRegion = new RadioButton("Region-wise");
        rbCountry.setToggleGroup(searchTypeGroup);
        rbRegion.setToggleGroup(searchTypeGroup);
        rbCountry.setSelected(true);
        rbCountry.setStyle("-fx-text-fill: white;");
        rbRegion.setStyle("-fx-text-fill: white;");
        rbCountry.setOnAction(e -> updateSuggestionsList());
        rbRegion.setOnAction(e -> updateSuggestionsList());

        Label lblMode = new Label("ANALYSIS MODE");
        lblMode.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");
        Button btnSingle = new Button("Single Analysis");
        Button btnDual = new Button("Dual Comparison");
        btnSingle.setMaxWidth(Double.MAX_VALUE);
        btnDual.setMaxWidth(Double.MAX_VALUE);
        btnSingle.setOnAction(e -> switchMode(false));
        btnDual.setOnAction(e -> switchMode(true));

        Label lblCharts = new Label("VISUALIZATION");
        lblCharts.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");

        Button btnBar = new Button("Bar Comparison");
        Button btnPie = new Button("Pie Ratios");
        Button btnStats = new Button("Quick Facts");

        // Removed btnArea from here and the Stream array below
        Stream.of(btnBar, btnPie, btnStats).forEach(b -> b.setMaxWidth(Double.MAX_VALUE));

        btnBar.setOnAction(e -> showBarChart());
        btnPie.setOnAction(e -> showPieCharts());
        btnStats.setOnAction(e -> showStatsView());

        sidebar.getChildren().addAll(lblScope, rbCountry, rbRegion, new Separator(), lblMode, btnSingle, btnDual, new Separator(), lblCharts, btnBar, btnPie, btnStats);
        return sidebar;
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(15));
        topBar.setAlignment(Pos.CENTER);
        topBar.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 0 0 1 0;");

        searchField1 = new TextField(); searchField1.setPromptText("First target...");
        searchField2 = new TextField(); searchField2.setPromptText("Second target...");
        searchField2.setVisible(false); searchField2.setManaged(false);

        suggestions1 = new ContextMenu(); searchField1.setContextMenu(suggestions1);
        suggestions2 = new ContextMenu(); searchField2.setContextMenu(suggestions2);

        searchField1.textProperty().addListener((o, old, v) -> handleSearch(v, searchField1, suggestions1));
        searchField2.textProperty().addListener((o, old, v) -> handleSearch(v, searchField2, suggestions2));

        Button btnRun = new Button("Analyze");
        btnRun.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRun.setOnAction(e -> executeAnalysis());

        topBar.getChildren().addAll(new Label("Target:"), searchField1, searchField2, btnRun);
        return topBar;
    }

    private void switchMode(boolean dual) {
        this.isDualMode = dual;
        searchField2.setVisible(dual);
        searchField2.setManaged(dual);
        chartContainer.getChildren().clear();
        infoLabel.setText(dual ? "Mode: Dual Comparison" : "Mode: Single Analysis");
    }

    private void updateSuggestionsList() {
        allItems.clear();
        String col = rbCountry.isSelected() ? "country" : "region";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT " + col + " FROM environment_data")) {
            while (rs.next()) {
                String s = rs.getString(1);
                if (s != null) allItems.add(s.replace("\"", "").trim());
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void handleSearch(String input, TextField field, ContextMenu menu) {
        menu.getItems().clear();
        if (input == null || input.isEmpty()) { menu.hide(); return; }
        String sLower = input.toLowerCase().trim();
        for (String item : allItems) {
            if (item.toLowerCase().startsWith(sLower)) {
                MenuItem mi = new MenuItem(item);
                mi.setOnAction(e -> { field.setText(item); menu.hide(); executeAnalysis(); });
                menu.getItems().add(mi);
            }
        }
        if (!menu.getItems().isEmpty()) menu.show(field, javafx.geometry.Side.BOTTOM, 0, 0);
    }

    private void executeAnalysis() {
        name1 = searchField1.getText().trim();
        name2 = isDualMode ? searchField2.getText().trim() : "";
        if (name1.isEmpty()) return;

        String col = rbCountry.isSelected() ? "country" : "region";
        String sqlBase = "SELECT AVG(water_pollution), AVG(air_quality) FROM environment_data WHERE REPLACE(" + col + ", '\"', '') = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            ResultSet rsW = conn.createStatement().executeQuery("SELECT AVG(water_pollution), AVG(air_quality) FROM environment_data");
            if (rsW.next()) { worldWater = rsW.getDouble(1); worldAir = rsW.getDouble(2); }

            PreparedStatement ps1 = conn.prepareStatement(sqlBase);
            ps1.setString(1, name1);
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) { val1Water = rs1.getDouble(1); val1Air = rs1.getDouble(2); }

            val2Water = 0; val2Air = 0;
            if (isDualMode && !name2.isEmpty()) {
                PreparedStatement ps2 = conn.prepareStatement(sqlBase);
                ps2.setString(1, name2);
                ResultSet rs2 = ps2.executeQuery();
                if (rs2.next()) { val2Water = rs2.getDouble(1); val2Air = rs2.getDouble(2); }
            }
            showBarChart();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void showBarChart() {
        if (name1.isEmpty()) return;
        chartContainer.getChildren().clear();
        HBox barLayout = new HBox(20); barLayout.setAlignment(Pos.CENTER);

        BarChart<String, Number> bcWater = new BarChart<>(new CategoryAxis(), new NumberAxis());
        bcWater.setTitle("Water Pollution");
        XYChart.Series<String, Number> sw = new XYChart.Series<>();
        XYChart.Data<String, Number> dw1 = new XYChart.Data<>("Global Avg", worldWater);
        XYChart.Data<String, Number> dw2 = new XYChart.Data<>(name1, val1Water);
        sw.getData().addAll(dw1, dw2);

        BarChart<String, Number> bcAir = new BarChart<>(new CategoryAxis(), new NumberAxis());
        bcAir.setTitle("Air Quality");
        XYChart.Series<String, Number> sa = new XYChart.Series<>();
        XYChart.Data<String, Number> da1 = new XYChart.Data<>("Global Avg", worldAir);
        XYChart.Data<String, Number> da2 = new XYChart.Data<>(name1, val1Air);
        sa.getData().addAll(da1, da2);

        if (isDualMode && !name2.isEmpty()) {
            XYChart.Data<String, Number> dw3 = new XYChart.Data<>(name2, val2Water);
            sw.getData().add(dw3);
            XYChart.Data<String, Number> da3 = new XYChart.Data<>(name2, val2Air);
            sa.getData().add(da3);
            bcWater.getData().add(sw); bcAir.getData().add(sa);
            Platform.runLater(() -> {
                dw1.getNode().setStyle("-fx-bar-fill: #95a5a6;"); dw2.getNode().setStyle("-fx-bar-fill: #3498db;"); dw3.getNode().setStyle("-fx-bar-fill: #e67e22;");
                da1.getNode().setStyle("-fx-bar-fill: #95a5a6;"); da2.getNode().setStyle("-fx-bar-fill: #3498db;"); da3.getNode().setStyle("-fx-bar-fill: #e67e22;");
            });
        } else {
            bcWater.getData().add(sw); bcAir.getData().add(sa);
            Platform.runLater(() -> {
                dw1.getNode().setStyle("-fx-bar-fill: #95a5a6;"); dw2.getNode().setStyle("-fx-bar-fill: #3498db;");
                da1.getNode().setStyle("-fx-bar-fill: #95a5a6;"); da2.getNode().setStyle("-fx-bar-fill: #3498db;");
            });
        }
        barLayout.getChildren().addAll(bcWater, bcAir);
        chartContainer.getChildren().add(barLayout);
    }

    private void showPieCharts() {
        if (name1.isEmpty()) return;
        chartContainer.getChildren().clear();
        HBox hbox = new HBox(10); hbox.setAlignment(Pos.CENTER);

        double tW = worldWater + val1Water + (isDualMode ? val2Water : 0);
        PieChart pcW = new PieChart(); pcW.setTitle("Water Share (%)");
        pcW.setMinSize(450, 450);
        addPieData(pcW, "Global Avg", worldWater, tW);
        addPieData(pcW, name1, val1Water, tW);
        if (isDualMode && !name2.isEmpty()) addPieData(pcW, name2, val2Water, tW);

        double tA = worldAir + val1Air + (isDualMode ? val2Air : 0);
        PieChart pcA = new PieChart(); pcA.setTitle("Air Share (%)");
        pcA.setMinSize(450, 450);
        addPieData(pcA, "Global Avg", worldAir, tA);
        addPieData(pcA, name1, val1Air, tA);
        if (isDualMode && !name2.isEmpty()) addPieData(pcA, name2, val2Air, tA);

        hbox.getChildren().addAll(pcW, pcA);
        ScrollPane sp = new ScrollPane(hbox); sp.setFitToWidth(true);
        chartContainer.getChildren().add(sp);
    }

    private void addPieData(PieChart chart, String label, double val, double total) {
        double p = (val / total) * 100;
        chart.getData().add(new PieChart.Data(String.format("%s (%.1f - %.1f%%)", label, val, p), val));
    }

    private void showStatsView() {
        if (name1.isEmpty()) return;
        chartContainer.getChildren().clear();

        VBox mainStatsContainer = new VBox(25);
        mainStatsContainer.setAlignment(Pos.TOP_CENTER);
        mainStatsContainer.setPadding(new Insets(30));
        mainStatsContainer.setStyle("-fx-background-color: #f4f7f6;"); // Very light gray background for the entire area

        Label header = new Label("📊 Advanced Environmental Analysis");
        header.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Horizontal container for cards
        HBox cardsLayout = new HBox(20);
        cardsLayout.setAlignment(Pos.CENTER);

        // Water Pollution Card
        VBox waterCard = createAdvancedCard(name1 + " - Water Pollution", val1Water, worldWater, "🌊");

        // Air Quality Card
        VBox airCard = createAdvancedCard(name1 + " - Air Quality", val1Air, worldAir, "🍃");

        cardsLayout.getChildren().addAll(waterCard, airCard);

        // Add dual comparison section if enabled
        if (isDualMode && !name2.isEmpty()) {
            HBox secondCardsLayout = new HBox(20);
            secondCardsLayout.setAlignment(Pos.CENTER);
            VBox waterCard2 = createAdvancedCard(name2 + " - Water Pollution", val2Water, worldWater, "🌊");
            VBox airCard2 = createAdvancedCard(name2 + " - Air Quality", val2Air, worldAir, "🍃");
            secondCardsLayout.getChildren().addAll(waterCard2, airCard2);
            mainStatsContainer.getChildren().addAll(header, cardsLayout, new Separator(), secondCardsLayout);
        } else {
            mainStatsContainer.getChildren().addAll(header, cardsLayout);
        }

        // Wrap container in ScrollPane to ensure visibility on small screens
        ScrollPane sp = new ScrollPane(mainStatsContainer);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        chartContainer.getChildren().add(sp);
    }

    // Method to build the professional "Card"
    private VBox createAdvancedCard(String title, double value, double worldAvg, String icon) {
        VBox card = new VBox(15);
        card.setPrefWidth(350);
        card.setPadding(new Insets(25));
        // Card design: Shadow, rounded corners, white background
        card.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 15; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label lblIcon = new Label(icon);
        lblIcon.setStyle("-fx-font-size: 30px;");

        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        Label lblValue = new Label(String.format("%.2f", value));
        lblValue.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Calculate percentage and difference
        double diff = ((value - worldAvg) / worldAvg) * 100;
        boolean isBad = (title.contains("Water") && diff > 0) || (title.contains("Air") && diff < 0);

        Label lblStatus = new Label(isBad ? "⚠️ ABOVE AVERAGE" : "✅ BELOW AVERAGE");
        lblStatus.setPadding(new Insets(5, 10, 5, 10));
        lblStatus.setStyle("-fx-background-color: " + (isBad ? "#fadbd8" : "#d4efdf") + "; " +
                "-fx-text-fill: " + (isBad ? "#c0392b" : "#27ae60") + "; " +
                "-fx-font-weight: bold; -fx-background-radius: 10;");

        // Progress Bar to visualize the percentage
        ProgressBar pb = new ProgressBar(value / 100.0); // Assuming scale is out of 100
        pb.setPrefWidth(300);
        pb.setStyle("-fx-accent: " + (isBad ? "#e74c3c" : "#2ecc71") + ";");

        Label lblComparison = new Label(String.format("%.1f%% %s than Global Avg",
                Math.abs(diff), diff > 0 ? "Higher" : "Lower"));
        lblComparison.setStyle("-fx-font-size: 14px; -fx-text-fill: #95a5a6;");

        card.getChildren().addAll(lblIcon, lblTitle, lblValue, lblStatus, pb, lblComparison);
        return card;
    }
}