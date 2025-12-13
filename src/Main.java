/*
    Kamal Tarif 212009492
    Maria Matar 214655508
    Ghazal abu shibly 326333176
 */

import java.util.List;

public class Main {
    public static void main(String[] args) {

        String filePath = "C:/Users/KAMAL TAREEF/Desktop/סמסטר א/מבוא לתכנות מערכות/cities_air_quality_water_pollution.18-10-2021.csv";

        List<CityData> cities = ReadCsvFile.loadCities(filePath);

        // 1) הצגת כמה שורות ראשונות
        //int limit = 10;
        //System.out.println("=== First " + limit + " rows ===");
        //printTable(cities, limit);

        // 2) שאילתה: האזורים שבהם זיהום המים מקסימלי
        List<CityData> maxWaterCities = CityQueries.getCitiesWithMaxWaterPollution(cities);
        double maxWater = CityQueries.getMaxWaterPollution(cities);

        System.out.println();
        System.out.println("================================================");
        System.out.println("=== Regions with MAX water pollution (" + maxWater + ") ===");
        System.out.println("================================================");
        printTable(maxWaterCities, maxWaterCities.size());
        System.out.println();
        // 3) שאילתה: האזורים שבהם רמת ה- (AirQuality) היא מקסימלית
        List<CityData> maxAirCities = CityQueries.getCitiesWithMaxAirQuality(cities);
        double maxAir = CityQueries.getMaxAirQuality(cities);

        System.out.println();
        System.out.println("============================================");
        System.out.println("=== Regions with MAX air quality (" + maxAir + ") ===");
        System.out.println("============================================");
        printTable(maxAirCities, maxAirCities.size());
    }


    // פונקציה להציג את הטבלה
    public static void printTable(List<CityData> cities, int limit) {

        // כותרת
        System.out.printf(
                "%-4s %-18s %-18s %-30s %-30s %-25s%n",
                "#", "Water Pollution", "Air Quality", "Country", "Region", "City"
        );

        // מפריד
        System.out.println(
                "---------------------------------------------------------------------------------------------------------------"
        );

        int rowNum = 1;

        for (int i = 0; i < limit && i < cities.size(); i++) {

            CityData c = cities.get(i);

            String countryDisplay = "\"" + c.getCountry() + "\"";

            String regionDisplay =
                    (c.getRegion() == null || c.getRegion().isEmpty())
                            ? "\"\""
                            : "\"" + c.getRegion() + "\"";

            System.out.printf(
                    "%-4d %-18.3f %-18.3f %-30s %-30s %-25s%n",
                    rowNum++,
                    c.getWaterPollution(),
                    c.getAirQuality(),
                    countryDisplay,
                    regionDisplay,
                    c.getCity()
            );
        }
    }

}
