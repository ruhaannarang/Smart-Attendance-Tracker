package com.smartattendance.model;

/**
 * Abstract base class representing an academic course.
 * Demonstrates Abstraction and Inheritance in Object-Oriented Programming.
 */
public abstract class Course {
    private String courseCode;
    private String courseName;

    /**
     * Creates a new Course with a code and name.
     *
     * @param courseCode optional course code (for example, "CS301")
     * @param courseName required course name (for example, "Object Oriented Programming")
     */
    protected Course(String courseCode, String courseName) {
        setCourseCode(courseCode);
        setCourseName(courseName);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public final void setCourseCode(String courseCode) {
        this.courseCode = (courseCode == null) ? "" : courseCode.trim();
    }

    public String getCourseName() {
        return courseName;
    }

    public final void setCourseName(String courseName) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name cannot be empty.");
        }
        this.courseName = courseName.trim();
    }

    /**
     * Returns a formatted title combining code and name when a code is present.
     */
    public String getDisplayName() {
        if (courseCode.isEmpty()) {
            return courseName;
        }
        return courseCode + " - " + courseName;
    }

    /**
     * Subclasses provide a human-readable summary of the course state.
     */
    public abstract String getCourseSummary();

    @Override
    public String toString() {
        return getDisplayName();
    }
}
