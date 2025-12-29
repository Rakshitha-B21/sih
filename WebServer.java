import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal Core-Java HTTP server to connect the Web UI (HTML/CSS/JS) with the Java logic
 * - Serves static files from ./web
 * - POST /analyze accepts JSON body, computes stress via StressCalculator, returns JSON
 * - GET /history?roll=... returns recent scores for trend display
 * - Adds permissive CORS for file-origin use; ideally open http://localhost:8080 to avoid CORS
 */
public class WebServer {
    private static final int DEFAULT_PORT = 8081; // avoid common 8080 conflicts (e.g., Jenkins)
    private static final String REPORTS_FILE = "stress_reports.csv";

    public static void main(String[] args) {
        try {
            int port = resolvePort();
            HttpServer server = createServerOnAvailablePort(port);
            server.createContext("/", new StaticHandler());
            server.createContext("/analyze", new AnalyzeHandler());
            server.createContext("/history", new HistoryHandler());
            server.createContext("/health", new HealthHandler());
            server.setExecutor(null);
            System.out.println("WebServer running at http://localhost:" + server.getAddress().getPort());
            server.start();
        } catch (Exception e) {
            System.err.println("Failed to start WebServer: " + e);
            e.printStackTrace();
        }
    }

    private static int resolvePort() {
        String fromProp = System.getProperty("port");
        if (fromProp != null) {
            try { return Integer.parseInt(fromProp); } catch (NumberFormatException ignored) {}
        }
        String fromEnv = System.getenv("PORT");
        if (fromEnv != null) {
            try { return Integer.parseInt(fromEnv); } catch (NumberFormatException ignored) {}
        }
        return DEFAULT_PORT;
    }

    private static HttpServer createServerOnAvailablePort(int startPort) throws IOException {
        int port = startPort;
        IOException last = null;
        for (int i = 0; i < 10; i++) {
            try {
                return HttpServer.create(new InetSocketAddress(port), 0);
            } catch (IOException ex) {
                last = ex;
                port++;
            }
        }
        throw last != null ? last : new IOException("Failed to bind any port");
    }

    // Common CORS headers
    private static void setCors(Headers h) {
        h.set("Access-Control-Allow-Origin", "*");
        h.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        h.set("Access-Control-Allow-Headers", "Content-Type");
        h.set("Cache-Control", "no-store");
    }

    private static void handleOptions(HttpExchange ex) throws IOException {
        setCors(ex.getResponseHeaders());
        ex.sendResponseHeaders(204, -1);
        ex.close();
    }

    // Handler to serve web files from ./web
    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { handleOptions(ex); return; }
            setCors(ex.getResponseHeaders());

            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            // prevent path traversal
            path = path.replace("..", "");
            Path base = Path.of("web").toAbsolutePath().normalize();
            Path target = base.resolve(path.substring(1)).normalize();

            if (!target.startsWith(base) || !Files.exists(target)) {
                byte[] notFound = "Not Found".getBytes(StandardCharsets.UTF_8);
                ex.sendResponseHeaders(404, notFound.length);
                try (OutputStream os = ex.getResponseBody()) { os.write(notFound); }
                return;
            }

