package com.smartattendance.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Shared Swing styling helpers for consistent UI components across windows and dialogs.
 */
public final class UiUtils {
    public static final Color DISABLED_BG = new Color(226, 232, 240);
    public static final Color DISABLED_FG = new Color(148, 163, 184);

    private UiUtils() {
    }

    /**
     * Creates a flat styled button with consistent enabled/disabled appearance across platforms.
     */
    public static JButton createButton(String text, Color bg, Color fg, int horizontalPadding) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(8, horizontalPadding, 8, horizontalPadding));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addPropertyChangeListener("enabled", evt -> {
            boolean enabled = Boolean.TRUE.equals(evt.getNewValue());
            button.setBackground(enabled ? bg : DISABLED_BG);
            button.setForeground(enabled ? fg : DISABLED_FG);
        });
        return button;
    }
}
