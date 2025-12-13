/*
    Kamal Tarif 212009492
    Maria Matar 214655508
    Ghazal abu shibly 326333176
 */

public class CityData {

    private double waterPollution;
    private double airQuality;
    private String country;
    private String region;
    private String city;

    public CityData(double waterPollution, double airQuality,
                    String country, String region, String city) {
        this.waterPollution = waterPollution;
        this.airQuality = airQuality;
        this.country = country;
        this.region = region;
        this.city = city;
    }

    public double getWaterPollution() { return waterPollution; }
    public double getAirQuality()     { return airQuality; }
    public String getCountry()        { return country; }
    public String getRegion()         { return region; }
    public String getCity()           { return city; }

    @Override
    public String toString() {
        return "CityData{" +
                "waterPollution=" + waterPollution +
                ", airQuality=" + airQuality +
                ", country='" + country + '\'' +
                ", region='" + region + '\'' +
                ", city='" + city + '\'' +
                '}';
    }
}