            String contentType = guessContentType(target.toString());
            ex.getResponseHeaders().set("Content-Type", contentType);
            byte[] bytes = Files.readAllBytes(target);
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        }

        private String guessContentType(String name) {
            if (name.endsWith(".html")) return "text/html; charset=UTF-8";
            if (name.endsWith(".css")) return "text/css; charset=UTF-8";
            if (name.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (name.endsWith(".png")) return "image/png";
            if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
            if (name.endsWith(".svg")) return "image/svg+xml";
            return "application/octet-stream";
        }
    }

    // Handler to run StressCalculator from JSON body
    static class AnalyzeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { handleOptions(ex); return; }
            setCors(ex.getResponseHeaders());

            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> map = parseJsonShallow(body);
            try {
                // Build Student object
                Student s = new Student();
                s.setName(map.getOrDefault("name", ""));
                s.setRollNumber(map.getOrDefault("roll", ""));
                s.setSleepHours(parseDouble(map.get("sleep"), 7.0));
                s.setNumberOfExams((int) parseDouble(map.get("exams"), 4));
                s.setDaysLeftForExam((int) parseDouble(map.get("days"), 7));
                s.setSyllabusCompletion(parseDouble(map.get("syllabus"), 50.0));
                s.setDailyStudyHours(parseDouble(map.get("study"), 6.0));
                s.setAnxietyLevel((int) parseDouble(map.get("anxiety"), 5));
                s.setBreakFrequency((int) parseDouble(map.get("breaks"), 3));

                StressCalculator calc = new StressCalculator();
                StressReport report = calc.calculateStress(s);

                // Persist to CSV like console app
                saveReport(report);

                // Build JSON response
                String json = buildReportJson(report);
                sendJson(ex, 200, json);
            } catch (Exception e) {
                sendJson(ex, 400, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
            }
        }

        private double parseDouble(String v, double def) {
            try { return v == null ? def : Double.parseDouble(v); } catch (Exception e) { return def; }
        }

        private void saveReport(StressReport report) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(REPORTS_FILE, true))) {
                writer.write(report.toCSV());
                writer.newLine();
            } catch (IOException ignored) {}
        }

        private String buildReportJson(StressReport r) {
            // Serialize triggers and suggestions arrays
            StringBuilder t = new StringBuilder();
            t.append("[");
            for (int i = 0; i < r.getTriggers().size(); i++) {
                if (i > 0) t.append(',');
                t.append('"').append(escape(r.getTriggers().get(i))).append('"');
            }
            t.append("]");

            StringBuilder s = new StringBuilder();
            s.append("[");
            for (int i = 0; i < r.getSuggestions().size(); i++) {
                if (i > 0) s.append(',');
                s.append('"').append(escape(r.getSuggestions().get(i))).append('"');
            }
            s.append("]");

            return "{" +
                "\"name\":\"" + escape(r.getStudentName()) + "\"," +
                "\"roll\":\"" + escape(r.getRollNumber()) + "\"," +
                "\"score\":" + String.format(Locale.US, "%.2f", r.getStressScore()) + "," +
                "\"level\":\"" + escape(r.getStressLevel()) + "\"," +
                "\"impacts\":{" +
                    "\"sleep\":" + fmt(r.getSleepImpact()) + "," +
                    "\"workload\":" + fmt(r.getWorkloadImpact()) + "," +
                    "\"preparation\":" + fmt(r.getPreparationImpact()) + "," +
                    "\"anxiety\":" + fmt(r.getAnxietyImpact()) + "," +
                    "\"recovery\":" + fmt(r.getRecoveryImpact()) +
                "}," +
                "\"triggers\":" + t + "," +
                "\"suggestions\":" + s + "," +
                "\"timestamp\":\"" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")) + "\"" +
            "}";
        }

        private String fmt(double v) { return String.format(Locale.US, "%.2f", v); }
    }

    // Handler to serve trend data from CSV
    static class HistoryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { handleOptions(ex); return; }
            setCors(ex.getResponseHeaders());

            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String query = ex.getRequestURI().getRawQuery();
            Map<String, String> params = parseQuery(query);
            String roll = params.getOrDefault("roll", "");

            List<Double> scores = new ArrayList<>();
            File f = new File(REPORTS_FILE);
            if (f.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length >= 4 && parts[1].trim().equalsIgnoreCase(roll.trim())) {
                            scores.add(Double.parseDouble(parts[3]));
                        }
                    }
                } catch (Exception ignored) {}
            }

            StringBuilder arr = new StringBuilder("[");
            for (int i = 0; i < scores.size(); i++) {
                if (i > 0) arr.append(',');
                arr.append(String.format(Locale.US, "%.2f", scores.get(i)));
            }
            arr.append("]");
            String json = "{\"roll\":\"" + escape(roll) + "\",\"scores\":" + arr + "}";
            sendJson(ex, 200, json);
        }
    }

    static class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) { handleOptions(ex); return; }
            setCors(ex.getResponseHeaders());
            sendJson(ex, 200, "{\"status\":\"ok\"}");
        }
    }

    private static void sendJson(HttpExchange ex, int code, String body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    // Very small JSON parser for flat key-values (numbers/strings)
    private static Map<String, String> parseJsonShallow(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        // match "key" : value  where value can be number or "string"
        Pattern p = Pattern.compile("\\\"(.*?)\\\"\\s*:\\s*(\\\"(.*?)\\\"|[-]?[0-9]+(?:\\.[0-9]+)?)");
        Matcher m = p.matcher(json);
        while (m.find()) {
            String key = m.group(1);
            String raw = m.group(2);
            String val = raw;
            if (raw.startsWith("\"") && raw.endsWith("\"")) {
                val = raw.substring(1, raw.length() - 1);
            }
            map.put(key, unescape(val));
        }
        return map;
    }

    private static Map<String, String> parseQuery(String q) {
        Map<String, String> map = new HashMap<>();
        if (q == null || q.isBlank()) return map;
        for (String part : q.split("&")) {
            String[] kv = part.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
