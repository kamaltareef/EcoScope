/*
    Kamal Tarif 212009492
    Maria Matar 214655508
    Ghazal abu shibly 326333176
 */
import com.opencsv.CSVReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReadCsvFile {

    public static List<CityData> loadCities(String filePath) {
        List<CityData> cities = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {

            // קורא header
            String[] header = reader.readNext();
            if (header == null) {
                System.out.println("CSV file is empty");
                return cities;
            }

            Map<String, Integer> indexByName = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                String name = header[i].replace("\"", "").trim();
                indexByName.put(name, i);
            }

            int idxCity           = indexByName.get("City");
            int idxRegion         = indexByName.get("Region");
            int idxCountry        = indexByName.get("Country");
            int idxAirQuality     = indexByName.get("AirQuality");
            int idxWaterPollution = indexByName.get("WaterPollution");

            String[] line;
            while ((line = reader.readNext()) != null) {

                String city       = line[idxCity].replace("\"", "").trim();
                String region     = line[idxRegion].replace("\"", "").trim();
                String country    = line[idxCountry].replace("\"", "").trim();
                String airStr     = line[idxAirQuality].replace("\"", "").trim();
                String waterStr   = line[idxWaterPollution].replace("\"", "").trim();

                double airQuality     = Double.parseDouble(airStr);
                double waterPollution = Double.parseDouble(waterStr);

                CityData cityData = new CityData(
                        waterPollution,
                        airQuality,
                        country,
                        region,
                        city
                );

                cities.add(cityData);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return cities;
    }
}
