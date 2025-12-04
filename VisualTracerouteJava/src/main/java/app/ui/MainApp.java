package app.ui;

import app.model.Hop;
import app.net.GeoIpClient;
import app.net.TracerouteRunner;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.util.HashSet;

public class MainApp extends Application {

    private WebEngine webEngine;
    private TextArea log;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Live Internet Path Visualization (JavaFX)");

        // Top bar
        TextField target = new TextField("8.8.8.8");
        target.setPromptText("Enter domain or IP");
        Button go = new Button("Start Trace");
        HBox top = new HBox(8, new Label("Target:"), target, go);
        top.setPadding(new Insets(10));

        // WebView with Leaflet map
        WebView webView = new WebView();
        webEngine = webView.getEngine();
        String url = getClass().getResource("/map.html").toExternalForm();
        webEngine.load(url);

        // Log area
        log = new TextArea();
        log.setEditable(false);
        log.setPrefRowCount(6);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(webView);
        root.setBottom(log);

        stage.setScene(new Scene(root, 1100, 700));
        stage.show();

        GeoIpClient geo = new GeoIpClient();
        TracerouteRunner runner = new TracerouteRunner();

        // ===== Button Action with duplicate detection =====
        go.setOnAction(e -> {
            String tgt = target.getText().trim();
            if (tgt.isEmpty()) return;

            append("Starting trace to " + tgt + "...\n");
            runJs("resetMap()");

            HashSet<String> plottedIPs = new HashSet<>();        // Track duplicate IPs
            HashSet<String> plottedLocations = new HashSet<>();  // Track duplicate lat/lon

            runner.traceAsync(tgt, new TracerouteRunner.HopListener() {
                @Override
                public void onHop(Hop hop) {
                    // Enrich with GeoIP
                    var gi = geo.lookup(hop.ip);
                    if (gi != null) {
                        hop.lat = gi.lat;
                        hop.lon = gi.lon;
                        hop.city = gi.city;
                        hop.country = gi.country;
                        hop.asn = gi.asn;
                        hop.isp = gi.isp;
                    }

                    // Duplicate IP check
                    if (plottedIPs.contains(hop.ip)) {
                        append(String.format("#%d %s  %.1f ms  (Duplicate IP, skipped)\n", hop.hopNo, hop.ip, hop.rttMs));
                        return;
                    }
                    plottedIPs.add(hop.ip);

                    // Duplicate location check
                    String locKey = hop.lat + "," + hop.lon;
                    if (hop.lat != null && hop.lon != null && plottedLocations.contains(locKey)) {
                        append(String.format("#%d %s  %.1f ms  (Duplicate location, skipped)\n", hop.hopNo, hop.ip, hop.rttMs));
                        return;
                    }
                    if (hop.lat != null && hop.lon != null) plottedLocations.add(locKey);

                    // Log hop info
                    append(String.format("#%d %s  %.1f ms  %s, %s  %s %s\n",
                            hop.hopNo, hop.ip, hop.rttMs,
                            hop.city != null ? hop.city : "?",
                            hop.country != null ? hop.country : "?",
                            hop.asn != null ? hop.asn : "",
                            hop.isp != null ? ("(" + hop.isp + ")") : ""));

                    // Plot on map if lat/lon exists
                    if (hop.lat != null && hop.lon != null) {
                        String label = hop.popupLabel().replace("\"", "'"); // basic escape
                        Platform.runLater(() -> runJs(String.format("addHop(%f,%f,\"%s\")", hop.lat, hop.lon, label)));
                    }
                }

                @Override
                public void onDone() {
                    append("\nTrace complete.\n");
                }

                @Override
                public void onError(String msg) {
                    append("\nError: " + msg + "\n");
                }
            });
        });
    }

    private void runJs(String script) {
        Platform.runLater(() -> webEngine.executeScript(script));
    }

    private void append(String s) {
        Platform.runLater(() -> log.appendText(s));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
