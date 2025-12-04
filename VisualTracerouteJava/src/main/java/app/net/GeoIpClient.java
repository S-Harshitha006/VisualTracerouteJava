package app.net;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GeoIpClient {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public static class GeoInfo {
        public Double lat, lon;
        public String city, country, asn, isp;
    }

    public GeoInfo lookup(String ip) {
        try {
            // Skip private/reserved ranges quickly
            if (ip.startsWith("10.") || ip.startsWith("192.168.") || ip.startsWith("172.16.") || ip.startsWith("172.17.") || ip.startsWith("172.18.") || ip.startsWith("172.19.") || ip.startsWith("172.2") || ip.startsWith("127.") ) {
                return null;
            }
            String url = "http://ip-api.com/json/" + ip + "?fields=status,message,country,city,lat,lon,as,org";
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            JsonNode root = mapper.readTree(resp.body());
            if (!"success".equals(root.path("status").asText())) {
                return null;
            }
            GeoInfo gi = new GeoInfo();
            gi.lat = root.path("lat").isMissingNode() ? null : root.path("lat").asDouble();
            gi.lon = root.path("lon").isMissingNode() ? null : root.path("lon").asDouble();
            gi.city = root.path("city").asText(null);
            gi.country = root.path("country").asText(null);
            gi.asn = root.path("as").asText(null);
            gi.isp = root.path("org").asText(null);
            return gi;
        } catch (IOException | InterruptedException e) {
            return null;
        }
    }
}
