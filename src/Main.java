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

        //שאילתה: האזורים שבהם זיהום המים מקסימלי
        List<CityData> maxWaterCities = CityQueries.getCitiesWithMaxWaterPollution(cities);
        double maxWater = CityQueries.getMaxWaterPollution(cities);
        System.out.println();
        System.out.println("================================================");
        System.out.println("=== Regions with MAX water pollution (" + maxWater + ") ===");
        System.out.println("================================================");
        printTable(maxWaterCities, maxWaterCities.size());
        System.out.println();

        //שאילתה: האזורים שבהם רמת זיהום האוויר היא מקסימלית
        List<CityData> maxAirCities = CityQueries.getCitiesWithMaxAirQuality(cities);
        double maxAir = CityQueries.getMaxAirQuality(cities);
        System.out.println();
        System.out.println("============================================");
        System.out.println("=== Regions with MAX air quality (" + maxAir + ") ===");
        System.out.println("============================================");
        printTable(maxAirCities, maxAirCities.size());

        //שאילתה: האזורים שבהם זיהום המים מינימלי
        List<CityData> minWaterCities = CityQueries.getCitiesWithMinWaterPollution(cities);
        double minWater = CityQueries.getMinWaterPollution(cities);
        System.out.println();
        System.out.println("================================================");
        System.out.println("=== Regions with MIN water pollution (" + minWater + ") ===");
        System.out.println("================================================");
        printTable(minWaterCities, minWaterCities.size());
        System.out.println();

        //שאילתה: האזורים שבהם רמת זיהום האוויר היא מינימלי
        List<CityData> minAirCities = CityQueries.getCitiesWithMinAirQuality(cities);
        double minAir = CityQueries.getMinAirQuality(cities);
        System.out.println();
        System.out.println("============================================");
        System.out.println("=== Regions with MIN air quality (" + minAir + ") ===");
        System.out.println("============================================");
        printTable(minAirCities, minAirCities.size());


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
