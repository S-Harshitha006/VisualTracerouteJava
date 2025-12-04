package app.net;

import app.model.Hop;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TracerouteRunner {

    public interface HopListener {
        void onHop(Hop hop);
        void onDone();
        void onError(String msg);
    }

    private final ExecutorService pool = Executors.newSingleThreadExecutor();

    // Regex patterns for Windows 'tracert -d' output
    private static final Pattern HOP_LINE = Pattern.compile("^\\s*(\\d+)\\s+.*$");
    private static final Pattern IP_PATTERN = Pattern.compile("(\\d+\\.\\d+\\.\\d+\\.\\d+)");
    private static final Pattern MS_PATTERN = Pattern.compile("<?(\\d+) ms");

    public void traceAsync(String target, HopListener listener) {
        pool.submit(() -> {
            try {
                // 🔹 First resolve domain to IP
                InetAddress addr = InetAddress.getByName(target);
                String ip = addr.getHostAddress();
                System.out.println("Resolved " + target + " -> " + ip);

                List<String> cmd = new ArrayList<>();
                String os = System.getProperty("os.name").toLowerCase();
                ProcessBuilder pb;
                if (os.contains("win")) {
                    cmd.add("cmd"); cmd.add("/c"); cmd.add("tracert");
                    cmd.add("-d"); cmd.add("-h"); cmd.add("30");
                    cmd.add("-w"); cmd.add("500");
                    cmd.add(ip); // use resolved IP
                    pb = new ProcessBuilder(cmd);
                } else {
                    // Linux / Mac fallback
                    cmd.add("/bin/sh"); cmd.add("-c"); cmd.add("traceroute -n -q 1 " + ip);
                    pb = new ProcessBuilder(cmd);
                }

                Process p = pb.start();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        Hop hop = parseLine(line);
                        if (hop != null) {
                            listener.onHop(hop);
                        }
                    }
                }
                int code = p.waitFor();
                if (code == 0) listener.onDone();
                else listener.onError("Traceroute exited with code " + code);

            } catch (IOException | InterruptedException e) {
                listener.onError(e.getMessage());
            } catch (Exception e) {
                listener.onError("DNS resolution failed: " + e.getMessage());
            }
        });
    }

    private Hop parseLine(String line) {
        Matcher mHop = HOP_LINE.matcher(line);
        if (!mHop.find()) return null;
        // Extract hop number
        int hopNo;
        try { hopNo = Integer.parseInt(mHop.group(1)); } catch (Exception e) { hopNo = -1; }

        // Find an IPv4 address on the line
        Matcher mIp = IP_PATTERN.matcher(line);
        if (!mIp.find()) return null; // skip if no IP (e.g., Request timed out.)

        String ip = mIp.group(1);

        // Collect all 'X ms' values on the line and take minimum
        Matcher mMs = MS_PATTERN.matcher(line);
        double best = Double.NaN;
        while (mMs.find()) {
            try {
                double v = Double.parseDouble(mMs.group(1));
                if (Double.isNaN(best) || v < best) best = v;
            } catch (NumberFormatException ignored) {}
        }
        if (Double.isNaN(best)) best = -1;

        return new Hop(hopNo, ip, best);
    }
}
