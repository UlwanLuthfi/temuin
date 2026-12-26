package temuin.ui;

import temuin.dao.LaporanDao;
import temuin.dao.LaporanDaoImpl;
import temuin.model.Laporan;
import temuin.model.Pengguna;
import temuin.ui.components.*;
import temuin.util.Sesi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Dashboard utama yang bersih, modern, informatif, dan fokus penuh pada fungsionalitas. */
public class DashboardPanel extends HalamanPanel {
    private final LaporanDao laporanDao = new LaporanDaoImpl();

    private final JLabel lblSapa = new JLabel();
    private final JLabel lblHak = new JLabel();
    private final DuoBadge roleBadge = DuoBadge.forRole("MAHASISWA");

    private final DuoStatCard cardTotal = new DuoStatCard("Total Laporan", "Semua laporan masuk",
            DuoTheme.IconType.CLIPBOARD, DuoTheme.BLUE, DuoTheme.BLUE_SOFT, () -> navigateTo("LaporanLengkap"));
    private final DuoStatCard cardHilang = new DuoStatCard("Barang Hilang", "Masih perlu dicari",
            DuoTheme.IconType.SEARCH, DuoTheme.RED, DuoTheme.RED_SOFT, () -> navigateTo("LaporanLengkap"));
    private final DuoStatCard cardTemuan = new DuoStatCard("Barang Temuan", "Siap dikembalikan",
            DuoTheme.IconType.SPARKLE, DuoTheme.TEAL, DuoTheme.TEAL_SOFT, () -> navigateTo("LaporanLengkap"));
    private final DuoStatCard cardDiserahkan = new DuoStatCard("Diserahkan", "Sudah kembali",
            DuoTheme.IconType.CHECK, DuoTheme.GREEN, DuoTheme.GREEN_SOFT, () -> navigateTo("LaporanLengkap"));

    // Status Breakdown Bars
    private final DuoProgressBar barDilaporkan = new DuoProgressBar(DuoTheme.ORANGE, 12);
    private final DuoProgressBar barDitemukan = new DuoProgressBar(DuoTheme.BLUE, 12);
    private final DuoProgressBar barDiserahkan = new DuoProgressBar(DuoTheme.GREEN, 12);
    private final JLabel lblDilaporkan = new JLabel("0");
    private final JLabel lblDitemukan = new JLabel("0");
    private final JLabel lblDiserahkan = new JLabel("0");

    // Recent Reports Feed
    private final JPanel recentList = new JPanel();

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(DuoTheme.BG);
        content.setBorder(new EmptyBorder(18, 22, 24, 22));

        content.add(buildHeroBanner());
        content.add(Box.createVerticalStrut(16));

