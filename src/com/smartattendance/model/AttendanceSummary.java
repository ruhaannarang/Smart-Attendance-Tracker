package com.smartattendance.model;

/**
 * Holds aggregated attendance statistics across all tracked subjects.
 */
public class AttendanceSummary {
    private final int totalSubjects;
    private final int eligibleSubjects;
    private final int shortageSubjects;
    private final int totalAttended;
    private final int totalConducted;
    private final double overallPercentage;

    public AttendanceSummary(
            int totalSubjects,
            int eligibleSubjects,
            int shortageSubjects,
            int totalAttended,
            int totalConducted,
            double overallPercentage) {
        this.totalSubjects = totalSubjects;
        this.eligibleSubjects = eligibleSubjects;
        this.shortageSubjects = shortageSubjects;
        this.totalAttended = totalAttended;
        this.totalConducted = totalConducted;
        this.overallPercentage = overallPercentage;
    }

    public int getTotalSubjects() {
        return totalSubjects;
    }

    public int getEligibleSubjects() {
        return eligibleSubjects;
    }

    public int getShortageSubjects() {
        return shortageSubjects;
    }

    public int getTotalAttended() {
        return totalAttended;
    }

    public int getTotalConducted() {
        return totalConducted;
    }

    public double getOverallPercentage() {
        return overallPercentage;
    }
}
