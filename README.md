# Smart Attendance Tracker

A Java Swing desktop application built with clean Object-Oriented Programming (OOPS) principles to help students track subject-wise attendance, verify eligibility criteria, and plan classes needed to reach their attendance target.

## Features

- **Subject Management**: Add, edit, and delete subjects with optional subject codes, attended classes, and total classes conducted.
- **Quick Attendance Logging**: Mark **+1 Attended** or **+1 Missed** for any selected subject in a single click.
- **Automatic Percentage & Eligibility**: Calculates subject-wise and overall attendance percentages and highlights **Eligible** vs **Shortage** status against a configurable target percentage (default **75%**).
- **Target Planner**:
  - When below target, calculates the exact number of consecutive classes you must attend to reach your target.
  - When meeting target, shows how many upcoming classes you can safely skip while staying at or above the target.
- **Persistent Storage**: Automatically saves and reloads records from `data/attendance_records.csv`.
- **Report Export**: Export a formatted `.txt` attendance summary report at any time.

## Project Structure

```text
src/com/smartattendance/
├── Main.java                             # Application entry point
├── model/
│   ├── Course.java                       # Abstract base class (Inheritance & Abstraction)
│   ├── Subject.java                      # Tracked subject entity (Encapsulation)
│   ├── AttendanceStatus.java             # Eligibility status enum
│   └── AttendanceSummary.java            # Overall statistics container
├── service/
│   ├── AttendancePolicy.java             # Policy interface (Abstraction & Polymorphism)
│   ├── StandardAttendancePolicy.java     # Percentage criteria & recovery calculations
│   └── AttendanceManager.java            # CRUD, duplicate checks, summary & report export
├── storage/
│   ├── DataStorage.java                  # Storage abstraction interface
│   ├── AttendanceData.java               # Loaded dataset container
│   └── CsvDataStorage.java               # Human-readable CSV file persistence
└── ui/
    ├── MainFrame.java                    # Main Swing desktop window
    ├── SubjectFormDialog.java            # Add / Edit subject dialog
    ├── SubjectTableModel.java            # Swing AbstractTableModel adapter
    └── UiUtils.java                      # Shared button styling helpers
test/com/smartattendance/
└── AttendanceTests.java                  # Standalone verification tests
```

## OOPS Concepts Demonstrated

| Concept | Where It Is Used |
| :--- | :--- |
| **Encapsulation** | `Subject` and `Course` keep fields `private` and enforce invariants (such as non-negative counts and `attended <= total`) inside `updateAttendance(...)` and `setCourseName(...)`. |
| **Inheritance** | `Subject extends Course`, inheriting `courseCode`, `courseName`, and `getDisplayName()` while adding attendance tracking behavior. |
| **Abstraction** | `Course` (abstract class with `getCourseSummary()`), `AttendancePolicy` (interface), and `DataStorage` (interface) separate what operations do from how they are implemented. |
| **Polymorphism** | `StandardAttendancePolicy` implements `AttendancePolicy`, `CsvDataStorage` implements `DataStorage`, and `Subject` overrides `getCourseSummary()` and `toString()`. |

## How to Run

### Option 1: Windows Batch Script
Double-click `run.bat`, or run it from Command Prompt / PowerShell:
```bat
run.bat
```

### Option 2: Manual Compile & Run (Any OS with JDK 8+)
```bash
mkdir out
javac -encoding UTF-8 -d out src/com/smartattendance/*.java src/com/smartattendance/*/*.java
java -cp out com.smartattendance.Main
```

## Running the Tests
```bash
mkdir out_test
javac -encoding UTF-8 -d out_test src/com/smartattendance/*.java src/com/smartattendance/*/*.java test/com/smartattendance/AttendanceTests.java
java -cp out_test com.smartattendance.AttendanceTests
```