        // 4 KPI Cards Row
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 152));
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.add(cardTotal);
        kpiGrid.add(cardHilang);
        kpiGrid.add(cardTemuan);
        kpiGrid.add(cardDiserahkan);
        content.add(kpiGrid);
        content.add(Box.createVerticalStrut(16));

        // Bottom Row: Laporan Terbaru + Ringkasan Status & Aksi Cepat
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomRow.setOpaque(false);
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomRow.add(buildRecentCard());
        bottomRow.add(buildStatusCard());
        content.add(bottomRow);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(DuoTheme.BG);
        DuoTable.styleScrollBar(scroll.getVerticalScrollBar());
        DuoTable.styleScrollBar(scroll.getHorizontalScrollBar());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHeroBanner() {
        JPanel hero = new JPanel(new BorderLayout(16, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                int w = getWidth(), h = getHeight();
                g2.setColor(DuoTheme.GREEN_DARK);
                g2.fill(new RoundRectangle2D.Float(0, 5, w, h - 5, 22, 22));
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x63DB0A), w, h, DuoTheme.GREEN);
                g2.setPaint(gp);
                Shape face = new RoundRectangle2D.Float(0, 0, w, h - 5, 22, 22);
                g2.fill(face);
                g2.setClip(face);
                g2.setColor(new Color(255, 255, 255, 28));
                g2.fill(new Ellipse2D.Float(w - 190, -50, 210, 210));
                g2.fill(new Ellipse2D.Float(w - 80, h - 75, 130, 130));
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(new EmptyBorder(18, 22, 23, 22));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        left.setOpaque(false);
        left.add(new DuoMascot(64, false));

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));

        JPanel topLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topLine.setOpaque(false);
        topLine.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSapa.setFont(DuoTheme.bold(22f));
        lblSapa.setForeground(Color.WHITE);
        topLine.add(lblSapa);
        topLine.add(roleBadge);

        lblHak.setFont(DuoTheme.regular(13f));
        lblHak.setForeground(new Color(255, 255, 255, 235));
        lblHak.setAlignmentX(Component.LEFT_ALIGNMENT);

        txt.add(topLine);
        txt.add(Box.createVerticalStrut(4));
        txt.add(lblHak);
        left.add(txt);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        right.setOpaque(false);
        DuoButton btnBuat = new DuoButton("Buat Laporan", DuoButton.Variant.OUTLINE, DuoTheme.IconType.PLUS);
        btnBuat.addActionListener(e -> navigateTo("Laporan"));
        DuoButton btnLihat = new DuoButton("Lihat Semua", DuoButton.Variant.SECONDARY, DuoTheme.IconType.SEARCH);
        btnLihat.addActionListener(e -> navigateTo("LaporanLengkap"));
        right.add(btnBuat);
        right.add(btnLihat);

        hero.add(left, BorderLayout.CENTER);
        hero.add(right, BorderLayout.EAST);
        return hero;
    }

    private DuoCard buildRecentCard() {
        DuoCard c = new DuoCard(new BorderLayout(0, 12));
        c.pad(16, 18);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel t = new JLabel("Laporan Terbaru");
        t.setFont(DuoTheme.bold(15.5f));
        t.setForeground(DuoTheme.TEXT);

        DuoButton btnAll = new DuoButton("Lihat Semua", DuoButton.Variant.GHOST).fontSize(12f).padding(4, 8);
        btnAll.setForeground(DuoTheme.BLUE_DARK);
        btnAll.addActionListener(e -> navigateTo("LaporanLengkap"));
        head.add(t, BorderLayout.WEST);
        head.add(btnAll, BorderLayout.EAST);

        recentList.setOpaque(false);
        recentList.setLayout(new BoxLayout(recentList, BoxLayout.Y_AXIS));

        c.add(head, BorderLayout.NORTH);
        c.add(recentList, BorderLayout.CENTER);
        return c;
    }

    private DuoCard buildStatusCard() {
        DuoCard c = new DuoCard(new BorderLayout(0, 14));
        c.pad(16, 18);

        JLabel t = new JLabel("Ringkasan Status Laporan");
        t.setFont(DuoTheme.bold(15.5f));
        t.setForeground(DuoTheme.TEXT);

        JPanel bars = new JPanel();
        bars.setOpaque(false);
        bars.setLayout(new BoxLayout(bars, BoxLayout.Y_AXIS));
        bars.add(statusBarRow("DILAPORKAN", "Menunggu ditemukan", DuoTheme.ORANGE_TEXT, lblDilaporkan, barDilaporkan));
        bars.add(Box.createVerticalStrut(12));
        bars.add(statusBarRow("DITEMUKAN", "Siap diserahkan ke pemilik", DuoTheme.BLUE_TEXT, lblDitemukan, barDitemukan));
        bars.add(Box.createVerticalStrut(12));
        bars.add(statusBarRow("DISERAHKAN", "Selesai dikembalikan", DuoTheme.GREEN_TEXT, lblDiserahkan, barDiserahkan));

        // Aksi Cepat sesuai hak akses
        JPanel quickWrap = new JPanel(new BorderLayout(0, 8));
        quickWrap.setOpaque(false);
        JLabel ql = new JLabel("Akses Cepat");
        ql.setFont(DuoTheme.bold(12.5f));
        ql.setForeground(DuoTheme.TEXT_SEC);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickBtns.setOpaque(false);
        DuoButton qLaporan = new DuoButton("Kelola Laporan", DuoButton.Variant.OUTLINE, DuoTheme.IconType.CLIPBOARD)
                .fontSize(12f).padding(7, 12);
        qLaporan.addActionListener(e -> navigateTo("Laporan"));
        quickBtns.add(qLaporan);

        if (Sesi.isPetugas()) {
            DuoButton qSerah = new DuoButton("Serah Terima", DuoButton.Variant.TEAL, DuoTheme.IconType.HANDSHAKE)
                    .fontSize(12f).padding(7, 12);
            qSerah.addActionListener(e -> navigateTo("SerahTerima"));
            quickBtns.add(qSerah);

            DuoButton qKat = new DuoButton("Kategori", DuoButton.Variant.OUTLINE, DuoTheme.IconType.TAG)
                    .fontSize(12f).padding(7, 12);
            qKat.addActionListener(e -> navigateTo("Kategori"));
            quickBtns.add(qKat);
        } else {
            DuoButton qCari = new DuoButton("Cari Barang", DuoButton.Variant.SECONDARY, DuoTheme.IconType.SEARCH)
                    .fontSize(12f).padding(7, 12);
            qCari.addActionListener(e -> navigateTo("LaporanLengkap"));
            quickBtns.add(qCari);
        }

        quickWrap.add(ql, BorderLayout.NORTH);
        quickWrap.add(quickBtns, BorderLayout.CENTER);

        c.add(t, BorderLayout.NORTH);
        c.add(bars, BorderLayout.CENTER);
        c.add(quickWrap, BorderLayout.SOUTH);
        return c;
    }

    private JPanel statusBarRow(String label, String hint, Color textColor, JLabel countLbl, DuoProgressBar bar) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        left.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(DuoTheme.bold(12f));
        l.setForeground(textColor);
        JLabel h = new JLabel("• " + hint);
        h.setFont(DuoTheme.regular(11.5f));
        h.setForeground(DuoTheme.TEXT_MUTED);
        left.add(l);
        left.add(h);

        countLbl.setFont(DuoTheme.bold(13f));
        countLbl.setForeground(DuoTheme.TEXT);

        top.add(left, BorderLayout.WEST);
        top.add(countLbl, BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void muatData() {
        Pengguna p = Sesi.getPenggunaAktif();
        lblSapa.setText("Halo, " + p.getNama() + "!");
        lblHak.setText(p.getHakAkses());   // polymorphism: getHakAkses() beda per subclass
        if (Sesi.isPetugas()) {
            roleBadge.setBadge("PETUGAS", Color.WHITE, DuoTheme.PURPLE_TEXT, null, DuoTheme.IconType.SHIELD);
        } else {
            roleBadge.setBadge("MAHASISWA", Color.WHITE, DuoTheme.BLUE_TEXT, null, DuoTheme.IconType.STAR);
        }

        try {
            Map<String, Integer> ring = laporanDao.ringkasan();
            List<Laporan> semua = laporanDao.findAll();

            int total = ring.getOrDefault("Total Laporan", semua.size());
            int hilang = ring.getOrDefault("Barang Hilang", 0);
            int temuan = ring.getOrDefault("Barang Temuan", 0);
            int diserahkan = ring.getOrDefault("Sudah Diserahkan", 0);
            int max = Math.max(1, total);

            cardTotal.setMetric(total, max);
            cardHilang.setMetric(hilang, max);
            cardTemuan.setMetric(temuan, max);
            cardDiserahkan.setMetric(diserahkan, max);

            // Hitung rincian status aktual dari daftar laporan
            int sDilaporkan = 0, sDitemukan = 0, sDiserahkan = 0;
            for (Laporan l : semua) {
                if ("DISERAHKAN".equalsIgnoreCase(l.getStatus())) sDiserahkan++;
                else if ("DITEMUKAN".equalsIgnoreCase(l.getStatus())) sDitemukan++;
                else sDilaporkan++;
            }
            lblDilaporkan.setText(sDilaporkan + " laporan");
            lblDitemukan.setText(sDitemukan + " laporan");
            lblDiserahkan.setText(sDiserahkan + " laporan");
            barDilaporkan.setProgress(sDilaporkan / (float) max);
            barDitemukan.setProgress(sDitemukan / (float) max);
            barDiserahkan.setProgress(sDiserahkan / (float) max);

            // Daftar 5 laporan terbaru
            recentList.removeAll();
            if (semua.isEmpty()) {
                JLabel empty = new JLabel("Belum ada laporan terbaru.");
                empty.setFont(DuoTheme.regular(13f));
                empty.setForeground(DuoTheme.TEXT_MUTED);
                recentList.add(empty);
            } else {
                int limit = Math.min(5, semua.size());
                for (int i = 0; i < limit; i++) {
                    recentList.add(buildRecentRow(semua.get(i)));
                    if (i < limit - 1) recentList.add(Box.createVerticalStrut(8));
                }
            }

            revalidate();
            repaint();
        } catch (SQLException ex) {
            UiHelper.errorDb(this, ex);
        }
    }

    private JPanel buildRecentRow(Laporan l) {
        JPanel row = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(new Color(0xF8FAFC));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(DuoTheme.BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 1.2f, getHeight() - 1.2f, 12, 12));
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(8, 12, 8, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 1));
        left.setOpaque(false);
        JLabel nama = new JLabel(l.getNamaBarang());
        nama.setFont(DuoTheme.bold(12.5f));
        nama.setForeground(DuoTheme.TEXT);
        JLabel sub = new JLabel(l.getJenis() + " • " + l.getTanggal());
        sub.setFont(DuoTheme.regular(11f));
        sub.setForeground(DuoTheme.TEXT_MUTED);
        left.add(nama);
        left.add(sub);

        row.add(left, BorderLayout.CENTER);
        row.add(DuoBadge.forStatus(l.getStatus()).fontSize(10f).iconSize(10), BorderLayout.EAST);
        return row;
    }
}
