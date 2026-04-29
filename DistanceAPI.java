import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class DistanceAPI {

    public static double getDistance(String src, String dest) {
        try {
            double[] coords1 = getCoords(src);
            double[] coords2 = getCoords(dest);
            if (coords1 == null || coords2 == null) return -1.0;
            return calculateHaversine(coords1[0], coords1[1], coords2[0], coords2[1]);
        } catch (Exception e) {
            System.out.println("API Error: " + e.getMessage());
            return -1.0;
        }
    }

    private static double[] getCoords(String city) throws Exception {
        String urlString = "https://nominatim.openstreetmap.org/search?q=" + city.replace(" ", "+") + "&format=json&limit=1";
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "EasyTravelsApp/1.0"); 

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) response.append(line);
        in.close();

        String json = response.toString();
        if (json.length() < 10) return null; 

        String latStr = extractValue(json, "\"lat\":\"");
        String lonStr = extractValue(json, "\"lon\":\"");

        if (latStr != null && lonStr != null) {
            return new double[]{Double.parseDouble(latStr), Double.parseDouble(lonStr)};
        }
        return null;
    }

    private static String extractValue(String json, String key) {
        int startIndex = json.indexOf(key);
        if (startIndex == -1) return null;
        startIndex += key.length();
        int endIndex = json.indexOf("\"", startIndex);
        if (endIndex == -1) return null;
        return json.substring(startIndex, endIndex);
    }

    private static double calculateHaversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; 
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}