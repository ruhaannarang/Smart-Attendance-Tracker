package com.smartattendance.service;

import com.smartattendance.model.AttendanceStatus;
import com.smartattendance.model.AttendanceSummary;
import com.smartattendance.model.Subject;
import com.smartattendance.storage.AttendanceData;
import com.smartattendance.storage.DataStorage;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Coordinates subject management, attendance calculations, and persistent storage.
 * Acts as the central service layer between the UI and data models.
 */
public class AttendanceManager {
    private final List<Subject> subjects;
    private final AttendancePolicy policy;
    private final DataStorage storage;

    public AttendanceManager(AttendancePolicy policy, DataStorage storage) {
        this.subjects = new ArrayList<>();
        this.policy = policy;
        this.storage = storage;
    }

    public void load() throws IOException {
        AttendanceData data = storage.load();
        policy.setTargetPercentage(data.getTargetPercentage());
        subjects.clear();
        subjects.addAll(data.getSubjects());
    }

    public void save() throws IOException {
        storage.save(policy.getTargetPercentage(), subjects);
    }

    public List<Subject> getSubjects() {
        return Collections.unmodifiableList(subjects);
    }

    public Subject getSubject(int index) {
        return subjects.get(index);
    }

    public int getSubjectCount() {
        return subjects.size();
    }

    public AttendancePolicy getPolicy() {
        return policy;
    }

    public double getTargetPercentage() {
        return policy.getTargetPercentage();
    }

    public void setTargetPercentage(double targetPercentage) throws IOException {
        policy.setTargetPercentage(targetPercentage);
        save();
    }

    public String getStorageLocation() {
        return storage.getStorageLocation();
    }

    public void addSubject(String code, String name, int attended, int total) throws IOException {
        Subject candidate = new Subject(code, name, attended, total);
        validateNoDuplicate(candidate.getCourseCode(), candidate.getCourseName(), -1);
        subjects.add(candidate);
        save();
    }

    public void updateSubject(int index, String code, String name, int attended, int total) throws IOException {
        Subject existing = subjects.get(index);
        String cleanCode = (code == null) ? "" : code.trim();
        String cleanName = (name == null) ? "" : name.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Subject name cannot be empty.");
        }
        validateNoDuplicate(cleanCode, cleanName, index);

        // Validate counts before mutating name/code so state stays consistent on error
        existing.updateAttendance(attended, total);
        existing.setCourseCode(cleanCode);
        existing.setCourseName(cleanName);
        save();
    }

    public void deleteSubject(int index) throws IOException {
        subjects.remove(index);
        save();
    }

    public void markAttended(int index) throws IOException {
        subjects.get(index).markAttended();
        save();
    }

    public void markMissed(int index) throws IOException {
        subjects.get(index).markMissed();
        save();
    }

    public void clearAllSubjects() throws IOException {
        subjects.clear();
        save();
    }

    public void loadSampleSubjects() throws IOException {
        subjects.clear();
        subjects.add(new Subject("CS301", "Object Oriented Programming", 22, 26));
        subjects.add(new Subject("CS302", "Data Structures & Algorithms", 18, 25));
        subjects.add(new Subject("MA301", "Discrete Mathematics", 15, 22));
        subjects.add(new Subject("CS304", "Database Management Systems", 20, 22));
        subjects.add(new Subject("HS301", "Professional Communication", 11, 18));
        save();
    }

    public AttendanceSummary getSummary() {
        int eligibleCount = 0;
        int shortageCount = 0;
        int totalAttended = 0;
        int totalConducted = 0;

        for (Subject subject : subjects) {
            totalAttended += subject.getAttendedClasses();
            totalConducted += subject.getTotalClasses();

            AttendanceStatus status = policy.evaluateStatus(subject);
            if (status == AttendanceStatus.ELIGIBLE) {
                eligibleCount++;
            } else if (status == AttendanceStatus.SHORTAGE) {
                shortageCount++;
            }
        }

        double overallPercentage = (totalConducted == 0)
                ? 0.0
                : (totalAttended * 100.0) / totalConducted;

        return new AttendanceSummary(
                subjects.size(),
                eligibleCount,
                shortageCount,
                totalAttended,
                totalConducted,
                overallPercentage
        );
    }

    public void exportTextReport(File file) throws IOException {
        AttendanceSummary summary = getSummary();
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)))) {
            writer.println("============================================================");
            writer.println("               SMART ATTENDANCE TRACKER REPORT              ");
            writer.println("============================================================");
            writer.printf("Target Criteria   : %.1f%%%n", policy.getTargetPercentage());
            writer.printf("Total Subjects    : %d%n", summary.getTotalSubjects());
            writer.printf("Overall Attendance: %d / %d (%.1f%%)%n",
                    summary.getTotalAttended(), summary.getTotalConducted(), summary.getOverallPercentage());
            writer.printf("Eligible / Short  : %d Eligible, %d Shortage%n",
                    summary.getEligibleSubjects(), summary.getShortageSubjects());
            writer.println("------------------------------------------------------------");
            writer.println();

            if (subjects.isEmpty()) {
                writer.println("No subjects recorded yet.");
            } else {
                for (int i = 0; i < subjects.size(); i++) {
                    Subject s = subjects.get(i);
                    writer.printf("%d. %s%n", i + 1, s.getDisplayName());
                    writer.printf("   Attended: %d | Conducted: %d | Percentage: %.1f%% | Status: %s%n",
                            s.getAttendedClasses(), s.getTotalClasses(),
                            s.getAttendancePercentage(), policy.evaluateStatus(s).getLabel());
                    writer.printf("   Advice  : %s%n%n", policy.getRecommendation(s));
                }
            }
        }
    }

    private void validateNoDuplicate(String code, String name, int ignoreIndex) {
        for (int i = 0; i < subjects.size(); i++) {
            if (i == ignoreIndex) {
                continue;
            }
            Subject existing = subjects.get(i);
            if (!code.isEmpty() && existing.getCourseCode().equalsIgnoreCase(code)) {
                throw new IllegalArgumentException("A subject with code '" + code + "' already exists.");
            }
            if (existing.getCourseName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("A subject named '" + name + "' already exists.");
            }
        }
    }
}
