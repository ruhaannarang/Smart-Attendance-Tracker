package com.smartattendance.model;

/**
 * Represents whether a subject meets the required attendance criteria.
 */
public enum AttendanceStatus {
    ELIGIBLE("Eligible"),
    SHORTAGE("Shortage"),
    NO_CLASSES("No Classes");

    private final String label;

    AttendanceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
