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
    private Label countLabel; // Shows count at bottom
    private Label viewTitleLabel; // NEW: Shows Title at top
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

        // -- TOP: View Title --
        viewTitleLabel = new Label("All Cities Data");
        viewTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        viewTitleLabel.setTextFill(Color.web("#2c3e50"));
        viewTitleLabel.setPadding(new Insets(0, 0, 10, 0)); // Add some space below title

        // -- MIDDLE: Table --
        table = createTable();
        // This ensures the table expands to fill empty space
        VBox.setVgrow(table, Priority.ALWAYS);

        // -- BOTTOM: Count Label --
        countLabel = new Label("Total Cities Found: 0");
        countLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        countLabel.setTextFill(Color.web("#7f8c8d"));
        countLabel.setPadding(new Insets(5, 0, 0, 0));
        // Align count to the right side (optional, looks cleaner)
        countLabel.setMaxWidth(Double.MAX_VALUE);
        countLabel.setAlignment(Pos.CENTER_RIGHT);

        // Add components to Center VBox in correct order
        centerBox.getChildren().addAll(viewTitleLabel, table, countLabel);
        rootLayout.setCenter(centerBox);

        // 3. Side Menu (The Buttons)
        ScrollPane sideMenu = createSideMenu();
        rootLayout.setLeft(sideMenu);

        // 4. Status Bar (Very bottom of window)
        statusLabel = new Label("System Ready. Waiting for user action...");
        statusLabel.setPadding(new Insets(5));
        statusLabel.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        rootLayout.setBottom(statusLabel);

        // 5. Load "All Data" immediately on startup
        loadDataFromDatabase("SELECT * FROM environment_data", "All Cities Data");

        Scene scene = new Scene(rootLayout, 1100, 750);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ==========================================
    //           DATABASE CONNECTION
    // ==========================================

    /**
     * Updated method: Now accepts a 'title' string to update the top label.
     */
    private void loadDataFromDatabase(String sqlQuery, String viewTitle) {
        statusLabel.setText("Connecting to database...");

        // Update the Top Title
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

            // Update Table
            table.setItems(data);

            // Update the Bottom Count Label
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

    // ==========================================
    //              SIDEBAR MENU
    // ==========================================
    private ScrollPane createSideMenu() {
        VBox menu = new VBox(10);
        menu.setPadding(new Insets(15));
        menu.setStyle("-fx-background-color: #2c3e50;");
        menu.setPrefWidth(250);
        menu.setMinHeight(700);

        // --- Header ---
        Label lblMain = createMenuHeader("MAIN QUERIES");
        Button btnShowAll = createMenuButton("📄 Show All Cities");

        // --- Analysis Section ---
        Label lblAnalysis = createMenuHeader("CITY ANALYSIS");

        Button btnMaxWater = createMenuButton("🌊 Cities: Max Water Pollution");
        Button btnMaxAir = createMenuButton("🏭 Cities: Max Air Pollution");
        Button btnMinWater = createMenuButton("💧 Cities: Min Water Pollution");
        Button btnMinAir = createMenuButton("🍃 Cities: Min Air Pollution");

        // --- Custom Filter Section ---
        Label lblFilter = createMenuHeader("CUSTOM FILTERS");

        TextField minField = new TextField(); minField.setPromptText("Min Value");
        TextField maxField = new TextField(); maxField.setPromptText("Max Value");

        Button btnFilterWater = createMenuButton("Filter Water (Range)");
        Button btnFilterAir = createMenuButton("Filter Air (Range)");

        VBox filterBox = new VBox(10, minField, maxField, btnFilterWater, btnFilterAir);
        filterBox.setPadding(new Insets(0,0,20,0));

        // ================= BUTTON ACTIONS =================

        // 1. Show All
        btnShowAll.setOnAction(e -> loadDataFromDatabase(
                "SELECT * FROM environment_data",
                "All Cities Data"
        ));

        // 2. Max/Min Buttons (Pass specific titles)
        btnMaxWater.setOnAction(e -> loadDataFromDatabase(
                "SELECT * FROM environment_data WHERE water_pollution = (SELECT MAX(water_pollution) FROM environment_data)",
                "Cities with Maximum Water Pollution"
        ));

        btnMaxAir.setOnAction(e -> loadDataFromDatabase(
                "SELECT * FROM environment_data WHERE air_quality = (SELECT MAX(air_quality) FROM environment_data)",
                "Cities with Maximum Air Pollution"
        ));

        btnMinWater.setOnAction(e -> loadDataFromDatabase(
                "SELECT * FROM environment_data WHERE water_pollution = (SELECT MIN(water_pollution) FROM environment_data)",
                "Cities with Minimum Water Pollution"
        ));

        btnMinAir.setOnAction(e -> loadDataFromDatabase(
                "SELECT * FROM environment_data WHERE air_quality = (SELECT MIN(air_quality) FROM environment_data)",
                "Cities with Minimum Air Pollution"
        ));

        // 3. Water Range Filter
        btnFilterWater.setOnAction(e -> {
            try {
                double min = Double.parseDouble(minField.getText());
                double max = Double.parseDouble(maxField.getText());
                loadDataFromDatabase(
                        "SELECT * FROM environment_data WHERE water_pollution BETWEEN " + min + " AND " + max,
                        "Water Pollution Range: " + min + " - " + max
                );
            } catch (NumberFormatException ex) {
                showAlert("Input Error", "Please enter valid numbers for Min and Max.");
            }
        });

        // 4. Air Range Filter
        btnFilterAir.setOnAction(e -> {
            try {
                double min = Double.parseDouble(minField.getText());
                double max = Double.parseDouble(maxField.getText());
                loadDataFromDatabase(
                        "SELECT * FROM environment_data WHERE air_quality BETWEEN " + min + " AND " + max,
                        "Air Quality Range: " + min + " - " + max
                );
            } catch (NumberFormatException ex) {
                showAlert("Input Error", "Please enter valid numbers for Min and Max.");
            }
        });

        menu.getChildren().addAll(
                lblMain, btnShowAll,
                lblAnalysis, btnMaxWater, btnMaxAir, btnMinWater, btnMinAir,
                lblFilter, filterBox
        );

        ScrollPane scrollPane = new ScrollPane(menu);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    // ==========================================
    //           HELPER METHODS
    // ==========================================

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
        b.setPadding(new Insets(12));
        b.setFont(Font.font("Arial", 13));
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-cursor: hand; -fx-border-color: #34495e; -fx-border-width: 0 0 1 0;");

        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-cursor: hand; -fx-border-color: #34495e; -fx-border-width: 0 0 1 0;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-cursor: hand; -fx-border-color: #34495e; -fx-border-width: 0 0 1 0;"));

        return b;
    }

    private Label createMenuHeader(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#bdc3c7"));
        l.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        l.setPadding(new Insets(25, 0, 5, 0));
        return l;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}