package com.smartattendance;

import com.smartattendance.model.AttendanceStatus;
import com.smartattendance.model.AttendanceSummary;
import com.smartattendance.model.Course;
import com.smartattendance.model.Subject;
import com.smartattendance.service.AttendanceManager;
import com.smartattendance.service.AttendancePolicy;
import com.smartattendance.service.StandardAttendancePolicy;
import com.smartattendance.storage.CsvDataStorage;
import com.smartattendance.ui.MainFrame;
import com.smartattendance.ui.SubjectFormDialog;
import com.smartattendance.ui.SubjectTableModel;

import javax.swing.SwingUtilities;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Standalone verification test suite for Smart Attendance Tracker (no external test library required).
 */
public class AttendanceTests {
    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        testSubjectEncapsulationAndValidation();
        testPolicyCalculations();
        testCsvPersistenceAndManagerCrud();
        testSwingUiSmokeCreation();
        System.out.println("ALL " + passed + " TEST CHECKS PASSED.");
    }

    private static void testSubjectEncapsulationAndValidation() {
        Course course = new Subject("CS301", "Object Oriented Programming", 15, 20);
        Subject subject = (Subject) course;

        checkEqual("CS301 - Object Oriented Programming", subject.getDisplayName(), "Display name");
        checkClose(75.0, subject.getAttendancePercentage(), "Percentage 15/20");
        checkEqual(5, subject.getMissedClasses(), "Missed classes");

        subject.markAttended();
        checkEqual(16, subject.getAttendedClasses(), "After markAttended attended");
        checkEqual(21, subject.getTotalClasses(), "After markAttended total");

        subject.markMissed();
        checkEqual(16, subject.getAttendedClasses(), "After markMissed attended");
        checkEqual(22, subject.getTotalClasses(), "After markMissed total");

        Subject noCode = new Subject("", "Discrete Math", 0, 0);
        checkEqual("Discrete Math", noCode.getDisplayName(), "Display name without code");
        checkClose(0.0, noCode.getAttendancePercentage(), "Percentage 0/0");

        expectThrows(IllegalArgumentException.class, () -> new Subject("C1", "   ", 0, 0), "Empty name");
        expectThrows(IllegalArgumentException.class, () -> new Subject("C1", "Java", -1, 5), "Negative attended");
        expectThrows(IllegalArgumentException.class, () -> new Subject("C1", "Java", 6, 5), "Attended > total");
    }

    private static void testPolicyCalculations() {
        StandardAttendancePolicy policy = new StandardAttendancePolicy(75.0);

        Subject empty = new Subject("CS100", "Empty", 0, 0);
        checkEqual(AttendanceStatus.NO_CLASSES, policy.evaluateStatus(empty), "0/0 status");
        checkEqual(1, policy.calculateClassesNeeded(empty), "0/0 classes needed");
        checkEqual(0, policy.calculateSafeSkips(empty), "0/0 safe skips");

        Subject half = new Subject("CS101", "Half", 10, 20);
        checkEqual(AttendanceStatus.SHORTAGE, policy.evaluateStatus(half), "10/20 status");
        checkEqual(20, policy.calculateClassesNeeded(half), "10/20 -> 30/40 (75%)");
        checkEqual(0, policy.calculateSafeSkips(half), "10/20 safe skips");

        Subject seventy = new Subject("CS102", "Seventy", 14, 20);
        checkEqual(4, policy.calculateClassesNeeded(seventy), "14/20 -> 18/24 (75%)");

        Subject exact = new Subject("CS103", "Exact", 15, 20);
        checkEqual(AttendanceStatus.ELIGIBLE, policy.evaluateStatus(exact), "15/20 status");
        checkEqual(0, policy.calculateClassesNeeded(exact), "15/20 classes needed");
        checkEqual(0, policy.calculateSafeSkips(exact), "15/20 safe skips");

        Subject eighty = new Subject("CS104", "Eighty", 16, 20);
        checkEqual(0, policy.calculateClassesNeeded(eighty), "16/20 classes needed");
        checkEqual(1, policy.calculateSafeSkips(eighty), "16/20 -> can skip 1 (16/21 = 76.2%)");

        Subject ninety = new Subject("CS105", "Ninety", 18, 20);
        checkEqual(4, policy.calculateSafeSkips(ninety), "18/20 -> can skip 4 (18/24 = 75%)");

        policy.setTargetPercentage(70.0);
        Subject oneOfTwo = new Subject("CS106", "OneOfTwo", 1, 2);
        checkEqual(2, policy.calculateClassesNeeded(oneOfTwo), "1/2 for 70% -> 3/4 (75%)");

        policy.setTargetPercentage(100.0);
        checkEqual(AttendancePolicy.IMPOSSIBLE_TO_REACH, policy.calculateClassesNeeded(ninety), "100% unreachable");

        expectThrows(IllegalArgumentException.class, () -> policy.setTargetPercentage(0.0), "Target < 1");
        expectThrows(IllegalArgumentException.class, () -> policy.setTargetPercentage(105.0), "Target > 100");
    }

    private static void testCsvPersistenceAndManagerCrud() throws Exception {
        Path tempDir = Files.createTempDirectory("smart_attendance_test");
        File csvFile = tempDir.resolve("records.csv").toFile();
        File reportFile = tempDir.resolve("report.txt").toFile();

        try {
            AttendanceManager manager = new AttendanceManager(
                    new StandardAttendancePolicy(75.0),
                    new CsvDataStorage(csvFile)
            );
            manager.load();
            checkEqual(0, manager.getSubjectCount(), "Initial empty count");

            manager.setTargetPercentage(80.0);
            manager.addSubject("CS301", "Data Structures, \"Lab\"", 18, 20);
            manager.addSubject("MA301", "Linear Algebra", 12, 20);

            expectThrows(IllegalArgumentException.class,
                    () -> manager.addSubject("CS301", "Other Name", 1, 2),
                    "Duplicate code rejected");
            expectThrows(IllegalArgumentException.class,
                    () -> manager.addSubject("CS999", "linear algebra", 1, 2),
                    "Duplicate name rejected");

            manager.markMissed(0);
            manager.markAttended(1);
            manager.updateSubject(1, "MA302", "Linear Algebra II", 13, 21);

            AttendanceManager reloaded = new AttendanceManager(
                    new StandardAttendancePolicy(75.0),
                    new CsvDataStorage(csvFile)
            );
            reloaded.load();

            checkClose(80.0, reloaded.getTargetPercentage(), "Persisted target percentage");
            checkEqual(2, reloaded.getSubjectCount(), "Persisted subject count");
            checkEqual("Data Structures, \"Lab\"", reloaded.getSubject(0).getCourseName(), "CSV escaping round-trip");
            checkEqual(18, reloaded.getSubject(0).getAttendedClasses(), "Persisted attended 0");
            checkEqual(21, reloaded.getSubject(0).getTotalClasses(), "Persisted total 0");
            checkEqual("MA302", reloaded.getSubject(1).getCourseCode(), "Updated code");
            checkEqual(13, reloaded.getSubject(1).getAttendedClasses(), "Updated attended 1");

            AttendanceSummary summary = reloaded.getSummary();
            checkEqual(2, summary.getTotalSubjects(), "Summary total subjects");
            checkEqual(1, summary.getEligibleSubjects(), "Summary eligible subjects");
            checkEqual(1, summary.getShortageSubjects(), "Summary shortage subjects");
            checkEqual(31, summary.getTotalAttended(), "Summary total attended");
            checkEqual(42, summary.getTotalConducted(), "Summary total conducted");

            reloaded.exportTextReport(reportFile);
            String reportContent = new String(Files.readAllBytes(reportFile.toPath()), StandardCharsets.UTF_8);
            checkTrue(reportContent.contains("SMART ATTENDANCE TRACKER REPORT"), "Report header present");
            checkTrue(reportContent.contains("Data Structures, \"Lab\""), "Report subject present");

            reloaded.deleteSubject(0);
            checkEqual(1, reloaded.getSubjectCount(), "Count after delete");
        } finally {
            Files.deleteIfExists(csvFile.toPath());
            Files.deleteIfExists(reportFile.toPath());
            Files.deleteIfExists(tempDir);
        }
    }

    private static void testSwingUiSmokeCreation() throws Exception {
        Path tempDir = Files.createTempDirectory("smart_attendance_ui_test");
        File csvFile = tempDir.resolve("ui_records.csv").toFile();
        try {
            SwingUtilities.invokeAndWait(() -> {
                AttendanceManager manager = new AttendanceManager(
                        new StandardAttendancePolicy(75.0),
                        new CsvDataStorage(csvFile)
                );
                try {
                    manager.loadSampleSubjects();
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }

                MainFrame frame = new MainFrame(manager);
                checkEqual("Smart Attendance Tracker", frame.getTitle(), "Frame title");

                SubjectTableModel tableModel = new SubjectTableModel(manager);
                checkEqual(5, tableModel.getRowCount(), "Table row count with sample data");
                checkEqual("CS301", tableModel.getValueAt(0, 0), "Table col 0 code");
                checkEqual("Eligible", tableModel.getValueAt(0, 5), "Table col 5 status");
                checkEqual("0 (Met)", tableModel.getValueAt(0, 6), "Table col 6 classes needed");
                checkEqual("Shortage", tableModel.getValueAt(1, 5), "Table row 1 shortage");
                checkEqual("+3", tableModel.getValueAt(1, 6), "Table row 1 classes needed");

                SubjectFormDialog dialog = new SubjectFormDialog(frame, "Edit Test", manager.getSubject(0));
                checkEqual(false, dialog.isConfirmed(), "Dialog not confirmed initially");
                dialog.dispose();

                frame.dispose();
            });
        } finally {
            Files.deleteIfExists(csvFile.toPath());
            Files.deleteIfExists(tempDir);
        }
    }

    private static void checkEqual(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " -> expected: " + expected + ", actual: " + actual);
        }
        passed++;
    }

    private static void checkClose(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 1e-6) {
            throw new AssertionError(message + " -> expected: " + expected + ", actual: " + actual);
        }
        passed++;
    }

    private static void checkTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void expectThrows(Class<? extends Throwable> type, ThrowingRunnable action, String message) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (type.isInstance(ex)) {
                passed++;
                return;
            }
            throw new AssertionError(message + " -> wrong exception type: " + ex.getClass().getName(), ex);
        }
        throw new AssertionError(message + " -> expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
