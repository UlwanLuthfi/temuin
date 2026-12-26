package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Progress bar chunky dengan kilap putih atas & animasi fill mulus ala Duolingo. */
public class DuoProgressBar extends JComponent {
    private float targetValue = 0f;   // 0.0 .. 1.0
    private float currentValue = 0f;
    private Color fillColor = DuoTheme.GREEN;
    private Color fillHighlight = new Color(0x88E53F);
    private Color trackColor = new Color(0xE5E9F0);
    private int barHeight = 16;
    private Timer animTimer;

    public DuoProgressBar() {
        this(DuoTheme.GREEN, 16);
    }

    public DuoProgressBar(Color fillColor, int height) {
        this.fillColor = fillColor;
        this.fillHighlight = DuoTheme.blend(fillColor, Color.WHITE, 0.35f);
        this.barHeight = height;
        setOpaque(false);
        setPreferredSize(new Dimension(200, height));
        setMinimumSize(new Dimension(60, height));

        animTimer = new Timer(16, e -> {
            float diff = targetValue - currentValue;
            if (Math.abs(diff) < 0.005f) {
                currentValue = targetValue;
                animTimer.stop();
            } else {
                currentValue += diff * 0.14f;
            }
            repaint();
        });
    }

    public void setProgress(float value) {
        float clamped = Math.max(0f, Math.min(1f, value));
        this.targetValue = clamped;
        if (!animTimer.isRunning()) animTimer.start();
    }

    public void setProgressInstant(float value) {
        float clamped = Math.max(0f, Math.min(1f, value));
        this.targetValue = clamped;
        this.currentValue = clamped;
        repaint();
    }

    public void setFillColor(Color c) {
        this.fillColor = c;
        this.fillHighlight = DuoTheme.blend(c, Color.WHITE, 0.35f);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        DuoTheme.enableAA(g2);

        int w = getWidth();
        int h = getHeight();
        int arc = h;

        // Track
        g2.setColor(trackColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

        // Animated fill
        float fw = w * currentValue;
        if (fw > 4f) {
            fw = Math.max(h, fw);
            fw = Math.min(w, fw);
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, fw, h, arc, arc));

            // Glossy Duolingo highlight pill
            float glossH = Math.max(3f, h * 0.28f);
            float padX = Math.max(4f, h * 0.32f);
            if (fw - padX * 2 > 4f) {
                g2.setColor(DuoTheme.withAlpha(fillHighlight, 210));
                g2.fill(new RoundRectangle2D.Float(padX, h * 0.18f, fw - padX * 2, glossH, glossH, glossH));
            }
        }

        g2.dispose();
    }
}
