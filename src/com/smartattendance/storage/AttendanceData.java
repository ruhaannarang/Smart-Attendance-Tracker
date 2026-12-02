package com.smartattendance.storage;

import com.smartattendance.model.Subject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Container object returned when loading saved attendance records from storage.
 */
public class AttendanceData {
    private final double targetPercentage;
    private final List<Subject> subjects;

    public AttendanceData(double targetPercentage, List<Subject> subjects) {
        this.targetPercentage = targetPercentage;
        this.subjects = new ArrayList<>(subjects);
    }

    public double getTargetPercentage() {
        return targetPercentage;
    }

    public List<Subject> getSubjects() {
        return Collections.unmodifiableList(subjects);
    }
}
