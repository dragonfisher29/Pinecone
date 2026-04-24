package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Config {

    private static final String DEFAULT_BACKEND_URL = "http://localhost:8080";
    public static final String BACKEND_URL;

    static {
        Map<String, String> env = loadDotEnv();
        BACKEND_URL = env.getOrDefault("BACKEND_URL", DEFAULT_BACKEND_URL);
    }

    private static Map<String, String> loadDotEnv() {
        Map<String, String> values = new HashMap<>();
        Path envFile = Path.of(".env");
        try (BufferedReader reader = new BufferedReader(new FileReader(envFile.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq < 1) continue;
                String key = line.substring(0, eq).strip();
                String value = line.substring(eq + 1).strip();
                // Strip surrounding quotes
                if (value.length() >= 2 &&
                        ((value.startsWith("\"") && value.endsWith("\"")) ||
                         (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException ignored) {
            // .env not present — use defaults
        }
        return values;
    }
}
