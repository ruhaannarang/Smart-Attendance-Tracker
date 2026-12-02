package com.smartattendance.ui;

import com.smartattendance.model.AttendanceStatus;
import com.smartattendance.model.AttendanceSummary;
import com.smartattendance.model.Subject;
import com.smartattendance.service.AttendanceManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;

/**
 * Main application window for Smart Attendance Tracker.
 */
public class MainFrame extends JFrame {
    private static final Color BG_PAGE = new Color(245, 247, 251);
    private static final Color BG_HEADER = new Color(30, 41, 59);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_LIGHT = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final Color BTN_PRIMARY = new Color(37, 99, 235);
    private static final Color BTN_GREEN = new Color(22, 163, 74);
    private static final Color BTN_AMBER = new Color(217, 119, 6);
    private static final Color BTN_NEUTRAL = new Color(226, 232, 240);
    private static final Color BTN_RED = new Color(220, 38, 38);

    private static final Color ELIGIBLE_BG = new Color(220, 252, 231);
    private static final Color ELIGIBLE_FG = new Color(22, 101, 52);
    private static final Color SHORTAGE_BG = new Color(254, 226, 226);
    private static final Color SHORTAGE_FG = new Color(153, 27, 27);
    private static final Color NEUTRAL_BG = new Color(241, 245, 249);

    private final AttendanceManager manager;
    private final SubjectTableModel tableModel;
    private final JTable subjectTable;

    private final JSpinner targetSpinner;
    private final JLabel totalSubjectsValueLabel = new JLabel("0");
    private final JLabel overallPercentValueLabel = new JLabel("0.0%");
    private final JLabel overallDetailLabel = new JLabel("0 / 0 classes");
    private final JLabel criteriaValueLabel = new JLabel("0 / 0");
    private final JLabel criteriaDetailLabel = new JLabel("No subjects yet");
    private final JLabel targetCardValueLabel = new JLabel("75%");

    private final JButton markAttendedButton;
    private final JButton markMissedButton;
    private final JButton editButton;
    private final JButton deleteButton;

    private final JLabel selectionDetailLabel = new JLabel();
    private final JLabel storageStatusLabel = new JLabel();

    private boolean updatingTargetSpinner = false;

    public MainFrame(AttendanceManager manager) {
        super("Smart Attendance Tracker");
        this.manager = manager;
        this.tableModel = new SubjectTableModel(manager);
        this.subjectTable = new JTable(tableModel);
        this.targetSpinner = new JSpinner(new SpinnerNumberModel(75.0, 1.0, 100.0, 1.0));

        this.markAttendedButton = createButton("+1 Attended", BTN_GREEN, Color.WHITE);
        this.markMissedButton = createButton("+1 Missed", BTN_AMBER, Color.WHITE);
        this.editButton = createButton("Edit", BTN_NEUTRAL, TEXT_DARK);
        this.deleteButton = createButton("Delete", BTN_RED, Color.WHITE);

        loadInitialData();
        initLayout();
        refreshView();
    }

