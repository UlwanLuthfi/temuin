package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Container card rounded ala Duolingo dengan border halus, shadow lip 3D, dan opsi hover elevation.
 */
public class DuoCard extends JPanel {
    private Color bgColor = DuoTheme.SURFACE;
    private Color borderColor = DuoTheme.BORDER;
    private Color lipColor = DuoTheme.BORDER_LIP;
    private Color accentTopColor = null;
    private Color hoverBorderColor = DuoTheme.BLUE;
    private int arc = DuoTheme.RADIUS_LG;
    private int lipHeight = 3;
    private boolean hoverable = false;
    private float hoverAnim = 0f;
    private Timer animTimer;

    public DuoCard() {
        this(new BorderLayout(10, 10));
    }

    public DuoCard(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16 + lipHeight, 18));

        animTimer = new Timer(16, e -> {
            float target = isHovered ? 1f : 0f;
            float diff = target - hoverAnim;
            if (Math.abs(diff) < 0.08f) {
                hoverAnim = target;
                animTimer.stop();
            } else {
                hoverAnim += diff * 0.3f;
            }
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (hoverable) { isHovered = true; animTimer.start(); }
            }
            @Override public void mouseExited(MouseEvent e) {
                if (hoverable) {
                    Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), DuoCard.this);
                    if (!contains(p)) { isHovered = false; animTimer.start(); }
                }
            }
        });
    }

    private boolean isHovered = false;

    public DuoCard bg(Color c) { this.bgColor = c; repaint(); return this; }
    public DuoCard borderColors(Color border, Color lip) {
        this.borderColor = border; this.lipColor = lip; repaint(); return this;
    }
    public DuoCard accentTop(Color c) { this.accentTopColor = c; repaint(); return this; }
    public DuoCard arc(int a) { this.arc = a; repaint(); return this; }
    public DuoCard lip(int h) { this.lipHeight = h; repaint(); return this; }
    public DuoCard hoverable(boolean h, Color hoverBorder) {
        this.hoverable = h;
        this.hoverBorderColor = hoverBorder;
        if (h) setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return this;
    }
    public DuoCard pad(int v, int h) {
        setBorder(BorderFactory.createEmptyBorder(v, h, v + lipHeight, h));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        DuoTheme.enableAA(g2);

        int w = getWidth();
        int h = getHeight();
        int lift = hoverable ? Math.round(hoverAnim * 2f) : 0;
        int faceY = 2 - lift;
        int faceH = Math.max(10, h - lipHeight - 2);

        Color curBorder = hoverable ? DuoTheme.blend(borderColor, hoverBorderColor, hoverAnim) : borderColor;
        Color curLip = hoverable ? DuoTheme.blend(lipColor, hoverBorderColor.darker(), hoverAnim * 0.45f) : lipColor;

        // Bottom depth lip
        if (lipHeight > 0) {
            g2.setColor(curLip);
            g2.fill(new RoundRectangle2D.Float(1, faceY + lipHeight, w - 2, faceH, arc, arc));
        }

        // Main surface
        Shape face = new RoundRectangle2D.Float(1, faceY, w - 2, faceH, arc, arc);
        g2.setColor(bgColor);
        g2.fill(face);

        // Optional accent stripe on top
        if (accentTopColor != null) {
            Shape oldClip = g2.getClip();
            g2.setClip(face);
            g2.setColor(accentTopColor);
            g2.fillRect(1, faceY, w - 2, 7);
            g2.setClip(oldClip);
        }

        // Border stroke
        g2.setColor(curBorder);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(1, faceY, w - 2, faceH, arc, arc));

        g2.dispose();
        super.paintComponent(g);
    }
}
