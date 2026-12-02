package com.smartattendance.ui;

import com.smartattendance.model.Subject;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;

/**
 * Modal dialog for adding a new subject or editing an existing subject.
 */
public class SubjectFormDialog extends JDialog {
    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color BORDER_GRAY = new Color(203, 213, 225);
    private static final Color ERROR_RED = new Color(185, 28, 28);

    private final JTextField codeField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField attendedField = new JTextField(18);
    private final JTextField totalField = new JTextField(18);
    private final JLabel errorLabel = new JLabel(" ");

    private boolean confirmed = false;
    private String resultCode = "";
    private String resultName = "";
    private int resultAttended = 0;
    private int resultTotal = 0;

    public SubjectFormDialog(JFrame owner, String title, Subject existingSubject) {
        super(owner, title, true);
        initUI(existingSubject);
    }

    private void initUI(Subject existingSubject) {
        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 6, 22));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formPanel, gbc, 0, "Subject Code (optional):", codeField);
        addRow(formPanel, gbc, 1, "Subject Name *:", nameField);
        addRow(formPanel, gbc, 2, "Classes Attended *:", attendedField);
        addRow(formPanel, gbc, 3, "Total Classes Conducted *:", totalField);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 6, 0, 6);
        errorLabel.setForeground(ERROR_RED);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        formPanel.add(errorLabel, gbc);

        if (existingSubject != null) {
            codeField.setText(existingSubject.getCourseCode());
            nameField.setText(existingSubject.getCourseName());
            attendedField.setText(String.valueOf(existingSubject.getAttendedClasses()));
            totalField.setText(String.valueOf(existingSubject.getTotalClasses()));
        } else {
            attendedField.setText("0");
            totalField.setText("0");
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttonPanel.setBackground(new Color(248, 250, 252));
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton cancelButton = UiUtils.createButton("Cancel", new Color(226, 232, 240), new Color(30, 41, 59), 16);
        JButton saveButton = UiUtils.createButton("Save Subject", PRIMARY_BLUE, Color.WHITE, 16);

        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> onSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setForeground(new Color(51, 65, 85));

        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void onSave() {
        String code = codeField.getText().trim();
        String name = nameField.getText().trim();
        String attendedText = attendedField.getText().trim();
        String totalText = totalField.getText().trim();

        if (name.isEmpty()) {
            errorLabel.setText("Please enter a subject name.");
            nameField.requestFocusInWindow();
            return;
        }

        int attended;
        int total;
        try {
            attended = Integer.parseInt(attendedText);
            total = Integer.parseInt(totalText);
        } catch (NumberFormatException ex) {
            errorLabel.setText("Attended and Total classes must be valid whole numbers.");
            return;
        }

        if (attended < 0 || total < 0) {
            errorLabel.setText("Class counts cannot be negative.");
            return;
        }
        if (attended > total) {
            errorLabel.setText("Attended classes cannot be greater than total classes conducted.");
            return;
        }

        this.resultCode = code;
        this.resultName = name;
        this.resultAttended = attended;
        this.resultTotal = total;
        this.confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getResultCode() {
        return resultCode;
    }

    public String getResultName() {
        return resultName;
    }

    public int getResultAttended() {
        return resultAttended;
    }

    public int getResultTotal() {
        return resultTotal;
    }
}
