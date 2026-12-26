package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Maskot vektor playful "Temu Buddy" — kaca pembesar ramah bergaya Duolingo. */
public class DuoMascot extends JComponent {
    private final int size;
    private final boolean withBackground;

    public DuoMascot(int size) {
        this(size, true);
    }

    public DuoMascot(int size, boolean withBackground) {
        this.size = size;
        this.withBackground = withBackground;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        DuoTheme.enableAA(g2);

        float s = Math.min(getWidth(), getHeight());
        g2.translate((getWidth() - s) / 2f, (getHeight() - s) / 2f);

        if (withBackground) {
            // Squircle backdrop with tactile bottom lip
            float arc = s * 0.42f;
            g2.setColor(DuoTheme.GREEN_DARK);
            g2.fill(new RoundRectangle2D.Float(0, s * 0.06f, s, s * 0.94f, arc, arc));
            g2.setColor(DuoTheme.GREEN);
            g2.fill(new RoundRectangle2D.Float(0, 0, s, s * 0.92f, arc, arc));

            // Glossy top curve highlight
            g2.setColor(new Color(255, 255, 255, 55));
            g2.fill(new Ellipse2D.Float(s * 0.14f, s * 0.06f, s * 0.72f, s * 0.28f));
        }

        // Magnifier handle
        g2.setStroke(new BasicStroke(s * 0.14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(DuoTheme.YELLOW_DARK);
        g2.draw(new Line2D.Float(s * 0.63f, s * 0.64f, s * 0.80f, s * 0.81f));
        g2.setStroke(new BasicStroke(s * 0.11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(DuoTheme.YELLOW);
        g2.draw(new Line2D.Float(s * 0.62f, s * 0.62f, s * 0.78f, s * 0.78f));

        // Lens outer rim
        float lensD = s * 0.54f;
        float lx = s * 0.17f;
        float ly = s * 0.16f;
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Float(lx - s * 0.04f, ly - s * 0.04f, lensD + s * 0.08f, lensD + s * 0.08f));

        // Lens glass fill
        g2.setColor(new Color(0xDDF7FF));
        g2.fill(new Ellipse2D.Float(lx, ly, lensD, lensD));

        // Cute eyes inside the lens
        float eyeY = ly + lensD * 0.34f;
        float eyeW = lensD * 0.16f;
        float eyeH = lensD * 0.21f;
        g2.setColor(DuoTheme.TEXT);
        g2.fill(new Ellipse2D.Float(lx + lensD * 0.25f, eyeY, eyeW, eyeH));
        g2.fill(new Ellipse2D.Float(lx + lensD * 0.59f, eyeY, eyeW, eyeH));

        // Eye sparkles
        g2.setColor(Color.WHITE);
        float sp = eyeW * 0.42f;
        g2.fill(new Ellipse2D.Float(lx + lensD * 0.27f, eyeY + eyeH * 0.15f, sp, sp));
        g2.fill(new Ellipse2D.Float(lx + lensD * 0.61f, eyeY + eyeH * 0.15f, sp, sp));

        // Cheerful blush cheeks
        g2.setColor(new Color(0xFF8A8A, false));
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g2.fill(new Ellipse2D.Float(lx + lensD * 0.15f, ly + lensD * 0.56f, lensD * 0.15f, lensD * 0.09f));
        g2.fill(new Ellipse2D.Float(lx + lensD * 0.70f, ly + lensD * 0.56f, lensD * 0.15f, lensD * 0.09f));
        g2.setComposite(old);

        // Happy smile
        g2.setColor(DuoTheme.TEXT);
        g2.setStroke(new BasicStroke(Math.max(1.5f, s * 0.038f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Float(lx + lensD * 0.34f, ly + lensD * 0.48f, lensD * 0.32f, lensD * 0.22f, 200, 140, Arc2D.OPEN));

        // Playful sparkle star at top-right
        g2.setColor(DuoTheme.YELLOW);
        g2.fill(DuoTheme.createStar(s * 0.80f, s * 0.20f, s * 0.10f, s * 0.032f, 4));

        g2.dispose();
    }
}
