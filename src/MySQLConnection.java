/*
    Kamal Tarif 212009492
    Maria Matar 214655508
    Ghazal abu shibly 326333176
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MySQLConnection {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/kamaldb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String user = "root";
        String password = "1234";

        // pollution range example: X to Y
        double minPollution = 50.0; // X
        double maxPollution = 60.0; // Y

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("✅ Connected to MySQL successfully!\n");

            // דוגמה ל-10 השורות הראשונות
            //showSampleData(conn);

            // ערים עם זיהום מים בין X ל-Y
            System.out.println("\n==============================");
            System.out.println("Cities where water pollution is between " +
                    minPollution + " and " + maxPollution + ":");
            System.out.println("==============================");
            printCitiesInWaterPollutionRange(conn, minPollution, maxPollution);

            // מספר הערים בטווח זיהום המים בין X ל-Y
            System.out.println("\n==============================");
            System.out.println("Number of cities in this pollution range:");
            System.out.println("==============================");
            printNumOfCitiesInWaterPollutionRange(conn, minPollution, maxPollution);

            // ערים עם זיהום האוויר בין X ל-Y
            System.out.println("\n==============================");
            System.out.println("Cities where air quality is between " +
                    minPollution + " and " + maxPollution + ":");
            System.out.println("==============================");
            printCitiesInAirQualityRange(conn, minPollution, maxPollution);

            // מספר הערים בטווח זיהום האוויר בין X ל-Y
            System.out.println("\n==============================");
            System.out.println("Number of cities in this pollution range:");
            System.out.println("==============================");
            printNumOfCitiesInAirQualityRange(conn, minPollution, maxPollution);

            // מדינות עם זיהום מים מינימלי
            System.out.println("\n==============================");
            System.out.println("Countries with MIN water pollution:");
            System.out.println("==============================");
            printCountriesWithMinWaterPollution(conn);

            // מדינות עם זיהום מים מקסימלי
            System.out.println("\n==============================");
            System.out.println("Countries with MAX water pollution:");
            System.out.println("==============================");
            printCountriesWithMaxWaterPollution(conn);

            // מדינות עם זיהום אוויר מינימלי
            System.out.println("\n==============================");
            System.out.println("Countries with MIN air quality (lowest air pollution):");
            System.out.println("==============================");
            printCountriesWithMinAirQuality(conn);

            // מדינות עם זיהום אוויר מקסימלי
            System.out.println("\n==============================");
            System.out.println("Countries with MAX air quality (highest air pollution):");
            System.out.println("==============================");
            printCountriesWithMaxAirQuality(conn);

            // אזורים עם זיהום מים מינימלי
            System.out.println("\n==============================");
            System.out.println("Regions with MIN water pollution:");
            System.out.println("==============================");
            printRegionsWithMinWaterPollution(conn);

            // אזורים עם זיהום מים מקסימלי
            System.out.println("\n==============================");
            System.out.println("Regions with MAX water pollution:");
            System.out.println("==============================");
            printRegionsWithMaxWaterPollution(conn);

            // אזורים עם זיהום אוויר מינימלי
            System.out.println("\n==============================");
            System.out.println("Regions with MIN air quality (lowest air pollution):");
            System.out.println("==============================");
            printRegionsWithMinAirQuality(conn);

            // אזורים עם זיהום אוויר מקסימלי
            System.out.println("\n==============================");
            System.out.println("Regions with MAX air quality (highest air pollution):");
            System.out.println("==============================");
            printRegionsWithMaxAirQuality(conn);



        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Show first 10 rows from the original table
     */
    private static void showSampleData(Connection conn) throws SQLException {
        String sql = "SELECT water_pollution, air_quality, country, region, city " +
                "FROM environment_data " +
                "LIMIT 10";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // Header
            System.out.printf("%-5s %-15s %-15s %-30s %-25s %-20s%n",
                    "#", "Water Pollution", "Air Quality", "Country", "Region", "City");
            System.out.println("-------------------------------------------------------------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                double water = rs.getDouble("water_pollution");
                double air = rs.getDouble("air_quality");
                String country = rs.getString("country");
                String region = rs.getString("region");
                String city = rs.getString("city");

                System.out.printf("%-5d %-15.6f %-15.6f %-30s %-25s %-20s%n",
                        rowNum++, water, air, country, region, city);
            }
        }
    }


    /**
     * Query #1:
     * מיהם הערים בהן טווח הזיהום הוא בין X ל-Y?
     */
    private static void printCitiesInWaterPollutionRange(Connection conn,
                                                    double min, double max) throws SQLException {
        String sql =
                "SELECT DISTINCT water_pollution, country, region, city " +
                        "FROM environment_data " +
                        "WHERE water_pollution BETWEEN ? AND ? " +
                        "ORDER BY water_pollution";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, min);
            stmt.setDouble(2, max);

            try (ResultSet rs = stmt.executeQuery()) {
                System.out.printf("%-5s %-15s %-30s %-25s %-20s%n",
                        "#", "Water Pollution", "Country", "Region", "City");
                System.out.println("-------------------------------------------------------------------------------------------------------------");

                int rowNum = 1;
                while (rs.next()) {
                    double water = rs.getDouble("water_pollution");
                    String country = rs.getString("country");
                    String region = rs.getString("region");
                    String city = rs.getString("city");

                    System.out.printf("%-5d %-15.3f %-30s %-25s %-20s%n",
                            rowNum++, water, country, region, city);
                }
            }
        }
    }

    /**
     * Query #2:
     * מה מספר הערים בהן טווח הזיהום הוא בין X ל-Y?
     */
    private static void printNumOfCitiesInWaterPollutionRange(Connection conn,
                                                              double min, double max) throws SQLException {
        String sql =
                "SELECT COUNT(city) AS num_cities " +
                        "FROM environment_data " +
                        "WHERE water_pollution BETWEEN ? AND ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, min);
            stmt.setDouble(2, max);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("num_cities");
                    System.out.println("Number of cities: " + count);
                } else {
                    System.out.println("No result returned.");
                }
            }
        }
    }

    /**
     * Query #1:
     * מיהם הערים בהן טווח הזיהום הוא בין X ל-Y?
     */
    private static void printCitiesInAirQualityRange(Connection conn,
                                                         double min, double max) throws SQLException {
        String sql =
                "SELECT DISTINCT air_quality, country, region, city " +
                        "FROM environment_data " +
                        "WHERE air_quality BETWEEN ? AND ? " +
                        "ORDER BY air_quality";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, min);
            stmt.setDouble(2, max);

            try (ResultSet rs = stmt.executeQuery()) {
                System.out.printf("%-5s %-15s %-30s %-25s %-20s%n",
                        "#", "Air Quality", "Country", "Region", "City");
                System.out.println("-------------------------------------------------------------------------------------------------------------");

                int rowNum = 1;
                while (rs.next()) {
                    double air = rs.getDouble("air_quality");
                    String country = rs.getString("country");
                    String region = rs.getString("region");
                    String city = rs.getString("city");

                    System.out.printf("%-5d %-15.3f %-30s %-25s %-20s%n",
                            rowNum++, air, country, region, city);
                }
            }
        }
    }

    /**
     * Query #2:
     * מה מספר הערים בהן טווח הזיהום הוא בין X ל-Y?
     */
    private static void printNumOfCitiesInAirQualityRange(Connection conn,
                                                              double min, double max) throws SQLException {
        String sql =
                "SELECT COUNT(DISTINCT city) AS num_cities " +
                        "FROM environment_data " +
                        "WHERE air_quality BETWEEN ? AND ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, min);
            stmt.setDouble(2, max);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt("num_cities");
                    System.out.println("Number of cities: " + count);
                } else {
                    System.out.println("No result returned.");
                }
            }
        }
    }


    /**
     * מדינות בהן זיהום המים הוא הקטן ביותר
     */
    private static void printCountriesWithMinWaterPollution(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT country, water_pollution " +
                        "FROM environment_data " +
                        "WHERE water_pollution = (SELECT MIN(water_pollution) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-30s %-20s%n", "#", "Country", "Water Pollution");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String country = rs.getString("country");
                double water = rs.getDouble("water_pollution");

                System.out.printf("%-5d %-30s %-20.3f%n",
                        rowNum++, country, water);
            }
        }
    }


    /**
     * מדינות בהן זיהום המים הוא הגדול ביותר
     */
    private static void printCountriesWithMaxWaterPollution(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT country, water_pollution " +
                        "FROM environment_data " +
                        "WHERE water_pollution = (SELECT MAX(water_pollution) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-30s %-20s%n", "#", "Country", "Water Pollution");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String country = rs.getString("country");
                double water = rs.getDouble("water_pollution");

                System.out.printf("%-5d %-30s %-20.3f%n",
                        rowNum++, country, water);
            }
        }
    }


    /**
     * מדינות בהן זיהום האוויר הוא הקטן ביותר
     */
    private static void printCountriesWithMinAirQuality(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT country, air_quality " +
                        "FROM environment_data " +
                        "WHERE air_quality = (SELECT MIN(air_quality) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-30s %-20s%n", "#", "Country", "Air Quality");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String country = rs.getString("country");
                double air = rs.getDouble("air_quality");

                System.out.printf("%-5d %-30s %-20.3f%n",
                        rowNum++, country, air);
            }
        }
    }


    /**
     * מדינות בהן זיהום האוויר הוא הגדול ביותר
     */
    private static void printCountriesWithMaxAirQuality(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT country, air_quality " +
                        "FROM environment_data " +
                        "WHERE air_quality = (SELECT MAX(air_quality) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-30s %-20s%n", "#", "Country", "Air Quality");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String country = rs.getString("country");
                double air = rs.getDouble("air_quality");

                System.out.printf("%-5d %-30s %-20.3f%n",
                        rowNum++, country, air);
            }
        }
    }


    /**
     * אזורים בהן זיהום המים הוא הקטן ביותר
     */
    private static void printRegionsWithMinWaterPollution(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT region, water_pollution " +
                        "FROM environment_data " +
                        "WHERE water_pollution = (SELECT MIN(water_pollution) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-38s %-20s%n", "#", "Region", "Water Pollution");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String region = rs.getString("region");
                double water = rs.getDouble("water_pollution");

                System.out.printf("%-5d %-38s %-20.3f%n",
                        rowNum++, region, water);
            }
        }
    }


    /**
     * אזורים בהן זיהום המים הוא הגדול ביותר
     */
    private static void printRegionsWithMaxWaterPollution(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT region, water_pollution " +
                        "FROM environment_data " +
                        "WHERE water_pollution = (SELECT MAX(water_pollution) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-38s %-20s%n", "#", "Region", "Water Pollution");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String region = rs.getString("region");
                double water = rs.getDouble("water_pollution");

                System.out.printf("%-5d %-38s %-20.3f%n",
                        rowNum++, region, water);
            }
        }
    }


    /**
     * אזורים בהן זיהום האוויר הוא הקטן ביותר
     */
    private static void printRegionsWithMinAirQuality(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT region, air_quality " +
                        "FROM environment_data " +
                        "WHERE air_quality = (SELECT MIN(air_quality) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-40s %-20s%n", "#", "Region", "Air Quality");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String region = rs.getString("region");
                double air = rs.getDouble("air_quality");

                System.out.printf("%-5d %-40s %-20.3f%n",
                        rowNum++, region, air);
            }
        }
    }


    /**
     * אזורים בהן זיהום האוויר הוא הגדול ביותר
     */
    private static void printRegionsWithMaxAirQuality(Connection conn) throws SQLException {
        String sql =
                "SELECT DISTINCT region, air_quality " +
                        "FROM environment_data " +
                        "WHERE air_quality = (SELECT MAX(air_quality) FROM environment_data)";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.printf("%-5s %-38s   %-20s%n", "#", "Region", "Air Quality");
            System.out.println("-----------------------------------------------------------");

            int rowNum = 1;
            while (rs.next()) {
                String region = rs.getString("region");
                double air = rs.getDouble("air_quality");

                System.out.printf("%-5d %-38s   %-20.3f%n",
                        rowNum++, region, air);
            }
        }
    }



}
