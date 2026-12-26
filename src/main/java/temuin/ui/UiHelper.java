package temuin.ui;

import temuin.ui.components.DuoDialog;
import temuin.ui.components.DuoInput;
import temuin.ui.components.DuoTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Fungsi bantu untuk pesan, validasi tanggal, dan tabel (terintegrasi DuoDesign). */
public class UiHelper {
    private UiHelper() { }

    public static void info(Component parent, String pesan) {
        DuoDialog.info(parent, pesan);
    }

    public static void error(Component parent, String pesan) {
        DuoDialog.error(parent, pesan);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return DuoDialog.konfirmasi(parent, pesan);
    }

    /** Menerjemahkan SQLException menjadi pesan yang mudah dipahami (tanpa stack trace). */
    public static void errorDb(Component parent, SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String pesan;
        if (state.equals("23503"))       pesan = "Data ini masih dipakai oleh data lain, sehingga tidak bisa diproses.";
        else if (state.equals("23505"))  pesan = "Data tersebut sudah ada. Gunakan nilai yang berbeda.";
        else if (state.startsWith("08")) pesan = "Tidak dapat terhubung ke database.\nPastikan PostgreSQL berjalan dan "
                                               + "pengaturan di KoneksiDB.java sudah benar.";
        else                             pesan = "Terjadi kesalahan pada database. Coba lagi atau hubungi admin.";
        System.err.println("[DB] " + state + " - " + e.getMessage());   // untuk developer, bukan untuk pengguna
        error(parent, pesan);
    }

    public static LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-MM-dd, contoh: 2026-12-22.");
        }
    }

    /** Model tabel yang selnya tidak bisa diedit langsung. */
    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Menambah baris "label + komponen" pada panel ber-GridBagLayout. */
    public static void tambahBaris(JPanel p, int baris, String label, Component c) {
        tambahBarisGrid(p, baris, 0, label, c);
    }

    /** Menambah baris "label + komponen" pada kolom grid tertentu (mendukung form 2-kolom lega). */
    public static void tambahBarisGrid(JPanel p, int baris, int colPair, String label, Component c) {
        GridBagConstraints g = new GridBagConstraints();
        int gx = colPair * 2;
        g.insets = new Insets(5, colPair == 0 ? 4 : 16, 5, 6);
        g.gridy = baris;
        g.anchor = GridBagConstraints.WEST;
        g.gridx = gx;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        p.add(DuoInput.fieldLabel(label), g);

        g.gridx = gx + 1;
        g.insets = new Insets(5, 4, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        p.add(c, g);
    }

    /** Header halaman konsisten dengan badge ikon + judul + subtitle singkat. */
    public static JPanel pageHeader(String title, String subtitle, DuoTheme.IconType icon,
                                    Color accent, Color softBg, JComponent rightSlot) {
        JPanel wrap = new JPanel(new BorderLayout(12, 0));
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JComponent badge = new JComponent() {
            { setPreferredSize(new Dimension(44, 44)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(softBg);
                g2.fillRoundRect(0, 0, 44, 44, 14, 14);
                g2.translate(11, 11);
                DuoTheme.drawIcon(g2, icon, 22, accent);
                g2.dispose();
            }
        };

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(DuoTheme.bold(20f));
        t.setForeground(DuoTheme.TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(DuoTheme.regular(12.5f));
        s.setForeground(DuoTheme.TEXT_SEC);
        texts.add(t);
        texts.add(s);

        left.add(badge);
        left.add(texts);
        wrap.add(left, BorderLayout.WEST);

        if (rightSlot != null) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
            right.setOpaque(false);
            right.add(rightSlot);
            wrap.add(right, BorderLayout.EAST);
        }
        return wrap;
    }
}
