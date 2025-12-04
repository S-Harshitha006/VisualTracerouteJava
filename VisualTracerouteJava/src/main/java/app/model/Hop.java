package app.model;

public class Hop {
    public final int hopNo;
    public final String ip;
    public final double rttMs;
    public Double lat;
    public Double lon;
    public String city;
    public String country;
    public String asn;   // e.g., AS15169 Google LLC
    public String isp;   // org field

    public Hop(int hopNo, String ip, double rttMs) {
        this.hopNo = hopNo;
        this.ip = ip;
        this.rttMs = rttMs;
    }

    public String popupLabel() {
        StringBuilder sb = new StringBuilder();
        sb.append("Hop ").append(hopNo).append(": ").append(ip);
        sb.append("<br>RTT: ").append(String.format("%.1f ms", rttMs));
        if (city != null || country != null) {
            sb.append("<br>").append(city != null ? city : "?").append(", ").append(country != null ? country : "?");
        }
        if (asn != null || isp != null) {
            sb.append("<br>").append(asn != null ? asn : "").append(isp != null ? (" (" + isp + ")") : "");
        }
        return sb.toString();
    }
}
