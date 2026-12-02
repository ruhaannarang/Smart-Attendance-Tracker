package com.smartattendance.storage;

import com.smartattendance.model.Subject;

import java.io.IOException;
import java.util.List;

/**
 * Abstraction for persisting and loading attendance records.
 * Allows swapping CSV file storage with a database or JSON storage later without changing UI code.
 */
public interface DataStorage {

    /**
     * Saves the target percentage and all subjects to persistent storage.
     */
    void save(double targetPercentage, List<Subject> subjects) throws IOException;

    /**
     * Loads saved attendance records from persistent storage.
     */
    AttendanceData load() throws IOException;

    /**
     * Returns a human-readable description or path of the storage location.
     */
    String getStorageLocation();
}
