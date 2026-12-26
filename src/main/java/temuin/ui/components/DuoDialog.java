package temuin.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Modal dialog rounded custom bergaya Duolingo menggantikan JOptionPane standar. */
public final class DuoDialog {
    private DuoDialog() { }

    public static void info(Component parent, String pesan) {
        showAlert(parent, "Berhasil!", pesan, DuoTheme.GREEN, DuoTheme.GREEN_SOFT,
                DuoTheme.IconType.CHECK, DuoButton.Variant.PRIMARY, "OK, Siap!");
    }

    public static void error(Component parent, String pesan) {
        showAlert(parent, "Ups, Perhatian!", pesan, DuoTheme.RED, DuoTheme.RED_SOFT,
                DuoTheme.IconType.WARNING, DuoButton.Variant.DANGER, "Mengerti");
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        final boolean[] result = {false};

        JDialog d = baseDialog(owner, "Konfirmasi");
        DuoCard card = dialogCard();

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(iconCircle(DuoTheme.ORANGE, DuoTheme.ORANGE_SOFT, DuoTheme.IconType.WARNING));
        body.add(Box.createVerticalStrut(12));

        JLabel title = new JLabel("Yakin ingin melanjutkan?");
        title.setFont(DuoTheme.bold(18f));
        title.setForeground(DuoTheme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(6));

        JLabel msg = new JLabel("<html><div style='width:290px;text-align:center;color:#5F6B7A;'>"
                + escapeHtml(pesan) + "</div></html>");
        msg.setFont(DuoTheme.regular(13.5f));
        msg.setAlignmentX(Component.CENTER_ALIGNMENT);
        msg.setHorizontalAlignment(SwingConstants.CENTER);
        body.add(msg);
        body.add(Box.createVerticalStrut(20));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btns.setOpaque(false);
        DuoButton btnBatal = new DuoButton("Batal", DuoButton.Variant.OUTLINE);
        DuoButton btnYa = new DuoButton("Ya, Lanjut", DuoButton.Variant.DANGER);
        btnBatal.addActionListener(e -> { result[0] = false; d.dispose(); });
        btnYa.addActionListener(e -> { result[0] = true; d.dispose(); });
        btns.add(btnBatal);
        btns.add(btnYa);
        body.add(btns);

        card.add(body, BorderLayout.CENTER);
        d.setContentPane(wrapShadow(card));
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
        return result[0];
    }

    public static void detailBarang(Component parent, String jenis, String barang,
                                    String kategori, String lokasi, String tanggal,
                                    String status, String deskripsi, Image foto) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        JDialog d = baseDialog(owner, "Detail Barang");
        DuoCard card = dialogCard();
        card.pad(20, 24);

