package com.smartattendance.storage;

import com.smartattendance.model.Subject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV file implementation of DataStorage.
 * Stores records in a human-readable CSV file (e.g., data/attendance_records.csv).
 */
public class CsvDataStorage implements DataStorage {
    public static final double DEFAULT_TARGET_PERCENTAGE = 75.0;
    private static final String TARGET_PREFIX = "TARGET_PERCENTAGE,";
    private static final String HEADER_LINE = "CODE,NAME,ATTENDED,TOTAL";

    private final File file;

    public CsvDataStorage(String filePath) {
        this.file = new File(filePath);
    }

    public CsvDataStorage(File file) {
        this.file = file;
    }

    @Override
    public void save(double targetPercentage, List<Subject> subjects) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create data directory: " + parent.getAbsolutePath());
        }

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)))) {
            writer.println("# Smart Attendance Tracker Data");
            writer.println(TARGET_PREFIX + targetPercentage);
            writer.println(HEADER_LINE);

            for (Subject subject : subjects) {
                writer.print(escapeCsv(subject.getCourseCode()));
                writer.print(',');
                writer.print(escapeCsv(subject.getCourseName()));
                writer.print(',');
                writer.print(subject.getAttendedClasses());
                writer.print(',');
                writer.println(subject.getTotalClasses());
            }
        }
    }

    @Override
    public AttendanceData load() throws IOException {
        if (!file.exists()) {
            return new AttendanceData(DEFAULT_TARGET_PERCENTAGE, new ArrayList<Subject>());
        }

        double targetPercentage = DEFAULT_TARGET_PERCENTAGE;
        List<Subject> subjects = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.equalsIgnoreCase(HEADER_LINE)) {
                    continue;
                }

                if (trimmed.startsWith(TARGET_PREFIX)) {
                    String valueText = trimmed.substring(TARGET_PREFIX.length()).trim();
                    try {
                        double parsed = Double.parseDouble(valueText);
                        if (parsed >= 1.0 && parsed <= 100.0) {
                            targetPercentage = parsed;
                        }
                    } catch (NumberFormatException ignored) {
                        // Fall back to default target percentage if malformed
                    }
                    continue;
                }

                List<String> fields = parseCsvLine(line);
                if (fields.size() >= 4) {
                    String code = fields.get(0);
                    String name = fields.get(1);
                    try {
                        int attended = Integer.parseInt(fields.get(2).trim());
                        int total = Integer.parseInt(fields.get(3).trim());
                        subjects.add(new Subject(code, name, attended, total));
                    } catch (IllegalArgumentException ignored) {
                        // Skip invalid or corrupted record lines without crashing the app
                    }
                }
            }
        }

        return new AttendanceData(targetPercentage, subjects);
    }

    @Override
    public String getStorageLocation() {
        return file.getPath();
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
