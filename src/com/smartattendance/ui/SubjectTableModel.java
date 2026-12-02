package com.smartattendance.ui;

import com.smartattendance.model.AttendanceStatus;
import com.smartattendance.model.Subject;
import com.smartattendance.service.AttendanceManager;
import com.smartattendance.service.AttendancePolicy;

import javax.swing.table.AbstractTableModel;

/**
 * Table model bridging AttendanceManager subjects with Swing's JTable.
 */
public class SubjectTableModel extends AbstractTableModel {
    private static final String[] COLUMN_NAMES = {
            "Code",
            "Subject Name",
            "Attended",
            "Conducted",
            "Attendance %",
            "Status",
            "Classes Needed",
            "Guidance"
    };

    private final AttendanceManager manager;

    public SubjectTableModel(AttendanceManager manager) {
        this.manager = manager;
    }

    @Override
    public int getRowCount() {
        return manager.getSubjectCount();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_NAMES.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_NAMES[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 2 || columnIndex == 3) {
            return Integer.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Subject subject = manager.getSubject(rowIndex);
        AttendancePolicy policy = manager.getPolicy();

        switch (columnIndex) {
            case 0:
                return subject.getCourseCode().isEmpty() ? "-" : subject.getCourseCode();
            case 1:
                return subject.getCourseName();
            case 2:
                return subject.getAttendedClasses();
            case 3:
                return subject.getTotalClasses();
            case 4:
                if (subject.getTotalClasses() == 0) {
                    return "0.0%";
                }
                return String.format("%.1f%%", subject.getAttendancePercentage());
            case 5:
                return policy.evaluateStatus(subject).getLabel();
            case 6:
                return formatClassesNeeded(policy, subject);
            case 7:
                return policy.getRecommendation(subject);
            default:
                return "";
        }
    }

    public AttendanceStatus getStatusAt(int rowIndex) {
        Subject subject = manager.getSubject(rowIndex);
        return manager.getPolicy().evaluateStatus(subject);
    }

    public void refresh() {
        fireTableDataChanged();
    }

    private String formatClassesNeeded(AttendancePolicy policy, Subject subject) {
        int needed = policy.calculateClassesNeeded(subject);
        if (needed == AttendancePolicy.IMPOSSIBLE_TO_REACH) {
            return "N/A";
        }
        if (needed == 0) {
            return "0 (Met)";
        }
        return "+" + needed;
    }
}
