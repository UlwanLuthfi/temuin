package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Tombol 3D taktil khas Duolingo dengan bottom lip, animasi hover halus, dan efek tekan (press depth).
 */
public class DuoButton extends JButton {
    public enum Variant {
        PRIMARY, SECONDARY, WARNING, DANGER, PURPLE, TEAL, OUTLINE, GHOST
    }

    private Variant variant;
    private DuoTheme.IconType iconType;
    private int iconSize = 15;
    private int arc = DuoTheme.RADIUS_MD;
    private int lipHeight = 4;
    private boolean hovered = false;
    private boolean pressed = false;
    private float hoverAnim = 0f;
    private Timer animTimer;
    private boolean uppercase = false;

    public DuoButton(String text) {
        this(text, Variant.PRIMARY, null);
    }

    public DuoButton(String text, Variant variant) {
        this(text, variant, null);
    }

    public DuoButton(String text, Variant variant, DuoTheme.IconType iconType) {
        super(text);
        this.variant = variant;
        this.iconType = iconType;
        setFont(DuoTheme.bold(13f));
        setForeground(textColorFor(variant));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(9, 16, 13, 16));

        if (variant == Variant.GHOST) {
            lipHeight = 0;
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        }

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
            @Override public void mouseEntered(MouseEvent e) {
                if (isEnabled()) { hovered = true; animTimer.start(); }
            }
            @Override public void mouseExited(MouseEvent e) {
                hovered = false; pressed = false; animTimer.start();
            }
            @Override public void mousePressed(MouseEvent e) {
                if (isEnabled() && SwingUtilities.isLeftMouseButton(e)) { pressed = true; repaint(); }
            }
            @Override public void mouseReleased(MouseEvent e) {
                pressed = false; repaint();
            }
        });
    }

    public DuoButton uppercase(boolean u) { this.uppercase = u; return this; }
    public DuoButton arc(int a) { this.arc = a; return this; }
    public DuoButton fontSize(float size) { setFont(DuoTheme.bold(size)); return this; }
    public DuoButton padding(int v, int h) {
        setBorder(BorderFactory.createEmptyBorder(v, h, v + lipHeight, h));
        return this;
    }
    public DuoButton setVariant(Variant v) {
        this.variant = v;
        this.lipHeight = (v == Variant.GHOST) ? 0 : 4;
        setForeground(textColorFor(v));
        repaint();
        return this;
    }
    public DuoButton setIconType(DuoTheme.IconType ic) {
        this.iconType = ic;
        repaint();
        return this;
    }

    private Color bgFor(Variant v) {
        return switch (v) {
            case PRIMARY   -> DuoTheme.GREEN;
            case SECONDARY -> DuoTheme.BLUE;
            case WARNING   -> DuoTheme.ORANGE;
            case DANGER    -> DuoTheme.RED;
            case PURPLE    -> DuoTheme.PURPLE;
            case TEAL      -> DuoTheme.TEAL;
            case OUTLINE   -> Color.WHITE;
            case GHOST     -> new Color(0, 0, 0, 0);
        };
    }

    private Color hoverBgFor(Variant v) {
        return switch (v) {
            case PRIMARY   -> DuoTheme.GREEN_HOVER;
            case SECONDARY -> DuoTheme.BLUE_HOVER;
            case WARNING   -> new Color(0xFFA726);
            case DANGER    -> DuoTheme.RED_HOVER;
            case PURPLE    -> DuoTheme.PURPLE_HOVER;
            case TEAL      -> new Color(0x16DDB0);
            case OUTLINE   -> new Color(0xF1F5F9);
            case GHOST     -> new Color(0xEBF1F6);
        };
    }

    private Color lipFor(Variant v) {
        return switch (v) {
            case PRIMARY   -> DuoTheme.GREEN_DARK;
            case SECONDARY -> DuoTheme.BLUE_DARK;
            case WARNING   -> DuoTheme.ORANGE_DARK;
            case DANGER    -> DuoTheme.RED_DARK;
            case PURPLE    -> DuoTheme.PURPLE_DARK;
            case TEAL      -> DuoTheme.TEAL_DARK;
            case OUTLINE   -> DuoTheme.BORDER_LIP;
            case GHOST     -> new Color(0, 0, 0, 0);
        };
    }

    private Color textColorFor(Variant v) {
        return switch (v) {
            case OUTLINE, GHOST -> DuoTheme.TEXT;
            default -> Color.WHITE;
        };
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        String label = uppercase ? getText().toUpperCase() : getText();
        int textW = label.isEmpty() ? 0 : fm.stringWidth(label);
        int icW = (iconType == null) ? 0 : iconSize + (label.isEmpty() ? 0 : 8);
        Insets in = getInsets();
        int w = textW + icW + in.left + in.right;
        int h = Math.max(fm.getHeight(), iconSize) + in.top + in.bottom;
        return new Dimension(Math.max(w, 42), Math.max(h, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        DuoTheme.enableAA(g2);

        int w = getWidth();
        int h = getHeight();
        boolean en = isEnabled();

        int pressShift = (pressed && en && lipHeight > 0) ? (lipHeight - 1) : 0;
        int faceH = h - lipHeight;

        Color baseBg = en ? DuoTheme.blend(bgFor(variant), hoverBgFor(variant), hoverAnim) : DuoTheme.SURFACE_ALT;
        Color lipColor = en ? lipFor(variant) : DuoTheme.BORDER;
        Color fg = en ? textColorFor(variant) : DuoTheme.TEXT_MUTED;

        // Bottom 3D lip
        if (lipHeight > 0 && variant != Variant.GHOST) {
            g2.setColor(lipColor);
            g2.fill(new RoundRectangle2D.Float(0, lipHeight, w, faceH, arc, arc));
        }

        // Main button face
        if (variant != Variant.GHOST || hoverAnim > 0.01f) {
            Color paintBg = (variant == Variant.GHOST)
                    ? DuoTheme.withAlpha(hoverBgFor(variant), Math.round(hoverAnim * 255))
                    : baseBg;
            g2.setColor(paintBg);
            g2.fill(new RoundRectangle2D.Float(0, pressShift, w, faceH, arc, arc));

            // Glossy subtle top highlight on colored buttons
            if (en && variant != Variant.OUTLINE && variant != Variant.GHOST) {
                g2.setColor(new Color(255, 255, 255, 38));
                g2.fill(new RoundRectangle2D.Float(4, pressShift + 2, w - 8, Math.max(4, faceH * 0.34f), arc - 4, arc - 4));
            }
        }

        // Outline border
        if (variant == Variant.OUTLINE) {
            g2.setColor(en ? DuoTheme.blend(DuoTheme.BORDER, DuoTheme.BORDER_LIP, hoverAnim) : DuoTheme.BORDER);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, pressShift + 1, w - 2, faceH - 2, arc, arc));
        }

        // Content: icon + text centered
        String label = uppercase ? getText().toUpperCase() : getText();
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textW = label.isEmpty() ? 0 : fm.stringWidth(label);
        int gap = (iconType != null && !label.isEmpty()) ? 8 : 0;
        int totalW = (iconType != null ? iconSize : 0) + gap + textW;
        int startX = (w - totalW) / 2;
        int centerY = pressShift + faceH / 2;

        if (iconType != null) {
            Graphics2D ig = (Graphics2D) g2.create();
            ig.translate(startX, centerY - iconSize / 2f);
            DuoTheme.drawIcon(ig, iconType, iconSize, fg);
            ig.dispose();
            startX += iconSize + gap;
        }

        if (!label.isEmpty()) {
            g2.setColor(fg);
            int textY = centerY + (fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(label, startX, textY);
        }

        g2.dispose();
    }
}
