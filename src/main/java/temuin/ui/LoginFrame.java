package temuin.ui;

import temuin.dao.PenggunaDao;
import temuin.dao.PenggunaDaoImpl;
import temuin.model.Pengguna;
import temuin.ui.components.*;
import temuin.util.Sesi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;

/** Layar Login split-screen modern & playful bergaya Duolingo. */
public class LoginFrame extends JFrame {
    private final PenggunaDao penggunaDao = new PenggunaDaoImpl();
    private final DuoInput.DuoTextField tfEmail = new DuoInput.DuoTextField(22, "contoh@nurulfikri.ac.id");
    private final DuoInput.DuoPasswordField pfPassword = new DuoInput.DuoPasswordField(22, "Masukkan password");
    private final DuoButton btnLogin = new DuoButton("MASUK SEKARANG", DuoButton.Variant.PRIMARY, DuoTheme.IconType.CHECK);
    private final JLabel lblInlineError = new JLabel(" ");

    public LoginFrame() {
        super("Temuin — Aplikasi Pelaporan Barang Hilang");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 560));
        setSize(940, 600);
        setLocationRelativeTo(null);

        tfEmail.icon(DuoTheme.IconType.LIST);
        btnLogin.uppercase(true).fontSize(14f).padding(12, 24);
        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(DuoTheme.SURFACE);
        root.add(buildHeroPanel());
        root.add(buildFormPanel());
        setContentPane(root);
    }

    private JPanel buildHeroPanel() {
        JPanel hero = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                int w = getWidth(), h = getHeight();

                GradientPaint gp = new GradientPaint(0, 0, new Color(0x63DB0A),
                        w, h, new Color(0x41A600));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Soft decorative circles for playful depth
                g2.setColor(new Color(255, 255, 255, 28));
                g2.fill(new Ellipse2D.Float(-50, -40, 210, 210));
                g2.fill(new Ellipse2D.Float(w - 130, h - 150, 220, 220));
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fill(new Ellipse2D.Float(w - 80, 50, 120, 120));
                g2.fill(new Ellipse2D.Float(30, h - 85, 110, 110));

                // Subtle floating stars (positioned clear of text & pills)
                g2.setColor(new Color(255, 240, 140, 190));
                g2.fill(DuoTheme.createStar(w * 0.16f, h * 0.20f, 10, 3.5f, 4));
                g2.fill(DuoTheme.createStar(w * 0.84f, h * 0.24f, 8, 2.8f, 4));
                g2.fill(DuoTheme.createStar(w * 0.82f, h * 0.86f, 11, 3.8f, 4));
                g2.dispose();
            }
        };
        hero.setBorder(new EmptyBorder(36, 36, 36, 36));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        DuoMascot mascot = new DuoMascot(96, false);
        mascot.setAlignmentX(Component.CENTER_ALIGNMENT);
        stack.add(mascot);
        stack.add(Box.createVerticalStrut(14));

        JLabel brand = new JLabel("Temuin");
        brand.setFont(DuoTheme.bold(40f));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        stack.add(brand);

        JLabel tag = new JLabel("<html><div style='text-align:center;width:290px;'>"
                + "Kehilangan barang di kampus?<br/>Lapor cepat, lacak mudah, dan bantu sesama!"
                + "</div></html>");
        tag.setFont(DuoTheme.regular(14.5f));
        tag.setForeground(new Color(255, 255, 255, 235));
        tag.setHorizontalAlignment(SwingConstants.CENTER);
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);
        stack.add(Box.createVerticalStrut(8));
        stack.add(tag);
        stack.add(Box.createVerticalStrut(28));

        // 3 Feature highlight pills
        stack.add(featurePill(DuoTheme.IconType.CLIPBOARD, "Lapor Barang Hilang & Temuan"));
        stack.add(Box.createVerticalStrut(10));
        stack.add(featurePill(DuoTheme.IconType.SEARCH, "Pencarian Cepat & Filter Status"));
        stack.add(Box.createVerticalStrut(10));
        stack.add(featurePill(DuoTheme.IconType.HANDSHAKE, "Catat Serah Terima Terverifikasi"));

        hero.add(stack);
        return hero;
    }

    private JPanel featurePill(DuoTheme.IconType icon, String text) {
        JPanel p = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                DuoTheme.enableAA(g2);
                g2.setColor(new Color(255, 255, 255, 42));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(new Color(255, 255, 255, 70));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 1.2f, getHeight() - 1.2f, 14, 14));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(9, 14, 9, 18));
        p.setMaximumSize(new Dimension(360, 40));
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(new JLabel(DuoTheme.icon(icon, 16, Color.WHITE)), BorderLayout.WEST);
        JLabel lbl = new JLabel(text);
        lbl.setFont(DuoTheme.bold(12.5f));
        lbl.setForeground(Color.WHITE);
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildFormPanel() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(DuoTheme.BG);
        wrap.setBorder(new EmptyBorder(30, 36, 30, 36));

        DuoCard card = new DuoCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.pad(28, 30);
        card.arc(DuoTheme.RADIUS_XL);
        card.lip(4);

        JLabel title = new JLabel("Selamat datang kembali!");
        title.setFont(DuoTheme.bold(22f));
        title.setForeground(DuoTheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Masuk menggunakan akun Mahasiswa atau Petugas.");
        sub.setFont(DuoTheme.regular(13f));
        sub.setForeground(DuoTheme.TEXT_SEC);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lEmail = DuoInput.fieldLabel("EMAIL KAMPUS");
        lEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tfEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lPass = DuoInput.fieldLabel("PASSWORD");
        lPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        pfPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        pfPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblInlineError.setFont(DuoTheme.bold(12f));
        lblInlineError.setForeground(DuoTheme.RED_TEXT);
        lblInlineError.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Role chip footer info wrapped cleanly in BorderLayout (anti overlap!)
        JPanel roles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        roles.setOpaque(false);
        roles.add(DuoBadge.forRole("MAHASISWA").fontSize(10.5f));
        roles.add(DuoBadge.forRole("PETUGAS").fontSize(10.5f));

        JLabel hint = new JLabel("STT-NF  •  Lost & Found Kampus");
        hint.setFont(DuoTheme.regular(11.5f));
        hint.setForeground(DuoTheme.TEXT_MUTED);
        hint.setBorder(new EmptyBorder(2, 2, 0, 0));

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(roles, BorderLayout.NORTH);
        footer.add(hint, BorderLayout.SOUTH);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(22));
        card.add(lEmail);
        card.add(Box.createVerticalStrut(6));
        card.add(tfEmail);
        card.add(Box.createVerticalStrut(14));
        card.add(lPass);
        card.add(Box.createVerticalStrut(6));
        card.add(pfPassword);
        card.add(Box.createVerticalStrut(8));
        card.add(lblInlineError);
        card.add(Box.createVerticalStrut(10));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(20));
        card.add(footer);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        wrap.add(card, gbc);
        return wrap;
    }

    private void showInlineError(String msg) {
        lblInlineError.setText(msg);
    }

    private void login() {
        String email = tfEmail.getText().trim();
        String password = new String(pfPassword.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            showInlineError("Email dan password wajib diisi ya.");
            return;
        }
        lblInlineError.setText(" ");
        btnLogin.setEnabled(false);
        btnLogin.setText("MEMERIKSA...");

        try {
            Pengguna p = penggunaDao.login(email, password);
            if (p == null) {
                btnLogin.setEnabled(true);
                btnLogin.setText("MASUK SEKARANG");
                showInlineError("Email atau password salah. Coba cek lagi.");
                pfPassword.requestFocusInWindow();
                return;
            }
            Sesi.setPenggunaAktif(p);
            MainFrame mf = new MainFrame();
            mf.setVisible(true);
            DuoToast.success(mf, "Selamat datang, " + p.getNama() + "!");
            dispose();
        } catch (SQLException e) {
            btnLogin.setEnabled(true);
            btnLogin.setText("MASUK SEKARANG");
            UiHelper.errorDb(this, e);
        }
    }
}
