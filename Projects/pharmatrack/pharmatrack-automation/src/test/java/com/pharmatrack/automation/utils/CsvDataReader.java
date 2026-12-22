package com.pharmatrack.automation.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class CsvDataReader {

    private CsvDataReader() {
    }

    public static Object[][] readCsv(String resourcePath) {
        List<Object[]> rows = new ArrayList<>();
        try (InputStream is = CsvDataReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("CSV resource not found: " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String header = reader.readLine();
                if (header == null) {
                    return new Object[0][];
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    for (int i = 0; i < parts.length; i++) {
                        parts[i] = parts[i].trim();
                    }
                    rows.add(parts);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error reading CSV file: " + resourcePath, e);
        }
        return rows.toArray(new Object[0][]);
    }
}
