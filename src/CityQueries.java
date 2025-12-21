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

    // Find minimum water pollution value in the list
    public static double getMinWaterPollution(List<CityData> cities){
        double min = Double.NEGATIVE_INFINITY;

        for (CityData c : cities){
            if (c.getWaterPollution() < min){
                min = c.getWaterPollution();
            }
        }
        return min;
    }

    // Find minimum air quality value in the list
    public static double getMinAirQuality(List<CityData> cities){
        double min = Double.NEGATIVE_INFINITY;

        for (CityData c : cities){
            if (c.getAirQuality() < min){
                min = c.getAirQuality();
            }
        }
        return min;
    }

    // Return all rows (cities) where water pollution is minimal
    public static List<CityData> getCitiesWithMinWaterPollution(List<CityData> cities) {
        double minWater = getMinWaterPollution(cities);
        List<CityData> result = new ArrayList<>();

        for (CityData c : cities) {
            if (c.getWaterPollution() == minWater) {
                result.add(c);
            }
        }
        return result;
    }

    // Return all rows (cities) where air quality is miniimal
    public static List<CityData> getCitiesWithMinAirQuality(List<CityData> cities) {
        double minAir = getMinAirQuality(cities);
        List<CityData> result = new ArrayList<>();

        for (CityData c : cities) {
            if (c.getAirQuality() == minAir) {
                result.add(c);
            }
        }
        return result;
    }



}