        JPanel header = new JPanel(new BorderLayout(10, 4));
        header.setOpaque(false);

        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badges.setOpaque(false);
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);
        badges.add(DuoBadge.forJenis(jenis));
        badges.add(DuoBadge.forStatus(status));

        JLabel title = new JLabel(barang);
        title.setFont(DuoTheme.bold(22f));
        title.setForeground(DuoTheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleWrap.add(badges);
        titleWrap.add(Box.createVerticalStrut(6));
        titleWrap.add(title);
        header.add(titleWrap, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(18, 12));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(12, 0, 12, 0));

        JPanel meta = new JPanel(new GridLayout(0, 1, 0, 8));
        meta.setOpaque(false);
        meta.add(metaRow(DuoTheme.IconType.TAG, DuoTheme.PURPLE, "Kategori", kategori));
        meta.add(metaRow(DuoTheme.IconType.PIN, DuoTheme.BLUE, "Lokasi", lokasi));
        meta.add(metaRow(DuoTheme.IconType.CLOCK, DuoTheme.ORANGE, "Tanggal", tanggal));

        JPanel descBox = new JPanel(new BorderLayout(0, 4));
        descBox.setOpaque(true);
        descBox.setBackground(new Color(0xF8FAFC));
        descBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DuoTheme.BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)));
        JLabel dl = new JLabel("Ciri-ciri / Deskripsi");
        dl.setFont(DuoTheme.bold(11.5f));
        dl.setForeground(DuoTheme.TEXT_MUTED);
        JTextArea ta = new JTextArea(deskripsi == null || deskripsi.isBlank() ? "Tidak ada deskripsi tambahan." : deskripsi);
        ta.setEditable(false);
        ta.setOpaque(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(DuoTheme.regular(13f));
        ta.setForeground(DuoTheme.TEXT);
        ta.setColumns(24);
        descBox.add(dl, BorderLayout.NORTH);
        descBox.add(ta, BorderLayout.CENTER);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(meta, BorderLayout.NORTH);
        left.add(descBox, BorderLayout.CENTER);
        center.add(left, BorderLayout.CENTER);

        if (foto != null) {
            JComponent photoComp = new JComponent() {
                { setPreferredSize(new Dimension(240, 210)); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    DuoTheme.enableAA(g2);
                    Shape clip = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.setClip(clip);
                    g2.drawImage(foto, 0, 0, getWidth(), getHeight(), this);
                    g2.setClip(null);
                    g2.setColor(DuoTheme.BORDER);
                    g2.setStroke(new BasicStroke(2f));
                    g2.draw(clip);
                    g2.dispose();
                }
            };
            center.add(photoComp, BorderLayout.EAST);
        }

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        DuoButton btnClose = new DuoButton("Tutup", DuoButton.Variant.PRIMARY);
        btnClose.addActionListener(e -> d.dispose());
        bottom.add(btnClose);

        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        d.setContentPane(wrapShadow(card));
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private static JPanel metaRow(DuoTheme.IconType ic, Color color, String label, String val) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        p.add(new JLabel(DuoTheme.icon(ic, 16, color)));
        JLabel l = new JLabel(label + ": ");
        l.setFont(DuoTheme.bold(12.5f));
        l.setForeground(DuoTheme.TEXT_SEC);
        JLabel v = new JLabel(val == null ? "-" : val);
        v.setFont(DuoTheme.bold(13f));
        v.setForeground(DuoTheme.TEXT);
        p.add(l);
        p.add(v);
        return p;
    }

    private static void showAlert(Component parent, String judul, String pesan,
                                  Color icColor, Color icBg, DuoTheme.IconType icType,
                                  DuoButton.Variant btnVar, String btnText) {
        Window owner = parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        JDialog d = baseDialog(owner, judul);
        DuoCard card = dialogCard();

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(iconCircle(icColor, icBg, icType));
        body.add(Box.createVerticalStrut(12));

        JLabel title = new JLabel(judul);
        title.setFont(DuoTheme.bold(18f));
        title.setForeground(DuoTheme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(6));

        JLabel msg = new JLabel("<html><div style='width:290px;text-align:center;color:#5F6B7A;'>"
                + escapeHtml(pesan) + "</div></html>");
        msg.setFont(DuoTheme.regular(13.5f));
        msg.setAlignmentX(Component.CENTER_ALIGNMENT);
        msg.setHorizontalAlignment(SwingConstants.CENTER);
        body.add(msg);
        body.add(Box.createVerticalStrut(18));

        DuoButton btn = new DuoButton(btnText, btnVar);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> d.dispose());
        body.add(btn);

        d.getRootPane().setDefaultButton(btn);
        card.add(body, BorderLayout.CENTER);
        d.setContentPane(wrapShadow(card));
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private static JDialog baseDialog(Window owner, String title) {
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        d.setBackground(new Color(0, 0, 0, 0));
        return d;
    }

    private static DuoCard dialogCard() {
        DuoCard c = new DuoCard(new BorderLayout(8, 8));
        c.arc(DuoTheme.RADIUS_XL);
        c.lip(5);
        c.pad(22, 26);
        return c;
    }

    private static JPanel wrapShadow(JComponent card) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(10, 10, 14, 10));
        wrap.add(card, BorderLayout.CENTER);
        return wrap;
    }

    private static JComponent iconCircle(Color fg, Color bg, DuoTheme.IconType ic) {
        return new JComponent() {
            {
                setPreferredSize(new Dimension(56, 56));
                setMaximumSize(new Dimension(56, 56));
                setAlignmentX(CENTER_ALIGNMENT);
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(bg);
                g2.fillOval(0, 0, 56, 56);
                g2.translate(15, 15);
                DuoTheme.drawIcon(g2, ic, 26, fg);
                g2.dispose();
            }
        };
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>");
    }
}
