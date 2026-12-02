package com.smartattendance;

import com.smartattendance.service.AttendanceManager;
import com.smartattendance.service.AttendancePolicy;
import com.smartattendance.service.StandardAttendancePolicy;
import com.smartattendance.storage.CsvDataStorage;
import com.smartattendance.storage.DataStorage;
import com.smartattendance.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for Smart Attendance Tracker.
 */
public class Main {
    private static final String DEFAULT_DATA_FILE = "data/attendance_records.csv";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel if system look and feel is unavailable
        }

        SwingUtilities.invokeLater(() -> {
            AttendancePolicy policy = new StandardAttendancePolicy(CsvDataStorage.DEFAULT_TARGET_PERCENTAGE);
            DataStorage storage = new CsvDataStorage(DEFAULT_DATA_FILE);
            AttendanceManager manager = new AttendanceManager(policy, storage);

            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);
        });
    }
}
