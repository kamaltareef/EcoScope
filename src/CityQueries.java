/*
    Kamal Tarif 212009492
    Maria Matar 214655508
    Ghazal abu shibly 326333176
 */
import java.util.ArrayList;
import java.util.List;

public class CityQueries {

    // Find maximum water pollution value in the list
    public static double getMaxWaterPollution(List<CityData> cities) {
        double max = Double.NEGATIVE_INFINITY;

        for (CityData c : cities) {
            if (c.getWaterPollution() > max) {
                max = c.getWaterPollution();
            }
        }
        return max;
    }

    // Find maximum air quality value in the list
    public static double getMaxAirQuality(List<CityData> cities) {
        double max = Double.NEGATIVE_INFINITY;

        for (CityData c : cities) {
            if (c.getAirQuality() > max) {
                max = c.getAirQuality();
            }
        }
        return max;
    }

    // Return all rows (cities) where water pollution is maximal
    public static List<CityData> getCitiesWithMaxWaterPollution(List<CityData> cities) {
        double maxWater = getMaxWaterPollution(cities);
        List<CityData> result = new ArrayList<>();

        for (CityData c : cities) {
            if (c.getWaterPollution() == maxWater) {
                result.add(c);
            }
        }
        return result;
    }

    // Return all rows (cities) where air quality is maximal
    public static List<CityData> getCitiesWithMaxAirQuality(List<CityData> cities) {
        double maxAir = getMaxAirQuality(cities);
        List<CityData> result = new ArrayList<>();

        for (CityData c : cities) {
            if (c.getAirQuality() == maxAir) {
                result.add(c);
            }
        }
        return result;
    }
}
