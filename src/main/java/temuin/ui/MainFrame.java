package temuin.ui;

import temuin.model.Pengguna;
import temuin.ui.components.*;
import temuin.util.Sesi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shell aplikasi utama: Sidebar navigasi kiri + Top header bar + CardLayout konten.
 * Bersih, modern, dan fokus penuh pada fungsionalitas pelaporan barang.
 */
public class MainFrame extends JFrame {
    private final CardLayout card = new CardLayout();
    private final JPanel konten = new JPanel(card);
    private final Map<String, HalamanPanel> halaman = new LinkedHashMap<>();
    private final Map<String, DuoNavButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String[]> pageMeta = new LinkedHashMap<>();

    private final JLabel lblPageTitle = new JLabel("Dashboard");
    private final JLabel lblPageSub = new JLabel("Ringkasan data barang hilang & temuan kampus");
    private final Pengguna pengguna;
    private String currentPage = "Dashboard";

    public MainFrame() {
        this.pengguna = Sesi.getPenggunaAktif();
        setTitle("Temuin — " + pengguna.getNama() + " (" + pengguna.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        konten.setBackground(DuoTheme.BG);

        // Daftarkan semua halaman (tetap mempertahankan hak akses Mahasiswa vs Petugas)
        daftarkan("Dashboard", new DashboardPanel(), "Dashboard", "Ringkasan laporan barang hilang & temuan kampus");
        daftarkan("Laporan", new LaporanPanel(), "Kelola Laporan", "Tambah, ubah, hapus, dan lacak laporan barang");
        daftarkan("LaporanLengkap", new LaporanJoinPanel(), "Laporan Lengkap", "Jelajahi seluruh laporan dengan filter cepat");
        if (Sesi.isPetugas()) {
            daftarkan("Kategori", new KategoriPanel(), "Kategori Barang", "Atur pengelompokan barang agar rapi");
            daftarkan("Lokasi", new LokasiPanel(), "Lokasi Kampus", "Kelola titik lokasi kehilangan & temuan");
            daftarkan("SerahTerima", new SerahTerimaPanel(), "Serah Terima Barang", "Catat pengembalian barang ke pemilik sah");
        }

        // Layout utama: Sidebar kiri | (Top Bar + Konten)
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(DuoTheme.BG);
        root.add(buatSidebar(pengguna), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(DuoTheme.BG);
        right.add(buatTopBar(), BorderLayout.NORTH);
        right.add(konten, BorderLayout.CENTER);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
        tampilkan("Dashboard");
    }

    private void daftarkan(String nama, HalamanPanel panel, String title, String sub) {
        panel.setNavigator(this::tampilkan);
        halaman.put(nama, panel);
        pageMeta.put(nama, new String[]{title, sub});
        konten.add(panel, nama);
    }

    private void tampilkan(String nama) {
        if (!halaman.containsKey(nama)) return;
        currentPage = nama;
        String[] meta = pageMeta.get(nama);
        lblPageTitle.setText(meta[0]);
        lblPageSub.setText(meta[1]);

        navButtons.forEach((key, btn) -> btn.setActive(key.equals(nama)));

        halaman.get(nama).muatData();
        card.show(konten, nama);
    }

    private JPanel buatSidebar(Pengguna p) {
        JPanel side = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(DuoTheme.BORDER);
                g.fillRect(getWidth() - 2, 0, 2, getHeight());
            }
        };
        side.setPreferredSize(new Dimension(246, 0));
        side.setBackground(Color.WHITE);
        side.setBorder(new EmptyBorder(18, 14, 16, 16));

        // ---- Brand Header ----
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(0, 4, 16, 0));
        brand.add(new DuoMascot(40, true));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel appName = new JLabel("Temuin");
        appName.setFont(DuoTheme.bold(22f));
        appName.setForeground(DuoTheme.GREEN_DARK);
        JLabel appSub = new JLabel("Lost & Found Kampus");
        appSub.setFont(DuoTheme.bold(10.5f));
        appSub.setForeground(DuoTheme.TEXT_MUTED);
        brandText.add(appName);
        brandText.add(appSub);
        brand.add(brandText);

