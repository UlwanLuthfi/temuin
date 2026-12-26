package temuin.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Kumpulan input field rounded ala Duolingo dengan focus ring Sky Blue & placeholder halus. */
public final class DuoInput {
    private DuoInput() { }

    // ==================== TEXT FIELD ====================
    public static class DuoTextField extends JTextField {
        private String placeholder = "";
        private DuoTheme.IconType leftIcon = null;
        private boolean focused = false;

        public DuoTextField(int cols) {
            super(cols);
            init();
        }

        public DuoTextField(int cols, String placeholder) {
            super(cols);
            this.placeholder = placeholder;
            init();
        }

        private void init() {
            setOpaque(false);
            setFont(DuoTheme.regular(13.5f));
            setForeground(DuoTheme.TEXT);
            setCaretColor(DuoTheme.BLUE_DARK);
            setBorder(new EmptyBorder(9, 13, 9, 13));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        public DuoTextField placeholder(String p) { this.placeholder = p; repaint(); return this; }
        public DuoTextField icon(DuoTheme.IconType ic) {
            this.leftIcon = ic;
            setBorder(new EmptyBorder(9, 36, 9, 13));
            repaint();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            DuoTheme.enableAA(g2);
            int w = getWidth(), h = getHeight();

            g2.setColor(isEnabled() ? new Color(0xF8FAFC) : DuoTheme.SURFACE_ALT);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));

