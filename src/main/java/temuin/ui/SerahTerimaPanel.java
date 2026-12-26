package temuin.ui;

import temuin.dao.LaporanDao;
import temuin.dao.LaporanDaoImpl;
import temuin.dao.SerahTerimaDao;
import temuin.dao.SerahTerimaDaoImpl;
import temuin.model.Laporan;
import temuin.model.SerahTerima;
import temuin.ui.components.*;
import temuin.util.Sesi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** CRUD serah terima barang (khusus petugas). */
public class SerahTerimaPanel extends HalamanPanel {
    private final SerahTerimaDao dao = new SerahTerimaDaoImpl();
    private final LaporanDao laporanDao = new LaporanDaoImpl();

    private final JComboBox<Item> cbLaporan = new JComboBox<>();
    private final DuoInput.DuoTextField tfPenerima = new DuoInput.DuoTextField(20, "Nama lengkap penerima barang");
    private final DuoInput.DuoTextField tfTanggal = new DuoInput.DuoTextField(12, "yyyy-MM-dd");
    private final JTextArea taCatatan = new JTextArea(2, 20);

    private final DuoBadge badgeAntrian = new DuoBadge("0 Menunggu", DuoTheme.ORANGE_SOFT, DuoTheme.ORANGE_TEXT,
            new Color(0xFFD08A), DuoTheme.IconType.CLOCK);
    private final DuoBadge badgeSelesai = new DuoBadge("0 Diserahkan", DuoTheme.GREEN_SOFT, DuoTheme.GREEN_TEXT,
            new Color(0xA6E977), DuoTheme.IconType.CHECK);

    private final DefaultTableModel model = UiHelper.modelTabel(
            "ID", "Barang", "Penerima", "Petugas", "Tanggal", "Catatan");
    private final JTable tabel = new JTable(model);
    private List<Object[]> baris = List.of();

    /** Item combo: id laporan + label tampilan. */
    private static class Item {
        final int id;
        final String label;
        Item(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    public SerahTerimaPanel() {
        DuoInput.styleComboBox(cbLaporan);

        // Mission status header card
        DuoCard formCard = new DuoCard(new BorderLayout(0, 12));
        formCard.pad(16, 20);
        formCard.accentTop(DuoTheme.TEAL);

        JPanel statusStrip = new JPanel(new BorderLayout());
        statusStrip.setOpaque(false);
        JLabel missionTitle = new JLabel("Data Serah Terima Barang");
        missionTitle.setFont(DuoTheme.bold(15f));
        missionTitle.setForeground(DuoTheme.TEXT);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        badges.setOpaque(false);
        badges.add(badgeAntrian);
        badges.add(badgeSelesai);
        statusStrip.add(missionTitle, BorderLayout.WEST);
        statusStrip.add(badges, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        UiHelper.tambahBarisGrid(form, 0, 0, "Barang (laporan)", cbLaporan);
        UiHelper.tambahBarisGrid(form, 0, 1, "Tanggal Serah", tfTanggal);
        UiHelper.tambahBarisGrid(form, 1, 0, "Nama Penerima", tfPenerima);
        UiHelper.tambahBarisGrid(form, 1, 1, "Catatan", DuoInput.wrapTextArea(taCatatan));

        DuoButton tambah = new DuoButton("Catat Serah Terima", DuoButton.Variant.PRIMARY, DuoTheme.IconType.HANDSHAKE);
        DuoButton ubah = new DuoButton("Ubah", DuoButton.Variant.SECONDARY, DuoTheme.IconType.EDIT);
        DuoButton hapus = new DuoButton("Hapus", DuoButton.Variant.DANGER, DuoTheme.IconType.TRASH);
        DuoButton bersih = new DuoButton("Bersihkan", DuoButton.Variant.OUTLINE, DuoTheme.IconType.REFRESH);
        tambah.addActionListener(e -> tambah());
        ubah.addActionListener(e -> ubah());
        hapus.addActionListener(e -> hapus());
        bersih.addActionListener(e -> kosongkan());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(hapus);
        tombol.add(bersih);

        JPanel centerForm = new JPanel(new BorderLayout(0, 12));
        centerForm.setOpaque(false);
        centerForm.add(form, BorderLayout.CENTER);
        centerForm.add(tombol, BorderLayout.SOUTH);

        formCard.add(statusStrip, BorderLayout.NORTH);
        formCard.add(centerForm, BorderLayout.CENTER);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int i = tabel.getSelectedRow();
            if (e.getValueIsAdjusting() || i < 0) return;
            Object[] b = baris.get(i);
            tfPenerima.setText((String) b[2]);
            tfTanggal.setText(b[4].toString());
            taCatatan.setText(b[5] == null ? "" : (String) b[5]);
        });
        DuoTable.setPreferredColumnWidths(tabel, 58, 175, 160, 150, 100, 220);

        add(formCard, BorderLayout.NORTH);
        add(DuoTable.wrap(
                tabel,
                "Belum ada catatan serah terima",
                "Pilih laporan barang di atas untuk mencatat pengembalian ke pemiliknya."
        ), BorderLayout.CENTER);

        tfTanggal.setText(LocalDate.now().toString());
    }

