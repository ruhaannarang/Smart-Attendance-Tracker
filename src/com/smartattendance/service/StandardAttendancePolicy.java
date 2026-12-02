package com.smartattendance.service;

import com.smartattendance.model.AttendanceStatus;
import com.smartattendance.model.Subject;

/**
 * Standard percentage-based attendance policy (default 75%).
 * Calculates eligibility status, required consecutive classes, and safe skips.
 */
public class StandardAttendancePolicy implements AttendancePolicy {
    private double targetPercentage;

    public StandardAttendancePolicy(double targetPercentage) {
        setTargetPercentage(targetPercentage);
    }

    @Override
    public double getTargetPercentage() {
        return targetPercentage;
    }

    @Override
    public final void setTargetPercentage(double targetPercentage) {
        if (targetPercentage < 1.0 || targetPercentage > 100.0) {
            throw new IllegalArgumentException("Target percentage must be between 1% and 100%.");
        }
        this.targetPercentage = targetPercentage;
    }

    @Override
    public AttendanceStatus evaluateStatus(Subject subject) {
        if (subject.getTotalClasses() == 0) {
            return AttendanceStatus.NO_CLASSES;
        }
        return (subject.getAttendancePercentage() >= targetPercentage)
                ? AttendanceStatus.ELIGIBLE
                : AttendanceStatus.SHORTAGE;
    }

    @Override
    public int calculateClassesNeeded(Subject subject) {
        int attended = subject.getAttendedClasses();
        int total = subject.getTotalClasses();

        if (total == 0) {
            return 1;
        }
        if (subject.getAttendancePercentage() >= targetPercentage) {
            return 0;
        }
        if (targetPercentage >= 100.0) {
            return IMPOSSIBLE_TO_REACH;
        }

        double raw = ((targetPercentage * total) - (100.0 * attended)) / (100.0 - targetPercentage);
        int needed = Math.max(1, (int) Math.floor(raw));

        while (needed > 1 && percentageAfterAttending(attended, total, needed - 1) >= targetPercentage) {
            needed--;
        }
        while (percentageAfterAttending(attended, total, needed) < targetPercentage) {
            needed++;
        }
        return needed;
    }

    @Override
    public int calculateSafeSkips(Subject subject) {
        int attended = subject.getAttendedClasses();
        int total = subject.getTotalClasses();

        if (total == 0 || subject.getAttendancePercentage() < targetPercentage) {
            return 0;
        }

        double raw = ((100.0 * attended) / targetPercentage) - total;
        int skips = Math.max(0, (int) Math.floor(raw));

        while (skips > 0 && percentageAfterMissing(attended, total, skips) < targetPercentage) {
            skips--;
        }
        while (percentageAfterMissing(attended, total, skips + 1) >= targetPercentage) {
            skips++;
        }
        return skips;
    }

    @Override
    public String getRecommendation(Subject subject) {
        AttendanceStatus status = evaluateStatus(subject);

        if (status == AttendanceStatus.NO_CLASSES) {
            return "Attend your first class to begin tracking";
        }

        if (status == AttendanceStatus.ELIGIBLE) {
            int skips = calculateSafeSkips(subject);
            if (skips == 0) {
                return "On track — attend next class to stay safe";
            }
            if (skips == 1) {
                return "On track — can skip 1 class";
            }
            return "On track — can skip up to " + skips + " classes";
        }

        int needed = calculateClassesNeeded(subject);
        if (needed == IMPOSSIBLE_TO_REACH) {
            return "Cannot reach 100% (classes already missed)";
        }
        if (needed == 1) {
            return "Attend next 1 class to reach " + formatTarget();
        }
        return "Attend next " + needed + " classes in a row to reach " + formatTarget();
    }

    private double percentageAfterAttending(int attended, int total, int extraAttended) {
        return ((attended + extraAttended) * 100.0) / (total + extraAttended);
    }

    private double percentageAfterMissing(int attended, int total, int extraMissed) {
        return (attended * 100.0) / (total + extraMissed);
    }

    private String formatTarget() {
        if (targetPercentage == Math.rint(targetPercentage)) {
            return String.format("%.0f%%", targetPercentage);
        }
        return String.format("%.1f%%", targetPercentage);
    }
}
