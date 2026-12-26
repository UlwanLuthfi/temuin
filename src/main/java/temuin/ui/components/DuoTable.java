package temuin.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Styling tabel modern ala Duolingo: baris lega, hover highlight halus,
 * badge pill otomatis untuk kolom Jenis/Status, scrollbar ramping, dan empty state ramah.
 */
public final class DuoTable {
    private DuoTable() { }

    public static JComponent wrap(JTable table, String emptyTitle, String emptySub) {
        style(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());

        // Empty state overlay
        JPanel emptyState = createEmptyState(emptyTitle, emptySub);

        JPanel switcher = new JPanel(new CardLayout());
        switcher.setOpaque(false);
        switcher.add(scroll, "TABLE");
        switcher.add(emptyState, "EMPTY");

        CardLayout cl = (CardLayout) switcher.getLayout();
        Runnable sync = () -> cl.show(switcher, table.getModel().getRowCount() == 0 ? "EMPTY" : "TABLE");
        table.getModel().addTableModelListener(e -> SwingUtilities.invokeLater(sync));
        sync.run();

        DuoCard card = new DuoCard(new BorderLayout());
        card.pad(4, 4);
        card.add(switcher, BorderLayout.CENTER);
        return card;
    }

    public static void style(JTable table) {
        table.setFont(DuoTheme.regular(13f));
        table.setForeground(DuoTheme.TEXT);
        table.setBackground(Color.WHITE);
        table.setRowHeight(44);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xEEF2F6));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(DuoTheme.BLUE_SOFT);
        table.setSelectionForeground(DuoTheme.BLUE_TEXT);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Header
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(DuoTheme.TEXT_SEC);
        header.setFont(DuoTheme.bold(11.5f));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, DuoTheme.BORDER));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel lbl = new JLabel(val == null ? "" : val.toString().toUpperCase());
                lbl.setFont(DuoTheme.bold(11f));
                lbl.setForeground(DuoTheme.TEXT_SEC);
                lbl.setBackground(new Color(0xF8FAFC));
                lbl.setOpaque(true);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                String name = val == null ? "" : val.toString();
                if ("ID".equalsIgnoreCase(name) || "Jenis".equalsIgnoreCase(name) || "Status".equalsIgnoreCase(name)) {
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                }
                return lbl;
            }
        });

        // Track hovered row
        final int[] hoveredRow = {-1};
        table.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != hoveredRow[0]) {
                    hoveredRow[0] = r;
                    table.repaint();
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) {
                hoveredRow[0] = -1;
                table.repaint();
            }
        });

        // Smart cell renderer (auto pill badge untuk Jenis / Status)
        TableCellRenderer renderer = (t, val, sel, focus, row, col) -> {
            String colName = t.getColumnName(col);
            String text = val == null ? "-" : val.toString();
            Color rowBg = sel ? DuoTheme.BLUE_SOFT : (row == hoveredRow[0] ? new Color(0xF3F7FB) : Color.WHITE);

            if ("Jenis".equalsIgnoreCase(colName)) {
                boolean isHilang = "HILANG".equalsIgnoreCase(text);
                Color bg = isHilang ? DuoTheme.RED_SOFT : DuoTheme.TEAL_SOFT;
                Color fg = isHilang ? DuoTheme.RED_TEXT : DuoTheme.TEAL_TEXT;
                Color bd = isHilang ? new Color(0xFFB3B3) : new Color(0x8BEAD3);
                return new BadgeCell(text.toUpperCase(), rowBg, bg, fg, bd, null);
            }
            if ("Status".equalsIgnoreCase(colName)) {
                Color bg, fg, bd;
                DuoTheme.IconType ic;
                if ("DISERAHKAN".equalsIgnoreCase(text)) {
                    bg = DuoTheme.GREEN_SOFT; fg = DuoTheme.GREEN_TEXT;
                    bd = new Color(0xA6E977); ic = DuoTheme.IconType.CHECK;
                } else if ("DITEMUKAN".equalsIgnoreCase(text)) {
                    bg = DuoTheme.BLUE_SOFT; fg = DuoTheme.BLUE_TEXT;
                    bd = new Color(0x8AD8FC); ic = DuoTheme.IconType.SPARKLE;
                } else {
                    bg = DuoTheme.ORANGE_SOFT; fg = DuoTheme.ORANGE_TEXT;
                    bd = new Color(0xFFD08A); ic = DuoTheme.IconType.CLOCK;
                }
                return new BadgeCell(text.toUpperCase(), rowBg, bg, fg, bd, ic);
            }

            JLabel lbl = new JLabel(text);
            lbl.setOpaque(true);
            lbl.setBackground(rowBg);
            lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
            if ("ID".equalsIgnoreCase(colName)) {
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(DuoTheme.bold(12f));
                lbl.setForeground(sel ? DuoTheme.BLUE_TEXT : DuoTheme.TEXT_MUTED);
                lbl.setText("#" + text);
            } else if ("Nama Barang".equalsIgnoreCase(colName) || "Barang".equalsIgnoreCase(colName)
                    || "Nama Kategori".equalsIgnoreCase(colName) || "Nama Lokasi".equalsIgnoreCase(colName)) {
                lbl.setFont(DuoTheme.bold(13f));
                lbl.setForeground(sel ? DuoTheme.BLUE_TEXT : DuoTheme.TEXT);
            } else {
                lbl.setFont(DuoTheme.regular(12.5f));
                lbl.setForeground(sel ? DuoTheme.BLUE_TEXT : DuoTheme.TEXT_SEC);
            }
            return lbl;
        };

        table.setDefaultRenderer(Object.class, renderer);
    }

    /** Sel tabel ringan yang menggambar pill badge langsung via Graphics2D (anti blank di CellRendererPane). */
    private static class BadgeCell extends JComponent {
        private final String text;
        private final Color rowBg, badgeBg, fg, borderColor;
        private final DuoTheme.IconType iconType;

        BadgeCell(String text, Color rowBg, Color badgeBg, Color fg, Color borderColor, DuoTheme.IconType iconType) {
            this.text = text;
            this.rowBg = rowBg;
            this.badgeBg = badgeBg;
            this.fg = fg;
            this.borderColor = borderColor;
            this.iconType = iconType;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            DuoTheme.enableAA(g2);
            int w = getWidth(), h = getHeight();

            g2.setColor(rowBg);
            g2.fillRect(0, 0, w, h);

            g2.setFont(DuoTheme.bold(10.5f));
            FontMetrics fm = g2.getFontMetrics();
            int icSize = 11;
            int icW = (iconType != null) ? icSize + 5 : 0;
            int tw = fm.stringWidth(text);
            int pw = Math.min(w - 8, tw + icW + 20);
            int ph = 24;
            int px = (w - pw) / 2;
            int py = (h - ph) / 2;

            g2.setColor(badgeBg);
            g2.fill(new RoundRectangle2D.Float(px, py, pw, ph, ph, ph));
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(new RoundRectangle2D.Float(px + 0.6f, py + 0.6f, pw - 1.2f, ph - 1.2f, ph, ph));

            int sx = px + (pw - (icW + tw)) / 2;
            if (iconType != null) {
                Graphics2D ig = (Graphics2D) g2.create();
                ig.translate(sx, py + (ph - icSize) / 2f);
                DuoTheme.drawIcon(ig, iconType, icSize, fg);
                ig.dispose();
                sx += icSize + 5;
            }
            g2.setColor(fg);
            g2.drawString(text, sx, py + (ph + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    public static void setPreferredColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            if (i == 0 && widths[i] <= 60) {
                table.getColumnModel().getColumn(i).setMaxWidth(68);
            }
        }
    }

    public static void styleScrollBar(JScrollBar sb) {
        sb.setPreferredSize(new Dimension(10, 10));
        sb.setUnitIncrement(18);
        sb.setOpaque(false);
        sb.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                this.thumbColor = new Color(0xCBD5E1);
                this.trackColor = new Color(0xF8FAFC);
            }
            @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !sb.isEnabled()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(isDragging ? DuoTheme.TEXT_MUTED : thumbColor);
                g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8));
                g2.dispose();
            }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                // transparent track
            }
        });
    }

    private static JPanel createEmptyState(String title, String sub) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setBorder(new EmptyBorder(28, 24, 28, 24));

        JComponent iconCircle = new JComponent() {
            { setPreferredSize(new Dimension(64, 64)); setMaximumSize(new Dimension(64, 64)); setAlignmentX(CENTER_ALIGNMENT); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(DuoTheme.BLUE_SOFT);
                g2.fillOval(0, 0, 64, 64);
                g2.translate(18, 18);
                DuoTheme.drawIcon(g2, DuoTheme.IconType.SEARCH, 28, DuoTheme.BLUE);
                g2.dispose();
            }
        };

        JLabel t = new JLabel(title);
        t.setFont(DuoTheme.bold(16f));
        t.setForeground(DuoTheme.TEXT);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel s = new JLabel("<html><div style='text-align:center;color:#64748B;'>" + sub + "</div></html>");
        s.setFont(DuoTheme.regular(13f));
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        s.setHorizontalAlignment(SwingConstants.CENTER);

        box.add(iconCircle);
        box.add(Box.createVerticalStrut(12));
        box.add(t);
        box.add(Box.createVerticalStrut(5));
        box.add(s);
        p.add(box);
        return p;
    }
}
