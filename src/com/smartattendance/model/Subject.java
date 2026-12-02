package com.smartattendance.model;

/**
 * Represents a subject whose attendance is tracked by the student.
 * Demonstrates Encapsulation (private fields with validation) and Inheritance (extends Course).
 */
public class Subject extends Course {
    private int attendedClasses;
    private int totalClasses;

    /**
     * Creates a Subject with initial attendance counts.
     *
     * @param courseCode      optional subject code (e.g., "CS301")
     * @param courseName      required subject name (e.g., "OOP with Java")
     * @param attendedClasses classes attended so far (>= 0)
     * @param totalClasses    total classes conducted so far (>= attendedClasses)
     */
    public Subject(String courseCode, String courseName, int attendedClasses, int totalClasses) {
        super(courseCode, courseName);
        updateAttendance(attendedClasses, totalClasses);
    }

    public int getAttendedClasses() {
        return attendedClasses;
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getMissedClasses() {
        return totalClasses - attendedClasses;
    }

    /**
     * Updates both attended and total classes while enforcing valid invariants.
     */
    public final void updateAttendance(int attendedClasses, int totalClasses) {
        if (attendedClasses < 0 || totalClasses < 0) {
            throw new IllegalArgumentException("Class counts cannot be negative.");
        }
        if (attendedClasses > totalClasses) {
            throw new IllegalArgumentException("Attended classes cannot exceed total classes conducted.");
        }
        this.attendedClasses = attendedClasses;
        this.totalClasses = totalClasses;
    }

    /**
     * Records one attended class (increments both attended and total counts).
     */
    public void markAttended() {
        this.attendedClasses++;
        this.totalClasses++;
    }

    /**
     * Records one missed class (increments only total classes conducted).
     */
    public void markMissed() {
        this.totalClasses++;
    }

    /**
     * Calculates the current attendance percentage (0.0 if no classes have been conducted).
     */
    public double getAttendancePercentage() {
        if (totalClasses == 0) {
            return 0.0;
        }
        return (attendedClasses * 100.0) / totalClasses;
    }

    @Override
    public String getCourseSummary() {
        return String.format("%s: %d/%d classes (%.1f%%)",
                getDisplayName(), attendedClasses, totalClasses, getAttendancePercentage());
    }
}
