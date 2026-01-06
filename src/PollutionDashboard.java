import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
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
    private Label countLabel;
    private Label viewTitleLabel;
    private BorderPane rootLayout;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Environmental Database (Live MySQL Connection)");

        // 1. Root Layout
        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: white;");

        // 2. Center Area Layout
        VBox centerBox = new VBox(10);
        centerBox.setPadding(new Insets(20));
        centerBox.setAlignment(Pos.TOP_CENTER);

        // Header Title
        viewTitleLabel = new Label("All Cities Data");
        viewTitleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        viewTitleLabel.setTextFill(Color.web("#2c3e50"));
        viewTitleLabel.setPadding(new Insets(0, 0, 10, 0));

        // Table
        table = createTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        // Count Label
        countLabel = new Label("Total Cities Found: 0");
        countLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        countLabel.setTextFill(Color.web("#7f8c8d"));
        countLabel.setPadding(new Insets(5, 0, 0, 0));
        countLabel.setMaxWidth(Double.MAX_VALUE);
        countLabel.setAlignment(Pos.CENTER_RIGHT);

        centerBox.getChildren().addAll(viewTitleLabel, table, countLabel);
        rootLayout.setCenter(centerBox);

        // 3. Side Menu (Redesigned)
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

    // --- DATABASE CONNECTION ---
    private void loadDataFromDatabase(String sqlQuery, String viewTitle) {
        statusLabel.setText("Connecting to database...");
        viewTitleLabel.setText(viewTitle);
        ObservableList<CityData> data = FXCollections.observableArrayList();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlQuery)) {

            while (rs.next()) {
                String city = rs.getString("city");
                String region = rs.getString("region");
                String country = rs.getString("country");
                double water = rs.getDouble("water_pollution");
                double air = rs.getDouble("air_quality");

                if (city == null) city = "-";
                if (region == null) region = "-";
                if (country == null) country = "-";

                data.add(new CityData(water, air, country, region, city));
            }

            table.setItems(data);
            countLabel.setText("Total Records Found: " + data.size());
            statusLabel.setText("✅ Success! Loaded " + data.size() + " rows from MySQL.");
            statusLabel.setTextFill(Color.web("#27ae60"));

        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("❌ Database Error: " + e.getMessage());
            statusLabel.setTextFill(Color.RED);
            showAlert("Database Error", "Could not connect to MySQL.\n\n" + e.getMessage());
        }
    }

    // --- SIDEBAR MENU (REDESIGNED) ---
    private ScrollPane createSideMenu() {
        VBox menu = new VBox(5); // Tight spacing between items, larger spacing between sections
        menu.setPadding(new Insets(0)); // Removed padding to let hover effects touch edges
        menu.setStyle("-fx-background-color: #2c3e50;");
        menu.setPrefWidth(260);
        menu.setMinHeight(750);

        // --- 1. Dashboard & General ---
        VBox section1 = new VBox(5);
        section1.setPadding(new Insets(15));
        Label lblMain = createMenuHeader("GENERAL");
        Button btnShowAll = createMenuButton("📄 Show All Data");

        // Highlighted Analytics Button
        Button btnOpenAnalytics = createMenuButton("📊 Analytics Dashboard");
        btnOpenAnalytics.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        btnOpenAnalytics.setOnMouseEntered(e -> btnOpenAnalytics.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));
        btnOpenAnalytics.setOnMouseExited(e -> btnOpenAnalytics.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;"));

        section1.getChildren().addAll(lblMain, btnShowAll, new Region(), btnOpenAnalytics);

        // --- 2. Data Analysis ---
        VBox section2 = new VBox(5);
        section2.setPadding(new Insets(15));
        Label lblAnalysis = createMenuHeader("EXTREME VALUES");
        Button btnMaxWater = createMenuButton("🌊 Highest Water Pollution");
        Button btnMaxAir = createMenuButton("🏭 Highest Air Pollution");
        Button btnMinWater = createMenuButton("💧 Lowest Water Pollution");
        Button btnMinAir = createMenuButton("🍃 Lowest Air Pollution");
        section2.getChildren().addAll(lblAnalysis, btnMaxWater, btnMaxAir, btnMinWater, btnMinAir);

        // --- 3. Filters ---
        VBox section3 = new VBox(10);
        section3.setPadding(new Insets(15));
        Label lblFilter = createMenuHeader("RANGE FILTERS");

        TextField minField = new TextField();
        minField.setPromptText("Min (0)");
        minField.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-prompt-text-fill: #95a5a6;");

        TextField maxField = new TextField();
        maxField.setPromptText("Max (100)");
        maxField.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-prompt-text-fill: #95a5a6;");

        Button btnFilterWater = createMenuButton("Filter Water");
        Button btnFilterAir = createMenuButton("Filter Air");

        section3.getChildren().addAll(lblFilter, minField, maxField, btnFilterWater, btnFilterAir);

        // --- Add Sections with Separators ---
        menu.getChildren().addAll(
                section1,
                createSeparator(),
                section2,
                createSeparator(),
                section3
        );

        // --- ACTIONS ---
        btnOpenAnalytics.setOnAction(e -> {
            try {
                AnalyticsStage analyticsWindow = new AnalyticsStage();
                analyticsWindow.show();
            } catch (Exception ex) {
                showAlert("Module Error", "AnalyticsStage class is missing or has errors.");
            }
        });

        btnShowAll.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data", "All Cities Data"));
        btnMaxWater.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE water_pollution = (SELECT MAX(water_pollution) FROM environment_data)", "Max Water Pollution"));
        btnMaxAir.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE air_quality = (SELECT MAX(air_quality) FROM environment_data)", "Max Air Pollution"));
        btnMinWater.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE water_pollution = (SELECT MIN(water_pollution) FROM environment_data)", "Min Water Pollution"));
        btnMinAir.setOnAction(e -> loadDataFromDatabase("SELECT * FROM environment_data WHERE air_quality = (SELECT MIN(air_quality) FROM environment_data)", "Min Air Pollution"));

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
        scrollPane.setStyle("-fx-background: #2c3e50; -fx-border-color: transparent;"); // Removes white border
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

        // Hover effect: Add a left border and darken background
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-border-color: #3498db; -fx-border-width: 0 0 0 4;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-border-width: 0;"));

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
        sep.setOpacity(0.1); // Subtle divider
        sep.setPadding(new Insets(5, 15, 5, 15));
        return sep;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}