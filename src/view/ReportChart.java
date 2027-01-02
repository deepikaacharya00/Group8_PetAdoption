package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import javax.swing.JPanel;

/**
 * Draws how many lost and found reports were sent in each of the last 6 months.
 *
 * @author Kevin Rai
 */
public class ReportChart extends JPanel {

    private static final Color FOUND_COLOR = new Color(48, 107, 66);
    private static final Color LOST_COLOR = new Color(214, 148, 50);
    private static final Color TEXT_COLOR = new Color(20, 20, 20);
    private static final int BAR_WIDTH = 24;

    private int[] found = new int[6];
    private int[] lost = new int[6];

    public ReportChart() {
        setOpaque(false);
    }

    /**
     * Each array has 6 numbers, from the oldest month to this month.
     */
    public void setCounts(int[] found, int[] lost) {
        this.found = found;
        this.lost = lost;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));

        int highest = 1;
        for (int i = 0; i < 6; i++) {
            highest = Math.max(highest, Math.max(found[i], lost[i]));
        }

        int bottom = getHeight() - 22;
        int tallest = bottom - 20;
        int monthWidth = getWidth() / 6;
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM");
        for (int i = 0; i < 6; i++) {
            int middle = i * monthWidth + monthWidth / 2;
            drawBar(g, FOUND_COLOR, middle - BAR_WIDTH - 2, bottom, found[i], tallest * found[i] / highest);
            drawBar(g, LOST_COLOR, middle + 2, bottom, lost[i], tallest * lost[i] / highest);
            g.setColor(TEXT_COLOR);
            drawCentered(g, YearMonth.now().minusMonths(5 - i).format(format), middle, getHeight() - 5);
        }
        g.setColor(TEXT_COLOR);
        g.drawLine(0, bottom, getWidth(), bottom);
        g.dispose();
    }

    private void drawBar(Graphics2D g, Color color, int x, int bottom, int count, int height) {
        if (count == 0) {
            return;
        }
        g.setColor(color);
        g.fillRect(x, bottom - height, BAR_WIDTH, height);
        g.setColor(TEXT_COLOR);
        drawCentered(g, String.valueOf(count), x + BAR_WIDTH / 2, bottom - height - 4);
    }

    private void drawCentered(Graphics2D g, String text, int middle, int y) {
        g.drawString(text, middle - g.getFontMetrics().stringWidth(text) / 2, y);
    }
}
