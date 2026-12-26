package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Design system terinspirasi Duolingo untuk Temuin:
 * palet warna cerah & harmonis, tipografi rounded bold, helper anti-aliasing, dan ikon vektor crisp.
 */
public final class DuoTheme {
    private DuoTheme() { }

    // ==================== WARNA UTAMA ====================
    public static final Color GREEN       = new Color(0x58CC02);
    public static final Color GREEN_DARK  = new Color(0x46A302);
    public static final Color GREEN_HOVER = new Color(0x63D80A);
    public static final Color GREEN_SOFT  = new Color(0xEAFADB);
    public static final Color GREEN_TEXT  = new Color(0x2F7B00);

    public static final Color BLUE        = new Color(0x1CB0F6);
    public static final Color BLUE_DARK   = new Color(0x1899D6);
    public static final Color BLUE_HOVER  = new Color(0x3BC0FF);
    public static final Color BLUE_SOFT   = new Color(0xE1F5FE);
    public static final Color BLUE_TEXT   = new Color(0x0E74A6);

    public static final Color YELLOW      = new Color(0xFFC800);
    public static final Color YELLOW_DARK = new Color(0xE0A800);
    public static final Color YELLOW_SOFT = new Color(0xFFF6D6);
    public static final Color YELLOW_TEXT = new Color(0x9A6B00);

    public static final Color ORANGE      = new Color(0xFF9600);
    public static final Color ORANGE_DARK = new Color(0xD97D00);
    public static final Color ORANGE_SOFT = new Color(0xFFF0D9);
    public static final Color ORANGE_TEXT = new Color(0xA95B00);

    public static final Color RED         = new Color(0xFF4B4B);
    public static final Color RED_DARK    = new Color(0xD92B2B);
    public static final Color RED_HOVER   = new Color(0xFF6666);
    public static final Color RED_SOFT    = new Color(0xFFECEC);
    public static final Color RED_TEXT    = new Color(0xB81E1E);

    public static final Color PURPLE      = new Color(0xCE82FF);
    public static final Color PURPLE_DARK = new Color(0xA557DB);
    public static final Color PURPLE_HOVER= new Color(0xDA9EFF);
    public static final Color PURPLE_SOFT = new Color(0xF5EBFF);
    public static final Color PURPLE_TEXT = new Color(0x7B32B3);

    public static final Color TEAL        = new Color(0x00CD9C);
    public static final Color TEAL_DARK   = new Color(0x00A17B);
    public static final Color TEAL_SOFT   = new Color(0xE0FAF3);
    public static final Color TEAL_TEXT   = new Color(0x007A5E);

    // ==================== WARNA NETRAL ====================
    public static final Color BG          = new Color(0xF7F9FC);
    public static final Color SURFACE     = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(0xF0F4F8);
    public static final Color BORDER      = new Color(0xE2E8F0);
    public static final Color BORDER_LIP  = new Color(0xCBD5E1);
    public static final Color TEXT        = new Color(0x2B303A);
    public static final Color TEXT_SEC    = new Color(0x5F6B7A);
    public static final Color TEXT_MUTED  = new Color(0x94A3B8);

    // ==================== RADIUS ====================
    public static final int RADIUS_SM = 10;
    public static final int RADIUS_MD = 14;
    public static final int RADIUS_LG = 18;
    public static final int RADIUS_XL = 24;

    // ==================== TIPOGRAFI ====================
    private static final String DISPLAY_FONT = detectDisplayFont();
    private static final String BODY_FONT    = detectBodyFont();