            if (focused && isEnabled()) {
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));
            }

            if (leftIcon != null) {
                Graphics2D ig = (Graphics2D) g2.create();
                ig.translate(12, (h - 16) / 2f);
                DuoTheme.drawIcon(ig, leftIcon, 16, focused ? DuoTheme.BLUE : DuoTheme.TEXT_MUTED);
                ig.dispose();
            }

            g2.setColor(focused ? DuoTheme.BLUE : DuoTheme.BORDER);
            g2.setStroke(new BasicStroke(focused ? 2.2f : 1.8f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && !placeholder.isEmpty()) {
                Graphics2D pg = (Graphics2D) g.create();
                DuoTheme.enableAA(pg);
                pg.setColor(DuoTheme.TEXT_MUTED);
                pg.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = pg.getFontMetrics();
                pg.drawString(placeholder, in.left, (h + fm.getAscent() - fm.getDescent()) / 2);
                pg.dispose();
            }
        }
    }

    // ==================== PASSWORD FIELD ====================
    public static class DuoPasswordField extends JPasswordField {
        private String placeholder = "";
        private boolean focused = false;
        private boolean showPassword = false;
        private final char defaultEcho;

        public DuoPasswordField(int cols, String placeholder) {
            super(cols);
            this.placeholder = placeholder;
            this.defaultEcho = getEchoChar();
            setOpaque(false);
            setFont(DuoTheme.regular(13.5f));
            setForeground(DuoTheme.TEXT);
            setCaretColor(DuoTheme.BLUE_DARK);
            setBorder(new EmptyBorder(9, 36, 9, 38));

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (e.getX() >= getWidth() - 34) {
                        showPassword = !showPassword;
                        setEchoChar(showPassword ? (char) 0 : defaultEcho);
                        repaint();
                    }
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    setCursor(Cursor.getPredefinedCursor(
                            e.getX() >= getWidth() - 34 ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            DuoTheme.enableAA(g2);
            int w = getWidth(), h = getHeight();

            g2.setColor(focused ? Color.WHITE : new Color(0xF8FAFC));
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));

            // Left lock icon
            Graphics2D lg = (Graphics2D) g2.create();
            lg.translate(12, (h - 16) / 2f);
            DuoTheme.drawIcon(lg, DuoTheme.IconType.LOCK, 16, focused ? DuoTheme.BLUE : DuoTheme.TEXT_MUTED);
            lg.dispose();

            // Right eye toggle icon
            Graphics2D eg = (Graphics2D) g2.create();
            eg.translate(w - 28, (h - 16) / 2f);
            DuoTheme.drawIcon(eg, DuoTheme.IconType.EYE, 16, showPassword ? DuoTheme.BLUE : DuoTheme.TEXT_MUTED);
            if (!showPassword) {
                eg.setColor(DuoTheme.TEXT_MUTED);
                eg.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                eg.drawLine(3, 13, 13, 3);
            }
            eg.dispose();

            g2.setColor(focused ? DuoTheme.BLUE : DuoTheme.BORDER);
            g2.setStroke(new BasicStroke(focused ? 2.2f : 1.8f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));
            g2.dispose();

            super.paintComponent(g);

            if (getPassword().length == 0 && !placeholder.isEmpty()) {
                Graphics2D pg = (Graphics2D) g.create();
                DuoTheme.enableAA(pg);
                pg.setColor(DuoTheme.TEXT_MUTED);
                pg.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = pg.getFontMetrics();
                pg.drawString(placeholder, in.left, (h + fm.getAscent() - fm.getDescent()) / 2);
                pg.dispose();
            }
        }
    }

    // ==================== TEXT AREA WRAPPER ====================
    public static JScrollPane wrapTextArea(JTextArea ta) {
        ta.setFont(DuoTheme.regular(13f));
        ta.setForeground(DuoTheme.TEXT);
        ta.setCaretColor(DuoTheme.BLUE_DARK);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBackground(new Color(0xF8FAFC));
        ta.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane sp = new JScrollPane(ta) {
            private boolean focused = false;
            {
                ta.addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) {
                        focused = true;
                        ta.setBackground(Color.WHITE);
                        repaint();
                    }
                    @Override public void focusLost(FocusEvent e) {
                        focused = false;
                        ta.setBackground(new Color(0xF8FAFC));
                        repaint();
                    }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(focused ? Color.WHITE : new Color(0xF8FAFC));
                g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2,
                        DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(focused ? DuoTheme.BLUE : DuoTheme.BORDER);
                g2.setStroke(new BasicStroke(focused ? 2.2f : 1.8f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2,
                        DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));
                g2.dispose();
            }
        };
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(new EmptyBorder(2, 2, 2, 2));
        return sp;
    }

    // ==================== STYLED COMBOBOX ====================
    public static <T> void styleComboBox(JComboBox<T> cb) {
        cb.setFont(DuoTheme.bold(13f));
        cb.setForeground(DuoTheme.TEXT);
        cb.setBackground(new Color(0xF8FAFC));
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cb.setOpaque(false);
        cb.setBorder(new EmptyBorder(2, 6, 2, 6));

        cb.setUI(new BasicComboBoxUI() {
            private boolean focused = false;

            @Override
            protected void installListeners() {
                super.installListeners();
                cb.addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { focused = true; cb.repaint(); }
                    @Override public void focusLost(FocusEvent e) { focused = false; cb.repaint(); }
                });
            }

            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        DuoTheme.enableAA(g2);
                        g2.setColor(cb.isEnabled() ? DuoTheme.TEXT_SEC : DuoTheme.TEXT_MUTED);
                        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        Path2D p = new Path2D.Float();
                        p.moveTo(cx - 4, cy - 2);
                        p.lineTo(cx, cy + 3);
                        p.lineTo(cx + 4, cy - 2);
                        g2.draw(p);
                        g2.dispose();
                    }
                };
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setOpaque(false);
                return btn;
            }

            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                int w = c.getWidth(), h = c.getHeight();
                g2.setColor(c.isEnabled() ? (focused ? Color.WHITE : new Color(0xF8FAFC)) : DuoTheme.SURFACE_ALT);
                g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));
                g2.setColor(focused ? DuoTheme.BLUE : DuoTheme.BORDER);
                g2.setStroke(new BasicStroke(focused ? 2.2f : 1.8f));
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, DuoTheme.RADIUS_SM, DuoTheme.RADIUS_SM));
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                // Jangan timpa background rounded
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(BorderFactory.createLineBorder(DuoTheme.BORDER, 1, true));
                return popup;
            }
        });

        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(DuoTheme.bold(12.5f));
                lbl.setBorder(new EmptyBorder(7, 10, 7, 10));
                if (index == -1) {
                    lbl.setOpaque(false);
                    lbl.setForeground(cb.isEnabled() ? DuoTheme.TEXT : DuoTheme.TEXT_MUTED);
                } else {
                    lbl.setOpaque(true);
                    lbl.setBackground(isSelected ? DuoTheme.BLUE_SOFT : Color.WHITE);
                    lbl.setForeground(isSelected ? DuoTheme.BLUE_TEXT : DuoTheme.TEXT);
                }
                return lbl;
            }
        });
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(DuoTheme.bold(12.5f));
        l.setForeground(DuoTheme.TEXT_SEC);
        return l;
    }
}
