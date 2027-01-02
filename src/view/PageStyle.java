/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 *
 * @author Kevin Rai
 */
/**
 * Colors and fonts shared by the PawConnect pages, so they all match.
 */
final class PageStyle {

    private static final Color PAGE_BACKGROUND = new Color(240, 248, 240);
    private static final Color TEXT = new Color(20, 20, 20);
    private static final Color SELECTION = new Color(204, 233, 211);
    private static final Color GREEN = new Color(48, 107, 66);
    private static final Color DARK_GREEN = new Color(32, 83, 48);

    private PageStyle() {
    }

    /**
     * Green button for the main action on a page.
     */
    static void mainButton(JButton button) {
        styleButton(button, Color.WHITE, GREEN);
    }

    /**
     * Outlined button for the other actions.
     */
    static void outlineButton(JButton button) {
        styleButton(button, DARK_GREEN, PAGE_BACKGROUND);
    }

    private static void styleButton(JButton button, Color text, Color background) {
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setForeground(text);
        button.setBackground(background);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(DARK_GREEN));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    static void table(JTable table) {
        table.setBackground(PAGE_BACKGROUND);
        table.setForeground(TEXT);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setGridColor(new Color(203, 214, 205));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setBackground(SELECTION);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
    }
}