        // ---- Nav Sections ----
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));

        navList.add(sectionLabel("UTAMA"));
        navList.add(Box.createVerticalStrut(4));
        navList.add(createNav("Dashboard", "Dashboard", DuoTheme.IconType.HOME));
        navList.add(Box.createVerticalStrut(14));

        navList.add(sectionLabel("LAPORAN"));
        navList.add(Box.createVerticalStrut(4));
        navList.add(createNav("Kelola Laporan", "Laporan", DuoTheme.IconType.CLIPBOARD));
        navList.add(Box.createVerticalStrut(4));
        navList.add(createNav("Laporan Lengkap", "LaporanLengkap", DuoTheme.IconType.LIST));

        if (Sesi.isPetugas()) {
            navList.add(Box.createVerticalStrut(14));
            navList.add(sectionLabel("ADMIN PETUGAS"));
            navList.add(Box.createVerticalStrut(4));
            navList.add(createNav("Kategori Barang", "Kategori", DuoTheme.IconType.TAG));
            navList.add(Box.createVerticalStrut(4));
            navList.add(createNav("Lokasi Kampus", "Lokasi", DuoTheme.IconType.PIN));
            navList.add(Box.createVerticalStrut(4));
            navList.add(createNav("Serah Terima", "SerahTerima", DuoTheme.IconType.HANDSHAKE));
        }

        // ---- Bottom Profile + Logout ----
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        DuoCard profile = new DuoCard(new BorderLayout(10, 0));
        profile.bg(new Color(0xF8FAFC)).lip(2).pad(10, 10).arc(14);
        profile.setAlignmentX(Component.LEFT_ALIGNMENT);

        String initials = getInitials(p.getNama());
        JComponent avatar = new JComponent() {
            { setPreferredSize(new Dimension(38, 38)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(Sesi.isPetugas() ? DuoTheme.PURPLE : DuoTheme.BLUE);
                g2.fill(new RoundRectangle2D.Float(0, 0, 38, 38, 12, 12));
                g2.setColor(Color.WHITE);
                g2.setFont(DuoTheme.bold(14f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (38 - fm.stringWidth(initials)) / 2,
                        (38 + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };

        JPanel pInfo = new JPanel(new GridLayout(2, 1, 0, 1));
        pInfo.setOpaque(false);
        JLabel pName = new JLabel(p.getNama());
        pName.setFont(DuoTheme.bold(12.5f));
        pName.setForeground(DuoTheme.TEXT);
        JLabel pRole = new JLabel(Sesi.isPetugas() ? "Petugas" : "Mahasiswa");
        pRole.setFont(DuoTheme.bold(10.5f));
        pRole.setForeground(Sesi.isPetugas() ? DuoTheme.PURPLE_TEXT : DuoTheme.BLUE_TEXT);
        pInfo.add(pName);
        pInfo.add(pRole);

        profile.add(avatar, BorderLayout.WEST);
        profile.add(pInfo, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);

        DuoButton btnLogout = new DuoButton("Logout", DuoButton.Variant.OUTLINE, DuoTheme.IconType.LOGOUT)
                .fontSize(11.5f).padding(7, 8);
        btnLogout.addActionListener(e -> {
            if (UiHelper.konfirmasi(this, "Keluar dari akun " + p.getNama() + "?")) {
                Sesi.setPenggunaAktif(null);
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        DuoButton btnKeluar = new DuoButton("Keluar", DuoButton.Variant.DANGER, DuoTheme.IconType.EXIT)
                .fontSize(11.5f).padding(7, 8);
        btnKeluar.addActionListener(e -> {
            if (UiHelper.konfirmasi(this, "Tutup aplikasi Temuin sekarang?")) {
                System.exit(0);
            }
        });
        actions.add(btnLogout);
        actions.add(btnKeluar);

        bottom.add(profile);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(actions);

        side.add(brand, BorderLayout.NORTH);
        side.add(navList, BorderLayout.CENTER);
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private JPanel buatTopBar() {
        JPanel top = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(DuoTheme.BORDER);
                g.fillRect(0, getHeight() - 2, getWidth(), 2);
            }
        };
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(12, 22, 14, 22));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 1));
        left.setOpaque(false);
        lblPageTitle.setFont(DuoTheme.bold(19f));
        lblPageTitle.setForeground(DuoTheme.TEXT);
        lblPageSub.setFont(DuoTheme.regular(12f));
        lblPageSub.setForeground(DuoTheme.TEXT_MUTED);
        left.add(lblPageTitle);
        left.add(lblPageSub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        right.setOpaque(false);
        right.add(DuoBadge.forRole(pengguna.getRole()));

        DuoButton btnRefresh = new DuoButton("Refresh", DuoButton.Variant.OUTLINE, DuoTheme.IconType.REFRESH)
                .fontSize(12f).padding(6, 12);
        btnRefresh.setToolTipText("Muat ulang data halaman ini");
        btnRefresh.addActionListener(e -> {
            tampilkan(currentPage);
            DuoToast.info(this, "Data berhasil diperbarui!");
        });
        right.add(btnRefresh);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(DuoTheme.bold(10.5f));
        l.setForeground(DuoTheme.TEXT_MUTED);
        l.setBorder(new EmptyBorder(0, 10, 0, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private DuoNavButton createNav(String label, String key, DuoTheme.IconType icon) {
        DuoNavButton btn = new DuoNavButton(label, icon);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> tampilkan(key));
        navButtons.put(key, btn);
        return btn;
    }

    private String getInitials(String nama) {
        if (nama == null || nama.isBlank()) return "U";
        String[] parts = nama.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
    }
}
