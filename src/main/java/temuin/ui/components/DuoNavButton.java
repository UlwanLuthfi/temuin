package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Tombol navigasi sidebar dengan active pill bergaya Duolingo & animasi hover halus. */
public class DuoNavButton extends JButton {
    private final DuoTheme.IconType iconType;
    private boolean active = false;
    private boolean hovered = false;
    private float hoverAnim = 0f;
    private Timer animTimer;

    public DuoNavButton(String text, DuoTheme.IconType iconType) {
        super(text);
        this.iconType = iconType;
        setFont(DuoTheme.bold(13.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setHorizontalAlignment(SwingConstants.LEFT);
        setPreferredSize(new Dimension(210, 44));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        animTimer = new Timer(16, e -> {
            float target = hovered ? 1f : 0f;
            float diff = target - hoverAnim;
            if (Math.abs(diff) < 0.08f) {
                hoverAnim = target;
                animTimer.stop();
            } else {
                hoverAnim += diff * 0.35f;
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true; animTimer.start(); }
            @Override public void mouseExited(MouseEvent e) { hovered = false; animTimer.start(); }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    public boolean isActive() {
        return active;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        DuoTheme.enableAA(g2);

        int w = getWidth();
        int h = getHeight();

        if (active) {
            g2.setColor(DuoTheme.BLUE_SOFT);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14));
            g2.setColor(new Color(0x84D8FF));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14));
        } else if (hoverAnim > 0.01f) {
            g2.setColor(DuoTheme.withAlpha(new Color(0xEDF2F7), Math.round(hoverAnim * 255)));
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14));
        }

        Color fg = active ? DuoTheme.BLUE_TEXT : DuoTheme.TEXT_SEC;
        Color ic = active ? DuoTheme.BLUE : DuoTheme.TEXT_MUTED;

        Graphics2D ig = (Graphics2D) g2.create();
        ig.translate(14, (h - 20) / 2f);
        DuoTheme.drawIcon(ig, iconType, 20, ic);
        ig.dispose();

        g2.setFont(getFont());
        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), 44, (h + fm.getAscent() - fm.getDescent()) / 2);

        g2.dispose();
    }
}