    @Override
    public void muatData() {
        try {
            cbLaporan.removeAllItems();
            int antrian = 0;
            for (Laporan l : laporanDao.findAll()) {
                if (!"DISERAHKAN".equals(l.getStatus())) {
                    cbLaporan.addItem(new Item(l.getIdLaporan(), "#" + l.getIdLaporan() + " — " + l.getNamaBarang()));
                    antrian++;
                }
            }
            baris = dao.daftarLengkap();
            model.setRowCount(0);
            for (Object[] b : baris)
                model.addRow(new Object[]{b[0], b[1], b[2], b[3], b[4], b[5]});

            badgeAntrian.setBadge(antrian + " Menunggu", DuoTheme.ORANGE_SOFT, DuoTheme.ORANGE_TEXT,
                    new Color(0xFFD08A), DuoTheme.IconType.CLOCK);
            badgeSelesai.setBadge(baris.size() + " Diserahkan", DuoTheme.GREEN_SOFT, DuoTheme.GREEN_TEXT,
                    new Color(0xA6E977), DuoTheme.IconType.CHECK);
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void kosongkan() {
        tabel.clearSelection();
        tfPenerima.setText("");
        taCatatan.setText("");
        tfTanggal.setText(LocalDate.now().toString());
    }

    private SerahTerima bacaForm() {
        String penerima = tfPenerima.getText().trim();
        if (penerima.isEmpty()) throw new IllegalArgumentException("Nama penerima wajib diisi.");
        if (penerima.length() > 100) throw new IllegalArgumentException("Nama penerima maksimal 100 karakter.");
        LocalDate tgl = UiHelper.parseTanggal(tfTanggal.getText());
        if (tgl.isAfter(LocalDate.now())) throw new IllegalArgumentException("Tanggal tidak boleh di masa depan.");
        SerahTerima s = new SerahTerima();
        s.setNamaPenerima(penerima);
        s.setTanggalSerah(tgl);
        s.setCatatan(taCatatan.getText().trim());
        s.setIdPetugas(Sesi.getPenggunaAktif().getIdPengguna());
        return s;
    }

    private void tambah() {
        Item item = (Item) cbLaporan.getSelectedItem();
        if (item == null) { UiHelper.error(this, "Tidak ada barang yang menunggu diserahkan."); return; }
        try {
            SerahTerima s = bacaForm();
            s.setIdLaporan(item.id);
            dao.insert(s);
            DuoDialog.info(
                    this,
                    "Serah terima untuk \"" + item.label + "\" berhasil dicatat. Status laporan menjadi DISERAHKAN."
            );
            kosongkan();
            muatData();
        } catch (IllegalArgumentException e) {
            UiHelper.error(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void ubah() {
        int i = tabel.getSelectedRow();
        if (i < 0) { UiHelper.error(this, "Pilih data serah terima di tabel terlebih dahulu."); return; }
        try {
            SerahTerima s = bacaForm();
            s.setIdSerahTerima((Integer) baris.get(i)[0]);
            dao.update(s);
            DuoToast.success(this, "Data serah terima berhasil diperbarui!");
            muatData();
        } catch (IllegalArgumentException e) {
            UiHelper.error(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void hapus() {
        int i = tabel.getSelectedRow();
        if (i < 0) { UiHelper.error(this, "Pilih data serah terima di tabel terlebih dahulu."); return; }
        if (!UiHelper.konfirmasi(this, "Hapus data serah terima ini? Status laporan kembali menjadi DITEMUKAN.")) return;
        try {
            dao.delete((Integer) baris.get(i)[0]);
            DuoToast.info(this, "Data serah terima dihapus.");
            kosongkan();
            muatData();
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }
}
