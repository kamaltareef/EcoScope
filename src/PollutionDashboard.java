/*
    Kamal Tarif
    Maria Matar
    Ghazal abu shibly
 */

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.sql.*;

public class PollutionDashboard extends Application {

    // --- DATABASE CONFIGURATION ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/kamaldb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234";

    // UI Components
    private TableView<CityData> table;
    private Label statusLabel;
    private Label countLabel; // מונה כללי למסך הראשי
    private Label viewTitleLabel;
    private BorderPane rootLayout;

    // Container to save the Single View state
    private VBox singleViewCenterBox;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("EcoScope - Environmental Database (Live MySQL Connection)");

        // 1. Root Layout
        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: white;");

        // 2. Setup Default Single View
        setupSingleView();

        // 3. Side Menu (Professional Design)
        ScrollPane sideMenu = createSideMenu();
        rootLayout.setLeft(sideMenu);

        // 4. Status Bar
        statusLabel = new Label("System Ready. Waiting for user action...");
        statusLabel.setPadding(new Insets(5));
        statusLabel.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        rootLayout.setBottom(statusLabel);

        // 5. Load "All Data" immediately
        loadDataFromDatabase("SELECT * FROM environment_data", "All Cities Data");

        Scene scene = new Scene(rootLayout, 1100, 750);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- VIEW MANAGEMENT ---

    private void setupSingleView() {
        singleViewCenterBox = new VBox(10);
        singleViewCenterBox.setPadding(new Insets(20));
        singleViewCenterBox.setAlignment(Pos.TOP_CENTER);

        viewTitleLabel = new Label("All Cities Data");
        viewTitleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        viewTitleLabel.setTextFill(Color.web("#2c3e50"));
        viewTitleLabel.setPadding(new Insets(0, 0, 10, 0));

        table = createTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        countLabel = new Label("Total Cities Found: 0");
        countLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        countLabel.setTextFill(Color.web("#7f8c8d"));
        countLabel.setPadding(new Insets(5, 0, 0, 0));
        countLabel.setMaxWidth(Double.MAX_VALUE);
        countLabel.setAlignment(Pos.CENTER_RIGHT);

        singleViewCenterBox.getChildren().addAll(viewTitleLabel, table, countLabel);
        rootLayout.setCenter(singleViewCenterBox);
    }

