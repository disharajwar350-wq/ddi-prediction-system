package com.ddi.service;

import org.springframework.stereotype.Service;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Service
public class MLPredictionService {

    private static final String ML_URL =
        "http://localhost:5000/predict";
    private static final String HEALTH_URL =
        "http://localhost:5000/health";

    public MLResult predict(String drug1,
                            String drug2) {
        try {
            String json = String.format(
                "{\"drug1\":\"%s\","
                + "\"drug2\":\"%s\","
                + "\"mechanism\":45,"
                + "\"model\":\"GNN\"}",
                escapeJson(drug1),
                escapeJson(drug2));

            URL url = new URL(ML_URL);
            HttpURLConnection conn =
                (HttpURLConnection)
                    url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty(
                "Content-Type",
                "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);

            try (OutputStream os =
                     conn.getOutputStream()) {
                os.write(json.getBytes(
                    StandardCharsets.UTF_8));
            }

            if (conn.getResponseCode() == 200) {
                BufferedReader br =
                    new BufferedReader(
                        new InputStreamReader(
                            conn.getInputStream(),
                            StandardCharsets.UTF_8));
                StringBuilder sb =
                    new StringBuilder();
                String line;
                while ((line = br.readLine())
                        != null) {
                    sb.append(line);
                }
                br.close();
                String response = sb.toString();
                System.out.println(
                    "Flask response: "
                        + response);
                return parseResponse(response);
            }

        } catch (Exception e) {
            System.out.println(
                "ML API unavailable: "
                    + e.getMessage());
            System.out.println(
                "Using rule-based fallback");
        }
        return null;
    }

    public boolean isAvailable() {
        try {
            URL url = new URL(HEALTH_URL);
            HttpURLConnection conn =
                (HttpURLConnection)
                    url.openConnection();
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(3000);
            return conn.getResponseCode()
                == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private MLResult parseResponse(
            String json) {
        MLResult r = new MLResult();
        r.setSeverity(
            extract(json, "severity"));
        r.setLabel(
            extract(json, "label"));
        r.setDescription(
            extract(json, "description"));
        r.setMethod(
            extract(json, "method"));
        r.setConfidence(
            extract(json, "confidence"));
        try {
            r.setConfidencePct(
                Integer.parseInt(
                    extractNumber(
                        json,
                        "confidence_pct")));
        } catch (Exception e) {
            r.setConfidencePct(0);
        }
        return r;
    }

    private String extract(String json,
                            String key) {
        try {
            String search =
                "\"" + key + "\"";
            int start =
                json.indexOf(search);
            if (start == -1) return "";
            start += search.length();

            // Skip colon and spaces
            while (start < json.length()
                && (json.charAt(start) == ':'
                    || json.charAt(start)
                        == ' ')) {
                start++;
            }

            // Must be a string value
            if (start >= json.length()
                || json.charAt(start)
                    != '"') {
                return "";
            }
            start++; // skip opening quote

            StringBuilder sb =
                new StringBuilder();
            while (start < json.length()) {
                char ch =
                    json.charAt(start);
                if (ch == '\\'
                    && start + 1
                        < json.length()) {
                    start++;
                    char next =
                        json.charAt(start);
                    if (next == '"') {
                        sb.append('"');
                    } else if (next == 'n') {
                        sb.append('\n');
                    } else if (next == 't') {
                        sb.append('\t');
                    } else if (next == 'r') {
                        sb.append('\r');
                    } else if (next == 'u'
                        && start + 4
                            < json.length()) {
                        String hex =
                            json.substring(
                                start + 1,
                                start + 5);
                        try {
                            sb.append((char)
                                Integer
                                .parseInt(
                                    hex, 16));
                        } catch (
                                Exception e) {
                            sb.append(next);
                        }
                        start += 4;
                    } else {
                        sb.append(next);
                    }
                } else if (ch == '"') {
                    break;
                } else {
                    sb.append(ch);
                }
                start++;
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private String extractNumber(
            String json, String key) {
        try {
            String search =
                "\"" + key + "\":";
            int start =
                json.indexOf(search);
            if (start == -1) return "0";
            start += search.length();

            while (start < json.length()
                && json.charAt(start) == ' ') {
                start++;
            }

            if (start < json.length()
                && json.charAt(start)
                    == '"') {
                start++;
            }

            int end = start;
            while (end < json.length()) {
                char c = json.charAt(end);
                if (c == ','
                    || c == '}'
                    || c == '"'
                    || c == ' '
                    || c == '\n') {
                    break;
                }
                end++;
            }
            return json.substring(
                start, end).trim();
        } catch (Exception e) {
            return "0";
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static class MLResult {
        private String severity;
        private String label;
        private String description;
        private String method;
        private String confidence;
        private int    confidencePct;

        public String getSeverity() {
            return severity; }
        public void setSeverity(String v) {
            severity = v; }

        public String getLabel() {
            return label; }
        public void setLabel(String v) {
            label = v; }

        public String getDescription() {
            return description; }
        public void setDescription(
                String v) {
            description = v; }

        public String getMethod() {
            return method; }
        public void setMethod(String v) {
            method = v; }

        public String getConfidence() {
            return confidence; }
        public void setConfidence(
                String v) {
            confidence = v; }

        public int getConfidencePct() {
            return confidencePct; }
        public void setConfidencePct(
                int v) {
            confidencePct = v; }
    }
}