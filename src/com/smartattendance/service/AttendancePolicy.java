package com.smartattendance.service;

import com.smartattendance.model.AttendanceStatus;
import com.smartattendance.model.Subject;

/**
 * Policy interface defining attendance evaluation and prediction rules.
 * Demonstrates Abstraction and Polymorphism in OOPS.
 */
public interface AttendancePolicy {
    int IMPOSSIBLE_TO_REACH = -1;

    double getTargetPercentage();

    void setTargetPercentage(double targetPercentage);

    AttendanceStatus evaluateStatus(Subject subject);

    /**
     * Returns the minimum consecutive classes to attend to reach the target percentage,
     * 0 if already met, or IMPOSSIBLE_TO_REACH (-1) if unattainable (e.g. 100% after missing a class).
     */
    int calculateClassesNeeded(Subject subject);

    /**
     * Returns how many upcoming classes can be missed while remaining at or above target percentage.
     */
    int calculateSafeSkips(Subject subject);

    /**
     * Returns a clear, student-friendly action message for the subject.
     */
    String getRecommendation(Subject subject);
}