    private void loadInitialData() {
        try {
            manager.load();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load saved attendance records:\n" + ex.getMessage(),
                    "Load Warning",
                    JOptionPane.WARNING_MESSAGE
            );
        }
        updatingTargetSpinner = true;
        targetSpinner.setValue(manager.getTargetPercentage());
        updatingTargetSpinner = false;
    }

    private void initLayout() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setSize(1060, 680);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_PAGE);
        setLayout(new BorderLayout());

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildMainContentPanel(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBlock.setOpaque(false);

        JLabel titleLabel = new JLabel("Smart Attendance Tracker");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Monitor subject attendance, eligibility status & classes needed to reach your goal");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(203, 213, 225));

        titleBlock.add(titleLabel);
        titleBlock.add(subtitleLabel);

        JPanel targetPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        targetPanel.setOpaque(false);

        JLabel targetLabel = new JLabel("Required Target (%):");
        targetLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        targetLabel.setForeground(Color.WHITE);

        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(targetSpinner, "0.#");
        targetSpinner.setEditor(editor);
        targetSpinner.setPreferredSize(new Dimension(74, 30));
        targetSpinner.setFont(new Font("SansSerif", Font.BOLD, 13));
        targetSpinner.addChangeListener(e -> onTargetChanged());

        targetPanel.add(targetLabel);
        targetPanel.add(targetSpinner);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(targetPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildMainContentPanel() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(16, 22, 12, 22));

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(buildSummaryCardsPanel(), BorderLayout.NORTH);
        topSection.add(buildToolbarPanel(), BorderLayout.SOUTH);

        content.add(topSection, BorderLayout.NORTH);
        content.add(buildTablePanel(), BorderLayout.CENTER);
        return content;
    }

    private JPanel buildSummaryCardsPanel() {
        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        cardsRow.setOpaque(false);

        cardsRow.add(createSummaryCard("Total Subjects", totalSubjectsValueLabel, new JLabel("Active courses tracked")));
        cardsRow.add(createSummaryCard("Overall Attendance", overallPercentValueLabel, overallDetailLabel));
        cardsRow.add(createSummaryCard("Criteria Status", criteriaValueLabel, criteriaDetailLabel));
        cardsRow.add(createSummaryCard("Target Criteria", targetCardValueLabel, new JLabel("Minimum required %")));
        return cardsRow;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, JLabel detailLabel) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 4));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        titleLabel.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        valueLabel.setForeground(TEXT_DARK);

        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        detailLabel.setForeground(TEXT_MUTED);

        card.add(titleLabel);
        card.add(valueLabel);
        card.add(detailLabel);
        return card;
    }

    private JPanel buildToolbarPanel() {
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);

        JButton addButton = createButton("+ Add Subject", BTN_PRIMARY, Color.WHITE);
        addButton.addActionListener(e -> onAddSubject());

        markAttendedButton.addActionListener(e -> onMarkAttended());
        markMissedButton.addActionListener(e -> onMarkMissed());
        editButton.addActionListener(e -> onEditSubject());
        deleteButton.addActionListener(e -> onDeleteSubject());

        leftActions.add(addButton);
        leftActions.add(markAttendedButton);
        leftActions.add(markMissedButton);
        leftActions.add(editButton);
        leftActions.add(deleteButton);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        JButton sampleButton = createButton("Load Sample", BTN_NEUTRAL, TEXT_DARK);
        JButton exportButton = createButton("Export Report", BTN_NEUTRAL, TEXT_DARK);

        sampleButton.addActionListener(e -> onLoadSampleData());
        exportButton.addActionListener(e -> onExportReport());

        rightActions.add(sampleButton);
        rightActions.add(exportButton);

        toolbar.add(leftActions, BorderLayout.WEST);
        toolbar.add(rightActions, BorderLayout.EAST);
        return toolbar;
    }

    private JScrollPane buildTablePanel() {
        subjectTable.setRowHeight(34);
        subjectTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subjectTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subjectTable.setShowVerticalLines(false);
        subjectTable.setGridColor(new Color(241, 245, 249));
        subjectTable.setIntercellSpacing(new Dimension(0, 1));
        subjectTable.setFillsViewportHeight(true);

        JTableHeader header = subjectTable.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(new Color(51, 65, 85));
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        configureColumnWidths();
        subjectTable.setDefaultRenderer(Object.class, new AttendanceCellRenderer());
        subjectTable.setDefaultRenderer(Integer.class, new AttendanceCellRenderer());

        subjectTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectionControls();
            }
        });

        subjectTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && subjectTable.getSelectedRow() >= 0) {
                    onEditSubject();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(subjectTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    private void configureColumnWidths() {
        TableColumnModel columns = subjectTable.getColumnModel();
        int[] widths = {78, 210, 78, 86, 98, 92, 108, 260};
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)
        ));

        selectionDetailLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        selectionDetailLabel.setForeground(TEXT_DARK);

        storageStatusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        storageStatusLabel.setForeground(TEXT_MUTED);
        storageStatusLabel.setText("Records file: " + manager.getStorageLocation());

        footer.add(selectionDetailLabel, BorderLayout.CENTER);
        footer.add(storageStatusLabel, BorderLayout.EAST);
        return footer;
    }

    private void onTargetChanged() {
        if (updatingTargetSpinner) {
            return;
        }
        double newTarget = ((Number) targetSpinner.getValue()).doubleValue();
        try {
            manager.setTargetPercentage(newTarget);
            refreshView();
            setStorageStatus("Saved target " + formatPercent(newTarget));
        } catch (IllegalArgumentException | IOException ex) {
            showError("Failed to update target percentage: " + ex.getMessage());
        }
    }

    private void onAddSubject() {
        Subject draft = null;
        while (true) {
            SubjectFormDialog dialog = new SubjectFormDialog(this, "Add New Subject", draft);
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) {
                return;
            }
            try {
                manager.addSubject(
                        dialog.getResultCode(),
                        dialog.getResultName(),
                        dialog.getResultAttended(),
                        dialog.getResultTotal()
                );
                refreshView();
                int newRow = manager.getSubjectCount() - 1;
                if (newRow >= 0) {
                    subjectTable.setRowSelectionInterval(newRow, newRow);
                }
                setStorageStatus("Subject added & saved");
                return;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Duplicate Subject", JOptionPane.WARNING_MESSAGE);
                draft = new Subject(dialog.getResultCode(), dialog.getResultName(),
                        dialog.getResultAttended(), dialog.getResultTotal());
            } catch (IOException ex) {
                showError("Could not save subject: " + ex.getMessage());
                return;
            }
        }
    }

    private void onEditSubject() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        Subject draft = manager.getSubject(selectedRow);
        while (true) {
            SubjectFormDialog dialog = new SubjectFormDialog(this, "Edit Subject", draft);
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) {
                return;
            }
            try {
                manager.updateSubject(
                        selectedRow,
                        dialog.getResultCode(),
                        dialog.getResultName(),
                        dialog.getResultAttended(),
                        dialog.getResultTotal()
                );
                refreshView(selectedRow);
                setStorageStatus("Subject updated & saved");
                return;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Subject", JOptionPane.WARNING_MESSAGE);
                draft = new Subject(dialog.getResultCode(), dialog.getResultName(),
                        dialog.getResultAttended(), dialog.getResultTotal());
            } catch (IOException ex) {
                showError("Could not save changes: " + ex.getMessage());
                return;
            }
        }
    }

    private void onDeleteSubject() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        Subject subject = manager.getSubject(selectedRow);
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete '" + subject.getDisplayName() + "' from your attendance records?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            manager.deleteSubject(selectedRow);
            int nextSelection = Math.min(selectedRow, manager.getSubjectCount() - 1);
            refreshView(nextSelection);
            setStorageStatus("Subject deleted & saved");
        } catch (IOException ex) {
            showError("Could not delete subject: " + ex.getMessage());
        }
    }

    private void onMarkAttended() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        try {
            manager.markAttended(selectedRow);
            refreshView(selectedRow);
            setStorageStatus("Marked +1 attended & saved");
        } catch (IOException ex) {
            showError("Could not save attendance update: " + ex.getMessage());
        }
    }

    private void onMarkMissed() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        try {
            manager.markMissed(selectedRow);
            refreshView(selectedRow);
            setStorageStatus("Marked +1 missed & saved");
        } catch (IOException ex) {
            showError("Could not save attendance update: " + ex.getMessage());
        }
    }

    private void onLoadSampleData() {
        if (manager.getSubjectCount() > 0) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Loading sample subjects will replace your current subject list. Continue?",
                    "Load Sample Subjects",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            manager.loadSampleSubjects();
            refreshView(0);
            setStorageStatus("Sample subjects loaded & saved");
        } catch (IOException ex) {
            showError("Could not load sample subjects: " + ex.getMessage());
        }
    }

    private void onExportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Attendance Report");
        chooser.setSelectedFile(new File("attendance_report.txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }

        try {
            manager.exportTextReport(file);
            setStorageStatus("Report exported to " + file.getName());
            JOptionPane.showMessageDialog(
                    this,
                    "Attendance report exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            showError("Could not export report: " + ex.getMessage());
        }
    }

    private void refreshView() {
        refreshView(subjectTable.getSelectedRow());
    }

    private void refreshView(int rowToSelect) {
        tableModel.refresh();
        updateSummaryCards();

        if (rowToSelect >= 0 && rowToSelect < manager.getSubjectCount()) {
            subjectTable.setRowSelectionInterval(rowToSelect, rowToSelect);
        } else {
            subjectTable.clearSelection();
        }
        updateSelectionControls();
    }

    private void updateSummaryCards() {
        AttendanceSummary summary = manager.getSummary();
        double target = manager.getTargetPercentage();

        totalSubjectsValueLabel.setText(String.valueOf(summary.getTotalSubjects()));
        overallPercentValueLabel.setText(String.format("%.1f%%", summary.getOverallPercentage()));
        overallDetailLabel.setText(summary.getTotalAttended() + " / " + summary.getTotalConducted() + " classes");

        if (summary.getTotalConducted() == 0) {
            overallPercentValueLabel.setForeground(TEXT_DARK);
        } else if (summary.getOverallPercentage() >= target) {
            overallPercentValueLabel.setForeground(ELIGIBLE_FG);
        } else {
            overallPercentValueLabel.setForeground(SHORTAGE_FG);
        }

        criteriaValueLabel.setText(summary.getEligibleSubjects() + " / " + summary.getTotalSubjects() + " Eligible");
        if (summary.getTotalSubjects() == 0) {
            criteriaDetailLabel.setText("Add subjects to view status");
            criteriaValueLabel.setForeground(TEXT_DARK);
        } else if (summary.getShortageSubjects() == 0) {
            criteriaDetailLabel.setText("All active subjects meet criteria");
            criteriaValueLabel.setForeground(ELIGIBLE_FG);
        } else {
            criteriaDetailLabel.setText(summary.getShortageSubjects() + " subject(s) below " + formatPercent(target));
            criteriaValueLabel.setForeground(SHORTAGE_FG);
        }

        targetCardValueLabel.setText(formatPercent(target));
    }

    private void updateSelectionControls() {
        int selectedRow = subjectTable.getSelectedRow();
        boolean hasSelection = selectedRow >= 0 && selectedRow < manager.getSubjectCount();

        markAttendedButton.setEnabled(hasSelection);
        markMissedButton.setEnabled(hasSelection);
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);

        if (!hasSelection) {
            if (manager.getSubjectCount() == 0) {
                selectionDetailLabel.setText("No subjects added yet. Click '+ Add Subject' to get started or 'Load Sample' for demo data.");
            } else {
                selectionDetailLabel.setText("Select any subject row to mark +1 attended/missed, edit counts, or view detailed advice.");
            }
            return;
        }

        Subject s = manager.getSubject(selectedRow);
        String advice = manager.getPolicy().getRecommendation(s);
        selectionDetailLabel.setText(String.format(
                "%s  |  Attended: %d/%d (%.1f%%, Missed: %d)  |  %s",
                s.getDisplayName(),
                s.getAttendedClasses(),
                s.getTotalClasses(),
                s.getAttendancePercentage(),
                s.getMissedClasses(),
                advice
        ));
    }

    private JButton createButton(String text, Color bg, Color fg) {
        return UiUtils.createButton(text, bg, fg, 14);
    }

    private void setStorageStatus(String message) {
        storageStatusLabel.setText(message + " (" + manager.getStorageLocation() + ")");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String formatPercent(double value) {
        if (value == Math.rint(value)) {
            return String.format("%.0f%%", value);
        }
        return String.format("%.1f%%", value);
    }

    /**
     * Custom table renderer providing clean spacing, alignment, and status color coding.
     */
    private class AttendanceCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

            AttendanceStatus status = tableModel.getStatusAt(row);

            if (column == 0 || column == 2 || column == 3 || column == 4 || column == 5 || column == 6) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (isSelected) {
                comp.setBackground(new Color(219, 234, 254));
                comp.setForeground(TEXT_DARK);
            } else {
                comp.setBackground((row % 2 == 0) ? Color.WHITE : new Color(248, 250, 252));
                comp.setForeground(TEXT_DARK);
            }

            setFont(new Font("SansSerif", Font.PLAIN, 13));

            if (column == 5) {
                setFont(new Font("SansSerif", Font.BOLD, 12));
                if (!isSelected) {
                    if (status == AttendanceStatus.ELIGIBLE) {
                        comp.setBackground(ELIGIBLE_BG);
                        comp.setForeground(ELIGIBLE_FG);
                    } else if (status == AttendanceStatus.SHORTAGE) {
                        comp.setBackground(SHORTAGE_BG);
                        comp.setForeground(SHORTAGE_FG);
                    } else {
                        comp.setBackground(NEUTRAL_BG);
                        comp.setForeground(TEXT_MUTED);
                    }
                }
            } else if (column == 4 && !isSelected) {
                setFont(new Font("SansSerif", Font.BOLD, 13));
                if (status == AttendanceStatus.ELIGIBLE) {
                    comp.setForeground(ELIGIBLE_FG);
                } else if (status == AttendanceStatus.SHORTAGE) {
                    comp.setForeground(SHORTAGE_FG);
                } else {
                    comp.setForeground(TEXT_MUTED);
                }
            } else if (column == 6) {
                setFont(new Font("SansSerif", Font.BOLD, 12));
                if (!isSelected && status == AttendanceStatus.SHORTAGE) {
                    comp.setForeground(SHORTAGE_FG);
                }
            }

            return comp;
        }
    }
}
