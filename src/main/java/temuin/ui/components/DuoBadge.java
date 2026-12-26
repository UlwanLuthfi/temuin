package temuin.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Pill badge playful untuk status laporan, jenis barang, peran pengguna, XP, dan streak. */
public class DuoBadge extends JPanel {
    private String text;
    private Color bg;
    private Color fg;
    private Color borderColor;
    private DuoTheme.IconType iconType;
    private int iconSize = 13;
    private float fontSize = 11.5f;

    public DuoBadge(String text, Color bg, Color fg) {
        this(text, bg, fg, null, null);
    }

    public DuoBadge(String text, Color bg, Color fg, Color borderColor, DuoTheme.IconType iconType) {
        this.text = text;
        this.bg = bg;
        this.fg = fg;
        this.borderColor = borderColor;
        this.iconType = iconType;
        setOpaque(false);
    }

    public void setBadge(String text, Color bg, Color fg, Color borderColor, DuoTheme.IconType iconType) {
        this.text = text;
        this.bg = bg;
        this.fg = fg;
        this.borderColor = borderColor;
        this.iconType = iconType;
        revalidate();
        repaint();
    }

    public DuoBadge fontSize(float s) { this.fontSize = s; revalidate(); return this; }
    public DuoBadge iconSize(int s) { this.iconSize = s; revalidate(); return this; }

    public static DuoBadge forJenis(String jenis) {
        if ("HILANG".equalsIgnoreCase(jenis)) {
            return new DuoBadge("HILANG", DuoTheme.RED_SOFT, DuoTheme.RED_TEXT,
                    new Color(0xFFB3B3), null);
        }
        return new DuoBadge("TEMUAN", DuoTheme.TEAL_SOFT, DuoTheme.TEAL_TEXT,
                new Color(0x8BEAD3), null);
    }

    public static DuoBadge forStatus(String status) {
        if ("DISERAHKAN".equalsIgnoreCase(status)) {
            return new DuoBadge("DISERAHKAN", DuoTheme.GREEN_SOFT, DuoTheme.GREEN_TEXT,
                    new Color(0xA6E977), DuoTheme.IconType.CHECK);
        } else if ("DITEMUKAN".equalsIgnoreCase(status)) {
            return new DuoBadge("DITEMUKAN", DuoTheme.BLUE_SOFT, DuoTheme.BLUE_TEXT,
                    new Color(0x8AD8FC), DuoTheme.IconType.SPARKLE);
        }
        return new DuoBadge("DILAPORKAN", DuoTheme.ORANGE_SOFT, DuoTheme.ORANGE_TEXT,
                new Color(0xFFD08A), DuoTheme.IconType.CLOCK);
    }

    public static DuoBadge forRole(String role) {
        if ("PETUGAS".equalsIgnoreCase(role)) {
            return new DuoBadge("PETUGAS", DuoTheme.PURPLE_SOFT, DuoTheme.PURPLE_TEXT,
                    new Color(0xDFB8FF), DuoTheme.IconType.SHIELD);
        }
        return new DuoBadge("MAHASISWA", DuoTheme.BLUE_SOFT, DuoTheme.BLUE_TEXT,
                new Color(0x98DCFC), DuoTheme.IconType.STAR);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(DuoTheme.bold(fontSize));
        int tw = fm.stringWidth(text == null ? "" : text);
        int icW = (iconType != null) ? iconSize + 5 : 0;
        return new Dimension(tw + icW + 20, Math.max(24, fm.getHeight() + 8));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        DuoTheme.enableAA(g2);

        int w = getWidth();
        int h = getHeight();
        float arc = h;

        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.4f));
            g2.draw(new RoundRectangle2D.Float(0.7f, 0.7f, w - 1.4f, h - 1.4f, arc, arc));
        }

        g2.setFont(DuoTheme.bold(fontSize));
        FontMetrics fm = g2.getFontMetrics();
        String label = text == null ? "" : text;
        int tw = fm.stringWidth(label);
        int icW = (iconType != null) ? iconSize + 5 : 0;
        int sx = (w - (icW + tw)) / 2;

        if (iconType != null) {
            Graphics2D ig = (Graphics2D) g2.create();
            ig.translate(sx, (h - iconSize) / 2f);
            DuoTheme.drawIcon(ig, iconType, iconSize, fg);
            ig.dispose();
            sx += iconSize + 5;
        }

        g2.setColor(fg);
        g2.drawString(label, sx, (h + fm.getAscent() - fm.getDescent()) / 2);

        g2.dispose();
    }
}