    // --- DATABASE CONNECTION (SINGLE THREAD) ---
    private void loadDataFromDatabase(String sqlQuery, String viewTitle) {
        if (!(rootLayout.getCenter() instanceof VBox)) {
            rootLayout.setCenter(singleViewCenterBox);
        }

        statusLabel.setText("Connecting to database...");
        viewTitleLabel.setText(viewTitle);
        ObservableList<CityData> data = FXCollections.observableArrayList();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlQuery)) {

            while (rs.next()) {
                data.add(extractCityData(rs));
            }

            table.setItems(data);
            countLabel.setText("Total Records Found: " + data.size());
            statusLabel.setText("✅ Success! Loaded " + data.size() + " rows from MySQL.");
            statusLabel.setTextFill(Color.web("#27ae60"));

        } catch (SQLException e) {
            handleError(e);
        }
    }

    // --- MULTI-THREADING (EXACT MIN/MAX ONLY + COUNTS) ---
    private void loadDualData(String type) {
        boolean isWater = type.equals("WATER");
        String column = isWater ? "water_pollution" : "air_quality";
        String subject = isWater ? "Water Pollution" : "Air Quality";
        String goodIcon = isWater ? "💧" : "🌟";
        String badIcon = isWater ? "🛢️" : "🏭";

        // Water pollution: lower is better. Air quality: higher is better (0 = poor, 100 = excellent).
        String bestFunc = isWater ? "MIN" : "MAX";
        String worstFunc = isWater ? "MAX" : "MIN";
        String bestWord = isWater ? "Minimum" : "Maximum";
        String worstWord = isWater ? "Maximum" : "Minimum";

        // 1. Create Split Screen
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.VERTICAL);

        // --- TOP TABLE: SHOW ONLY THE BEST RECORDS ---
        VBox topBox = new VBox(5); topBox.setPadding(new Insets(10));
        Label topLabel = new Label(goodIcon + " Best Record: " + bestWord + " " + subject);
        topLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        topLabel.setTextFill(Color.web("#27ae60")); // Green

        // NEW: Counter for top table
        Label topCount = new Label("Searching...");
        topCount.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        topCount.setTextFill(Color.GRAY);

        TableView<CityData> topTable = createTable();
        VBox.setVgrow(topTable, Priority.ALWAYS);
        topBox.getChildren().addAll(topLabel, topCount, topTable);

        // --- BOTTOM TABLE: SHOW ONLY THE WORST RECORDS ---
        VBox bottomBox = new VBox(5); bottomBox.setPadding(new Insets(10));
        Label bottomLabel = new Label(badIcon + " Worst Record: " + worstWord + " " + subject);
        bottomLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        bottomLabel.setTextFill(Color.web("#c0392b")); // Red

        // NEW: Counter for bottom table
        Label bottomCount = new Label("Searching...");
        bottomCount.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        bottomCount.setTextFill(Color.GRAY);

        TableView<CityData> bottomTable = createTable();
        VBox.setVgrow(bottomTable, Priority.ALWAYS);
        bottomBox.getChildren().addAll(bottomLabel, bottomCount, bottomTable);

        splitPane.getItems().addAll(topBox, bottomBox);
        rootLayout.setCenter(splitPane);

        statusLabel.setText("🚀 Running Threads: Fetching exact MIN and MAX for " + subject + "...");

        // 2. Define Queries (Exact Min / Max)
        String queryBest = "SELECT * FROM environment_data WHERE " + column + " = (SELECT " + bestFunc + "(" + column + ") FROM environment_data)";
        String queryWorst = "SELECT * FROM environment_data WHERE " + column + " = (SELECT " + worstFunc + "(" + column + ") FROM environment_data)";

        // 3. Thread 1: Fetch ONLY Best
        Thread thread1 = new Thread(() -> {
            ObservableList<CityData> data = fetchData(queryBest);
            Platform.runLater(() -> {
                topTable.setItems(data);
                topCount.setText("Records Found: " + data.size()); // Update Count
                System.out.println("Thread 1 (Best) Finished: Found " + data.size() + " record(s).");
            });
        });

        // 4. Thread 2: Fetch ONLY Worst
        Thread thread2 = new Thread(() -> {
            ObservableList<CityData> data = fetchData(queryWorst);
            Platform.runLater(() -> {
                bottomTable.setItems(data);
                bottomCount.setText("Records Found: " + data.size()); // Update Count
                System.out.println("Thread 2 (Worst) Finished: Found " + data.size() + " record(s).");
            });
        });

        // 5. Start Threads
        thread1.start();
        thread2.start();
    }

    private ObservableList<CityData> fetchData(String query) {
        ObservableList<CityData> list = FXCollections.observableArrayList();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(extractCityData(rs));
            }
        } catch (SQLException e) {
            Platform.runLater(() -> handleError(e));
        }
        return list;
    }

    private CityData extractCityData(ResultSet rs) throws SQLException {
        String city = rs.getString("city");
        String region = rs.getString("region");
        String country = rs.getString("country");
        double water = rs.getDouble("water_pollution");
        double air = rs.getDouble("air_quality");

        if (city == null) city = "-";
        if (region == null) region = "-";
        if (country == null) country = "-";
        return new CityData(water, air, country, region, city);
    }

    // --- SIDEBAR MENU ---
    private ScrollPane createSideMenu() {
        VBox menu = new VBox(5);
        menu.setPadding(new Insets(0));
        menu.setStyle("-fx-background-color: #2c3e50;");
        menu.setPrefWidth(260);
        menu.setMinHeight(750);

        // --- 1. General ---
        VBox section1 = new VBox(5);
        section1.setPadding(new Insets(15));
        Label lblMain = createMenuHeader("GENERAL");
        Button btnShowAll = createMenuButton("📄 Show All Data");

        Button btnOpenAnalytics = createMenuButton("📊 Analytics Dashboard");
        btnOpenAnalytics.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnOpenAnalytics.setOnMouseEntered(e -> btnOpenAnalytics.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));
        btnOpenAnalytics.setOnMouseExited(e -> btnOpenAnalytics.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));

        section1.getChildren().addAll(lblMain, btnShowAll, new Region(), btnOpenAnalytics);

        // --- 2. Multi-Threading Section (TWO BUTTONS) ---
        VBox section2 = new VBox(5);
        section2.setPadding(new Insets(15));
        Label lblMulti = createMenuHeader("MULTI-THREADING");

        // Button 1: Air Quality (Purple)
        Button btnDualAir = createMenuButton("Compare Air Quality");
        btnDualAir.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnDualAir.setOnMouseEntered(e -> btnDualAir.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));
        btnDualAir.setOnMouseExited(e -> btnDualAir.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));

        // Button 2: Water Pollution (Teal/Blue)
        Button btnDualWater = createMenuButton("Compare Water Pollution");
        btnDualWater.setStyle("-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnDualWater.setOnMouseEntered(e -> btnDualWater.setStyle("-fx-background-color: #1abc9c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));
        btnDualWater.setOnMouseExited(e -> btnDualWater.setStyle("-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));

        section2.getChildren().addAll(lblMulti, btnDualAir, btnDualWater);

        // --- 3. Analysis ---
        VBox section3 = new VBox(5);
        section3.setPadding(new Insets(15));
        Label lblAnalysis = createMenuHeader("SINGLE QUERIES");
        Button btnMaxWater = createMenuButton("🌊 Highest Water Pollution");
        Button btnMaxAir = createMenuButton("🏭 Highest Air Pollution");
        Button btnMinWater = createMenuButton("💧 Lowest Water Pollution");
        Button btnMinAir = createMenuButton("🍃 Lowest Air Pollution");
        section3.getChildren().addAll(lblAnalysis, btnMaxWater, btnMaxAir, btnMinWater, btnMinAir);

        // --- 4. Filters ---
        VBox section4 = new VBox(10);
        section4.setPadding(new Insets(15));
        Label lblFilter = createMenuHeader("RANGE FILTERS");
        TextField minField = new TextField(); minField.setPromptText("Min (0)");
        minField.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-prompt-text-fill: #95a5a6;");
        TextField maxField = new TextField(); maxField.setPromptText("Max (100)");
        maxField.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-prompt-text-fill: #95a5a6;");

        Button btnFilterWater = createMenuButton("Filter Water");
        Button btnFilterAir = createMenuButton("Filter Air");

        section4.getChildren().addAll(lblFilter, minField, maxField, btnFilterWater, btnFilterAir);

        menu.getChildren().addAll(section1, createSeparator(), section2, createSeparator(), section3, createSeparator(), section4);

        // --- ACTIONS ---
        btnShowAll.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data", "All Cities Data"));

        btnOpenAnalytics.setOnAction(e -> {
            try { new AnalyticsStage().show(); }
            catch (Exception ex) { showAlert("Error", "AnalyticsStage class is missing."); }
        });

        // The Two Multi-Threaded Buttons (Exact Min/Max Logic)
        btnDualAir.setOnAction(e -> loadDualData("AIR"));
        btnDualWater.setOnAction(e -> loadDualData("WATER"));

        btnMaxWater.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE water_pollution = (SELECT MAX(water_pollution) FROM environment_data)", "Max Water Pollution"));
        btnMaxAir.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE air_quality = (SELECT MIN(air_quality) FROM environment_data)", "Highest Air Pollution (Lowest Air Quality)"));
        btnMinWater.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE water_pollution = (SELECT MIN(water_pollution) FROM environment_data)", "Min Water Pollution"));
        btnMinAir.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE air_quality = (SELECT MAX(air_quality) FROM environment_data)", "Lowest Air Pollution (Highest Air Quality)"));

        btnFilterWater.setOnAction(e -> {
            try {
                double min = Double.parseDouble(minField.getText());
                double max = Double.parseDouble(maxField.getText());
                loadDataFromDatabase("SELECT * FROM environment_data WHERE water_pollution BETWEEN " + min + " AND " + max, "Water Range: " + min + " - " + max);
            } catch (Exception ex) { showAlert("Input Error", "Enter valid numbers."); }
        });

        btnFilterAir.setOnAction(e -> {
            try {
                double min = Double.parseDouble(minField.getText());
                double max = Double.parseDouble(maxField.getText());
                loadDataFromDatabase("SELECT * FROM environment_data WHERE air_quality BETWEEN " + min + " AND " + max, "Air Quality Range: " + min + " - " + max);
            } catch (Exception ex) { showAlert("Input Error", "Enter valid numbers."); }
        });

        ScrollPane scrollPane = new ScrollPane(menu);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #2c3e50; -fx-border-color: transparent;");
        return scrollPane;
    }

    // --- HELPER METHODS ---
    private TableView<CityData> createTable() {
        TableView<CityData> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<CityData, Double> colWater = new TableColumn<>("Water Pollution");
        colWater.setCellValueFactory(new PropertyValueFactory<>("waterPollution"));
        TableColumn<CityData, Double> colAir = new TableColumn<>("Air Quality");
        colAir.setCellValueFactory(new PropertyValueFactory<>("airQuality"));
        TableColumn<CityData, String> colCountry = new TableColumn<>("Country");
        colCountry.setCellValueFactory(new PropertyValueFactory<>("country"));
        TableColumn<CityData, String> colRegion = new TableColumn<>("Region");
        colRegion.setCellValueFactory(new PropertyValueFactory<>("region"));
        TableColumn<CityData, String> colCity = new TableColumn<>("City");
        colCity.setCellValueFactory(new PropertyValueFactory<>("city"));
        t.getColumns().addAll(colWater, colAir, colCountry, colRegion, colCity);
        return t;
    }

    private Button createMenuButton(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setPadding(new Insets(10, 15, 10, 15));
        b.setFont(Font.font("Segoe UI", 12));
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> {
            if (!b.getStyle().contains("-fx-background-radius")) {
                b.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-border-color: #3498db; -fx-border-width: 0 0 0 4;");
            }
        });
        b.setOnMouseExited(e -> {
            if (!b.getStyle().contains("-fx-background-radius")) {
                b.setStyle("-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-border-width: 0;");
            }
        });
        return b;
    }

    private Label createMenuHeader(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#95a5a6"));
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        l.setPadding(new Insets(0, 0, 5, 0));
        return l;
    }

    private Separator createSeparator() {
        Separator sep = new Separator();
        sep.setOpacity(0.1);
        sep.setPadding(new Insets(5, 15, 5, 15));
        return sep;
    }

    private void handleError(SQLException e) {
        e.printStackTrace();
        statusLabel.setText("❌ Error: " + e.getMessage());
        statusLabel.setTextFill(Color.RED);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}