    private static Set<String> installedFonts() {
        try {
            return new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
            ));
        } catch (Throwable ignored) {
            return Set.of();
        }
    }

    private static String detectDisplayFont() {
        String[] preferensi = {
            "Nunito", "Quicksand", "Fredoka", "Segoe UI Rounded",
            "Arial Rounded MT Bold", "Poppins", "Segoe UI", "SansSerif"
        };
        Set<String> tersedia = installedFonts();
        for (String f : preferensi) {
            if (tersedia.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    private static String detectBodyFont() {
        String[] preferensi = {
            "Nunito", "Quicksand", "Poppins", "Segoe UI", "SansSerif"
        };
        Set<String> tersedia = installedFonts();
        for (String f : preferensi) {
            if (tersedia.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    public static String fontFamily() { return DISPLAY_FONT; }
    public static Font regular(float size) { return new Font(BODY_FONT, Font.PLAIN, Math.round(size)); }
    public static Font bold(float size)    { return new Font(DISPLAY_FONT, Font.BOLD, Math.round(size)); }

    // ==================== RENDERING HELPER ====================
    public static void enableAA(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static Color blend(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = Math.round(a.getRed()   + (b.getRed()   - a.getRed())   * t);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl= Math.round(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t);
        int al= Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t);
        return new Color(r, g, bl, al);
    }

    public static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    // ==================== IKON VEKTOR CRISP ====================
    public enum IconType {
        HOME, CLIPBOARD, LIST, TAG, PIN, HANDSHAKE, LOGOUT, EXIT,
        PLUS, EDIT, TRASH, EYE, SEARCH, REFRESH, CAMERA, CHECK,
        WARNING, FLAME, STAR, TROPHY, SHIELD, PACKAGE, CLOCK, SPARKLE, LOCK
    }

    public static Icon icon(IconType type, int size, Color color) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableAA(g2);
                g2.translate(x, y);
                drawIcon(g2, type, size, color);
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    public static void drawIcon(Graphics2D g2, IconType type, float s, Color color) {
        g2.setColor(color);
        float strokeW = Math.max(1.6f, s / 9.5f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float m = s * 0.14f;
        float w = s - 2 * m;

        switch (type) {
            case HOME -> {
                Path2D roof = new Path2D.Float();
                roof.moveTo(s * 0.12f, s * 0.48f);
                roof.lineTo(s * 0.5f, s * 0.14f);
                roof.lineTo(s * 0.88f, s * 0.48f);
                g2.draw(roof);
                Path2D body = new Path2D.Float();
                body.moveTo(s * 0.22f, s * 0.44f);
                body.lineTo(s * 0.22f, s * 0.84f);
                body.lineTo(s * 0.78f, s * 0.84f);
                body.lineTo(s * 0.78f, s * 0.44f);
                g2.draw(body);
                g2.draw(new RoundRectangle2D.Float(s * 0.42f, s * 0.6f, s * 0.16f, s * 0.24f, 3, 3));
            }
            case CLIPBOARD -> {
                g2.draw(new RoundRectangle2D.Float(s * 0.2f, s * 0.22f, s * 0.6f, s * 0.66f, s * 0.12f, s * 0.12f));
                g2.fill(new RoundRectangle2D.Float(s * 0.36f, s * 0.12f, s * 0.28f, s * 0.16f, s * 0.08f, s * 0.08f));
                g2.draw(new Line2D.Float(s * 0.34f, s * 0.46f, s * 0.66f, s * 0.46f));
                g2.draw(new Line2D.Float(s * 0.34f, s * 0.62f, s * 0.58f, s * 0.62f));
            }
            case LIST -> {
                for (float y : new float[]{0.28f, 0.5f, 0.72f}) {
                    g2.fill(new Ellipse2D.Float(s * 0.16f, s * (y - 0.055f), s * 0.11f, s * 0.11f));
                    g2.draw(new Line2D.Float(s * 0.36f, s * y, s * 0.84f, s * y));
                }
            }
            case TAG -> {
                Path2D p = new Path2D.Float();
                p.moveTo(s * 0.18f, s * 0.2f);
                p.lineTo(s * 0.5f, s * 0.2f);
                p.lineTo(s * 0.84f, s * 0.54f);
                p.lineTo(s * 0.54f, s * 0.84f);
                p.lineTo(s * 0.18f, s * 0.48f);
                p.closePath();
                g2.draw(p);
                g2.fill(new Ellipse2D.Float(s * 0.3f, s * 0.32f, s * 0.1f, s * 0.1f));
            }
            case PIN -> {
                Path2D p = new Path2D.Float();
                p.moveTo(s * 0.5f, s * 0.88f);
                p.curveTo(s * 0.16f, s * 0.56f, s * 0.18f, s * 0.14f, s * 0.5f, s * 0.14f);
                p.curveTo(s * 0.82f, s * 0.14f, s * 0.84f, s * 0.56f, s * 0.5f, s * 0.88f);
                p.closePath();
                g2.draw(p);
                g2.draw(new Ellipse2D.Float(s * 0.38f, s * 0.3f, s * 0.24f, s * 0.24f));
            }
            case HANDSHAKE -> {
                // Friendly check-heart / parcel handover icon
                g2.draw(new RoundRectangle2D.Float(s * 0.14f, s * 0.36f, s * 0.72f, s * 0.48f, s * 0.12f, s * 0.12f));
                g2.draw(new Line2D.Float(s * 0.14f, s * 0.52f, s * 0.86f, s * 0.52f));
                Path2D chk = new Path2D.Float();
                chk.moveTo(s * 0.36f, s * 0.68f);
                chk.lineTo(s * 0.47f, s * 0.76f);
                chk.lineTo(s * 0.65f, s * 0.6f);
                g2.draw(chk);
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.14f, s * 0.5f, s * 0.36f));
                Path2D arrow = new Path2D.Float();
                arrow.moveTo(s * 0.38f, s * 0.26f);
                arrow.lineTo(s * 0.5f, s * 0.14f);
                arrow.lineTo(s * 0.62f, s * 0.26f);
                g2.draw(arrow);
            }
            case LOGOUT -> {
                Path2D door = new Path2D.Float();
                door.moveTo(s * 0.46f, s * 0.18f);
                door.lineTo(s * 0.2f, s * 0.18f);
                door.lineTo(s * 0.2f, s * 0.82f);
                door.lineTo(s * 0.46f, s * 0.82f);
                g2.draw(door);
                g2.draw(new Line2D.Float(s * 0.4f, s * 0.5f, s * 0.84f, s * 0.5f));
                Path2D arr = new Path2D.Float();
                arr.moveTo(s * 0.68f, s * 0.34f);
                arr.lineTo(s * 0.84f, s * 0.5f);
                arr.lineTo(s * 0.68f, s * 0.66f);
                g2.draw(arr);
            }
            case EXIT -> {
                g2.draw(new Ellipse2D.Float(m, m, w, w));
                g2.draw(new Line2D.Float(s * 0.37f, s * 0.37f, s * 0.63f, s * 0.63f));
                g2.draw(new Line2D.Float(s * 0.63f, s * 0.37f, s * 0.37f, s * 0.63f));
            }
            case PLUS -> {
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.2f, s * 0.5f, s * 0.8f));
                g2.draw(new Line2D.Float(s * 0.2f, s * 0.5f, s * 0.8f, s * 0.5f));
            }
            case EDIT -> {
                Path2D p = new Path2D.Float();
                p.moveTo(s * 0.22f, s * 0.78f);
                p.lineTo(s * 0.26f, s * 0.56f);
                p.lineTo(s * 0.68f, s * 0.16f);
                p.lineTo(s * 0.84f, s * 0.32f);
                p.lineTo(s * 0.42f, s * 0.74f);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Float(s * 0.58f, s * 0.26f, s * 0.74f, s * 0.42f));
            }
            case TRASH -> {
                g2.draw(new Line2D.Float(s * 0.2f, s * 0.26f, s * 0.8f, s * 0.26f));
                g2.draw(new RoundRectangle2D.Float(s * 0.38f, s * 0.14f, s * 0.24f, s * 0.12f, 3, 3));
                Path2D bin = new Path2D.Float();
                bin.moveTo(s * 0.26f, s * 0.26f);
                bin.lineTo(s * 0.3f, s * 0.82f);
                bin.lineTo(s * 0.7f, s * 0.82f);
                bin.lineTo(s * 0.74f, s * 0.26f);
                g2.draw(bin);
                g2.draw(new Line2D.Float(s * 0.43f, s * 0.42f, s * 0.43f, s * 0.68f));
                g2.draw(new Line2D.Float(s * 0.57f, s * 0.42f, s * 0.57f, s * 0.68f));
            }
            case EYE -> {
                Path2D p = new Path2D.Float();
                p.moveTo(s * 0.12f, s * 0.5f);
                p.quadTo(s * 0.5f, s * 0.14f, s * 0.88f, s * 0.5f);
                p.quadTo(s * 0.5f, s * 0.86f, s * 0.12f, s * 0.5f);
                g2.draw(p);
                g2.fill(new Ellipse2D.Float(s * 0.39f, s * 0.39f, s * 0.22f, s * 0.22f));
            }
            case SEARCH -> {
                g2.draw(new Ellipse2D.Float(s * 0.16f, s * 0.16f, s * 0.5f, s * 0.5f));
                g2.draw(new Line2D.Float(s * 0.6f, s * 0.6f, s * 0.84f, s * 0.84f));
            }
            case REFRESH -> {
                g2.draw(new Arc2D.Float(m, m, w, w, 40, 290, Arc2D.OPEN));
                Path2D arr = new Path2D.Float();
                arr.moveTo(s * 0.68f, s * 0.16f);
                arr.lineTo(s * 0.82f, s * 0.34f);
                arr.lineTo(s * 0.62f, s * 0.38f);
                g2.draw(arr);
            }
            case CAMERA -> {
                g2.draw(new RoundRectangle2D.Float(s * 0.14f, s * 0.28f, s * 0.72f, s * 0.52f, s * 0.12f, s * 0.12f));
                Path2D top = new Path2D.Float();
                top.moveTo(s * 0.34f, s * 0.28f);
                top.lineTo(s * 0.4f, s * 0.18f);
                top.lineTo(s * 0.6f, s * 0.18f);
                top.lineTo(s * 0.66f, s * 0.28f);
                g2.draw(top);
                g2.draw(new Ellipse2D.Float(s * 0.36f, s * 0.4f, s * 0.28f, s * 0.28f));
            }
            case CHECK -> {
                Path2D p = new Path2D.Float();
                p.moveTo(s * 0.18f, s * 0.52f);
                p.lineTo(s * 0.4f, s * 0.74f);
                p.lineTo(s * 0.82f, s * 0.26f);
                g2.draw(p);
            }
            case WARNING -> {
                Path2D tri = new Path2D.Float();
                tri.moveTo(s * 0.5f, s * 0.14f);
                tri.lineTo(s * 0.88f, s * 0.82f);
                tri.lineTo(s * 0.12f, s * 0.82f);
                tri.closePath();
                g2.draw(tri);
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.4f, s * 0.5f, s * 0.6f));
                g2.fill(new Ellipse2D.Float(s * 0.45f, s * 0.68f, s * 0.1f, s * 0.1f));
            }
            case FLAME -> {
                Path2D p = new Path2D.Float();
                p.moveTo(s * 0.5f, s * 0.1f);
                p.curveTo(s * 0.72f, s * 0.32f, s * 0.86f, s * 0.48f, s * 0.78f, s * 0.7f);
                p.curveTo(s * 0.7f, s * 0.88f, s * 0.3f, s * 0.88f, s * 0.22f, s * 0.7f);
                p.curveTo(s * 0.16f, s * 0.54f, s * 0.26f, s * 0.38f, s * 0.38f, s * 0.28f);
                p.curveTo(s * 0.36f, s * 0.4f, s * 0.42f, s * 0.42f, s * 0.44f, s * 0.38f);
                p.curveTo(s * 0.46f, s * 0.26f, s * 0.5f, s * 0.18f, s * 0.5f, s * 0.1f);
                p.closePath();
                g2.fill(p);
                g2.setColor(YELLOW_SOFT);
                g2.fill(new Ellipse2D.Float(s * 0.4f, s * 0.56f, s * 0.2f, s * 0.24f));
            }
            case STAR -> {
                Path2D star = createStar(s * 0.5f, s * 0.5f, s * 0.4f, s * 0.18f, 5);
                g2.fill(star);
            }
            case TROPHY -> {
                g2.draw(new Arc2D.Float(s * 0.26f, s * 0.16f, s * 0.48f, s * 0.44f, 180, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Float(s * 0.26f, s * 0.16f, s * 0.74f, s * 0.16f));
                g2.draw(new Line2D.Float(s * 0.26f, s * 0.16f, s * 0.26f, s * 0.38f));
                g2.draw(new Line2D.Float(s * 0.74f, s * 0.16f, s * 0.74f, s * 0.38f));
                g2.draw(new Arc2D.Float(s * 0.12f, s * 0.2f, s * 0.16f, s * 0.2f, 90, 180, Arc2D.OPEN));
                g2.draw(new Arc2D.Float(s * 0.72f, s * 0.2f, s * 0.16f, s * 0.2f, -90, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.6f, s * 0.5f, s * 0.8f));
                g2.draw(new Line2D.Float(s * 0.32f, s * 0.82f, s * 0.68f, s * 0.82f));
            }
            case SHIELD -> {
                Path2D p = new Path2D.Float();
                p.moveTo(s * 0.5f, s * 0.12f);
                p.lineTo(s * 0.82f, s * 0.26f);
                p.curveTo(s * 0.82f, s * 0.58f, s * 0.68f, s * 0.76f, s * 0.5f, s * 0.88f);
                p.curveTo(s * 0.32f, s * 0.76f, s * 0.18f, s * 0.58f, s * 0.18f, s * 0.26f);
                p.closePath();
                g2.draw(p);
                Path2D chk = new Path2D.Float();
                chk.moveTo(s * 0.36f, s * 0.5f);
                chk.lineTo(s * 0.46f, s * 0.6f);
                chk.lineTo(s * 0.66f, s * 0.38f);
                g2.draw(chk);
            }
            case PACKAGE -> {
                Path2D box = new Path2D.Float();
                box.moveTo(s * 0.5f, s * 0.14f);
                box.lineTo(s * 0.84f, s * 0.32f);
                box.lineTo(s * 0.84f, s * 0.68f);
                box.lineTo(s * 0.5f, s * 0.86f);
                box.lineTo(s * 0.16f, s * 0.68f);
                box.lineTo(s * 0.16f, s * 0.32f);
                box.closePath();
                g2.draw(box);
                g2.draw(new Line2D.Float(s * 0.16f, s * 0.32f, s * 0.5f, s * 0.5f));
                g2.draw(new Line2D.Float(s * 0.84f, s * 0.32f, s * 0.5f, s * 0.5f));
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.5f, s * 0.5f, s * 0.86f));
            }
            case CLOCK -> {
                g2.draw(new Ellipse2D.Float(m, m, w, w));
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.5f, s * 0.5f, s * 0.28f));
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.5f, s * 0.68f, s * 0.58f));
            }
            case SPARKLE -> {
                Path2D sp = createStar(s * 0.5f, s * 0.5f, s * 0.42f, s * 0.12f, 4);
                g2.fill(sp);
            }
            case LOCK -> {
                g2.draw(new RoundRectangle2D.Float(s * 0.22f, s * 0.44f, s * 0.56f, s * 0.4f, s * 0.1f, s * 0.1f));
                g2.draw(new Arc2D.Float(s * 0.32f, s * 0.16f, s * 0.36f, s * 0.46f, 0, 180, Arc2D.OPEN));
                g2.fill(new Ellipse2D.Float(s * 0.45f, s * 0.58f, s * 0.1f, s * 0.1f));
            }
        }
    }

    public static Path2D createStar(float cx, float cy, float outerR, float innerR, int points) {
        Path2D p = new Path2D.Float();
        double angleStep = Math.PI / points;
        double angle = -Math.PI / 2;
        for (int i = 0; i < points * 2; i++) {
            float r = (i % 2 == 0) ? outerR : innerR;
            float x = (float) (cx + Math.cos(angle) * r);
            float y = (float) (cy + Math.sin(angle) * r);
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
            angle += angleStep;
        }
        p.closePath();
        return p;
    }
}
