package temuin.ui;

import temuin.dao.*;
import temuin.model.Kategori;
import temuin.model.Laporan;
import temuin.model.Lokasi;
import temuin.ui.components.*;
import temuin.util.Sesi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Halaman CRUD laporan barang hilang / temuan + pencarian + detail modern. */
public class LaporanPanel extends HalamanPanel {
    private final LaporanDao laporanDao = new LaporanDaoImpl();
    private final KategoriDao kategoriDao = new KategoriDaoImpl();
    private final LokasiDao lokasiDao = new LokasiDaoImpl();

    private static final Kategori KATEGORI_LAINNYA = new Kategori(-1, "Lainnya");
    private static final Lokasi LOKASI_LAINNYA = new Lokasi(-1, "Lainnya");

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"HILANG", "TEMUAN"});
    private final DuoInput.DuoTextField tfBarang = new DuoInput.DuoTextField(18, "Contoh: Dompet kulit hitam");
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final DuoInput.DuoTextField tfKategoriLain = new DuoInput.DuoTextField(16, "Masukkan kategori baru");
    private final JComboBox<Lokasi> cbLokasi = new JComboBox<>();
    private final DuoInput.DuoTextField tfLokasiLain = new DuoInput.DuoTextField(16, "Masukkan lokasi baru");
    private final DuoInput.DuoTextField tfTanggal = new DuoInput.DuoTextField(12, "yyyy-MM-dd");
    private final JTextArea taDeskripsi = new JTextArea(2, 20);
    private final DuoInput.DuoTextField tfFoto = new DuoInput.DuoTextField(16, "Opsional (jpg/png)");
    private final JComboBox<String> cbStatus =
            new JComboBox<>(new String[]{"DILAPORKAN", "DITEMUKAN", "DISERAHKAN"});
    private final DuoInput.DuoTextField tfCari = new DuoInput.DuoTextField(20, "Cari nama barang atau ciri-ciri...");
    private final DuoBadge lblCount = new DuoBadge("0 Laporan", DuoTheme.BLUE_SOFT, DuoTheme.BLUE_TEXT,
            new Color(0x98DCFC), DuoTheme.IconType.CLIPBOARD);

    private final DefaultTableModel model =
            UiHelper.modelTabel("ID", "Jenis", "Nama Barang", "Kategori", "Lokasi", "Tanggal", "Status");
    private final JTable tabel = new JTable(model);

    private final DuoButton btnUbah = new DuoButton("Ubah", DuoButton.Variant.SECONDARY, DuoTheme.IconType.EDIT);
    private final DuoButton btnHapus = new DuoButton("Hapus", DuoButton.Variant.DANGER, DuoTheme.IconType.TRASH);

    private List<Laporan> data = new ArrayList<>();
    private final Map<Integer, String> namaKategori = new HashMap<>();
    private final Map<Integer, String> namaLokasi = new HashMap<>();

    public LaporanPanel() {
        DuoInput.styleComboBox(cbJenis);
        DuoInput.styleComboBox(cbKategori);
        DuoInput.styleComboBox(cbLokasi);
        DuoInput.styleComboBox(cbStatus);
        tfCari.icon(DuoTheme.IconType.SEARCH);

        // ----- Form Card (2 kolom rapi & hemat ruang) -----
        DuoCard formCard = new DuoCard(new BorderLayout(0, 12));
        formCard.pad(14, 18);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        UiHelper.tambahBarisGrid(form, 0, 0, "Jenis", cbJenis);
        UiHelper.tambahBarisGrid(form, 0, 1, "Status", cbStatus);
        UiHelper.tambahBarisGrid(form, 1, 0, "Nama Barang", tfBarang);
        UiHelper.tambahBarisGrid(form, 1, 1, "Tanggal", tfTanggal);
        tfKategoriLain.setVisible(false);
        tfLokasiLain.setVisible(false);
        JPanel panelKategori = new JPanel(new BorderLayout(0, 6));
        panelKategori.setOpaque(false);
        panelKategori.add(cbKategori, BorderLayout.CENTER);
        panelKategori.add(tfKategoriLain, BorderLayout.SOUTH);

        JPanel panelLokasi = new JPanel(new BorderLayout(0, 6));
        panelLokasi.setOpaque(false);
        panelLokasi.add(cbLokasi, BorderLayout.CENTER);
        panelLokasi.add(tfLokasiLain, BorderLayout.SOUTH);

        cbKategori.addActionListener(e -> perbaruiInputLainnya(cbKategori.getSelectedItem() == KATEGORI_LAINNYA, tfKategoriLain));
        cbLokasi.addActionListener(e -> perbaruiInputLainnya(cbLokasi.getSelectedItem() == LOKASI_LAINNYA, tfLokasiLain));

        UiHelper.tambahBarisGrid(form, 2, 0, "Kategori", panelKategori);
        UiHelper.tambahBarisGrid(form, 2, 1, "Lokasi", panelLokasi);

        DuoButton btnFoto = new DuoButton("Pilih", DuoButton.Variant.OUTLINE, DuoTheme.IconType.CAMERA)
                .fontSize(12f).padding(6, 12);
        btnFoto.addActionListener(e -> pilihFoto());
        JPanel barisFoto = new JPanel(new BorderLayout(6, 0));
        barisFoto.setOpaque(false);
        barisFoto.add(tfFoto, BorderLayout.CENTER);
        barisFoto.add(btnFoto, BorderLayout.EAST);
        UiHelper.tambahBarisGrid(form, 3, 0, "Deskripsi", DuoInput.wrapTextArea(taDeskripsi));
        UiHelper.tambahBarisGrid(form, 3, 1, "Foto Barang", barisFoto);

        // ----- Tombol aksi taktil -----
        DuoButton btnTambah = new DuoButton("Tambah", DuoButton.Variant.PRIMARY, DuoTheme.IconType.PLUS);
        DuoButton btnDetail = new DuoButton("Lihat Detail", DuoButton.Variant.PURPLE, DuoTheme.IconType.EYE);
        DuoButton btnBersih = new DuoButton("Bersihkan", DuoButton.Variant.OUTLINE, DuoTheme.IconType.REFRESH);
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnDetail.addActionListener(e -> lihatDetail());
        btnBersih.addActionListener(e -> kosongkanForm());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnDetail);
        tombol.add(btnBersih);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(tombol, BorderLayout.SOUTH);

        // ----- Search Bar + Tabel -----
        DuoButton btnCari = new DuoButton("Cari", DuoButton.Variant.SECONDARY, DuoTheme.IconType.SEARCH)
                .fontSize(12.5f).padding(7, 14);
        DuoButton btnReset = new DuoButton("Reset", DuoButton.Variant.OUTLINE).fontSize(12.5f).padding(7, 12);
        btnCari.addActionListener(e -> muatData());
        btnReset.addActionListener(e -> { tfCari.setText(""); muatData(); });
        tfCari.addActionListener(e -> muatData());

        JPanel barCari = new JPanel(new BorderLayout(10, 0));
        barCari.setOpaque(false);
        JPanel leftSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftSearch.setOpaque(false);
        leftSearch.add(tfCari);
        leftSearch.add(btnCari);
        leftSearch.add(btnReset);
        barCari.add(leftSearch, BorderLayout.WEST);
        barCari.add(lblCount, BorderLayout.EAST);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTabel();
        });
        DuoTable.setPreferredColumnWidths(tabel, 58, 95, 190, 130, 130, 100, 125);

        JComponent tableCard = DuoTable.wrap(
                tabel,
                "Belum ada laporan ditemukan",
                "Coba ubah kata kunci pencarian atau tambahkan laporan baru di atas."
        );

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        tengah.add(barCari, BorderLayout.NORTH);
        tengah.add(tableCard, BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        cbStatus.setEnabled(Sesi.isPetugas());   // hanya petugas yang boleh mengatur status
        tfTanggal.setText(LocalDate.now().toString());
        perbaruiVisibilitasAksi();
    }

    // ------------------------------------------------------------------ data

    @Override
    public void muatData() {
        try {
            Kategori kTerpilih = (Kategori) cbKategori.getSelectedItem();
            Lokasi lTerpilih = (Lokasi) cbLokasi.getSelectedItem();
            cbKategori.removeAllItems();
            cbLokasi.removeAllItems();
            namaKategori.clear();
            namaLokasi.clear();
            for (Kategori k : kategoriDao.findAll()) {
                cbKategori.addItem(k);
                namaKategori.put(k.getIdKategori(), k.getNamaKategori());
            }
            cbKategori.addItem(KATEGORI_LAINNYA);
            for (Lokasi l : lokasiDao.findAll()) {
                cbLokasi.addItem(l);
                namaLokasi.put(l.getIdLokasi(), l.getNamaLokasi());
            }
            cbLokasi.addItem(LOKASI_LAINNYA);
            pilihKategori(kTerpilih == null ? -1 : kTerpilih.getIdKategori());
            pilihLokasi(lTerpilih == null ? -1 : lTerpilih.getIdLokasi());

            Integer filterPengguna = Sesi.isPetugas() ? null : Sesi.getPenggunaAktif().getIdPengguna();
            data = laporanDao.cari(tfCari.getText().trim(), filterPengguna);
            model.setRowCount(0);
            for (Laporan l : data) {
                model.addRow(new Object[]{
                    l.getIdLaporan(), l.getJenis(), l.getNamaBarang(),
                    namaKategori.get(l.getIdKategori()), namaLokasi.get(l.getIdLokasi()),
                    l.getTanggal(), l.getStatus()});
            }
            lblCount.setBadge(data.size() + " Laporan", DuoTheme.BLUE_SOFT, DuoTheme.BLUE_TEXT,
                    new Color(0x98DCFC), DuoTheme.IconType.CLIPBOARD);
            kosongkanForm();
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void pilihKategori(int id) {
        for (int i = 0; i < cbKategori.getItemCount(); i++)
            if (cbKategori.getItemAt(i).getIdKategori() == id) { cbKategori.setSelectedIndex(i); return; }
    }

    private void pilihLokasi(int id) {
        for (int i = 0; i < cbLokasi.getItemCount(); i++)
            if (cbLokasi.getItemAt(i).getIdLokasi() == id) { cbLokasi.setSelectedIndex(i); return; }
    }

    private Laporan terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : data.get(baris);
    }

    private void perbaruiInputLainnya(boolean tampil, DuoInput.DuoTextField field) {
        field.setVisible(tampil);
        if (!tampil) field.setText("");
        revalidate();
        repaint();
    }

    private void perbaruiVisibilitasAksi() {
        boolean adaPilihan = terpilih() != null;
        btnUbah.setVisible(adaPilihan);
        btnHapus.setVisible(adaPilihan);
    }

    private void isiFormDariTabel() {
        perbaruiVisibilitasAksi();
        Laporan l = terpilih();
        if (l == null) return;
        cbJenis.setSelectedItem(l.getJenis());
        tfBarang.setText(l.getNamaBarang());
        pilihKategori(l.getIdKategori());
        pilihLokasi(l.getIdLokasi());
        tfTanggal.setText(l.getTanggal().toString());
        taDeskripsi.setText(l.getDeskripsi() == null ? "" : l.getDeskripsi());
        tfFoto.setText(l.getFotoPath() == null ? "" : l.getFotoPath());
        cbStatus.setSelectedItem(l.getStatus());
    }

    private void kosongkanForm() {
        tabel.clearSelection();
        perbaruiVisibilitasAksi();
        cbJenis.setSelectedIndex(0);
        tfBarang.setText("");
        if (cbKategori.getItemCount() > 0) cbKategori.setSelectedIndex(0);
        if (cbLokasi.getItemCount() > 0) cbLokasi.setSelectedIndex(0);
        tfKategoriLain.setText("");
        tfKategoriLain.setVisible(false);
        tfLokasiLain.setText("");
        tfLokasiLain.setVisible(false);
        taDeskripsi.setText("");
        tfFoto.setText("");
        tfTanggal.setText(LocalDate.now().toString());
        cbStatus.setSelectedIndex(0);
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Gambar (jpg, jpeg, png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            tfFoto.setText(fc.getSelectedFile().getAbsolutePath());
    }

    // ------------------------------------------------------------ validasi

    private Laporan bacaForm() {
        String barang = tfBarang.getText().trim();
        if (barang.isEmpty()) throw new IllegalArgumentException("Nama barang wajib diisi.");
        if (barang.length() > 100) throw new IllegalArgumentException("Nama barang maksimal 100 karakter.");
        Kategori k = (Kategori) cbKategori.getSelectedItem();
        Lokasi lok = (Lokasi) cbLokasi.getSelectedItem();
        if (k == null || lok == null)
            throw new IllegalArgumentException("Data kategori / lokasi belum tersedia. Minta petugas menambahkannya.");
        if (k == KATEGORI_LAINNYA) {
            String baru = tfKategoriLain.getText().trim();
            if (baru.isEmpty()) throw new IllegalArgumentException("Kategori baru wajib diisi.");
            if (baru.length() > 50) throw new IllegalArgumentException("Nama kategori maksimal 50 karakter.");
        }
        if (lok == LOKASI_LAINNYA) {
            String baru = tfLokasiLain.getText().trim();
            if (baru.isEmpty()) throw new IllegalArgumentException("Lokasi baru wajib diisi.");
            if (baru.length() > 100) throw new IllegalArgumentException("Nama lokasi maksimal 100 karakter.");
        }
        LocalDate tgl = UiHelper.parseTanggal(tfTanggal.getText());
        if (tgl.isAfter(LocalDate.now())) throw new IllegalArgumentException("Tanggal tidak boleh di masa depan.");
        String foto = tfFoto.getText().trim();
        if (!foto.isEmpty() && !new File(foto).isFile())
            throw new IllegalArgumentException("File foto tidak ditemukan. Kosongkan atau pilih ulang.");

        Laporan l = new Laporan();
        l.setJenis((String) cbJenis.getSelectedItem());
        l.setNamaBarang(barang);
        l.setIdKategori(k.getIdKategori());
        l.setIdLokasi(lok.getIdLokasi());
        l.setTanggal(tgl);
        l.setDeskripsi(taDeskripsi.getText().trim());
        l.setFotoPath(foto.isEmpty() ? null : foto);
        return l;
    }

    private boolean boleKelola(Laporan l) {
        if (Sesi.isPetugas()) return true;
        if (l.getIdPengguna() == Sesi.getPenggunaAktif().getIdPengguna()) return true;
        UiHelper.error(this, "Kamu hanya bisa mengubah atau menghapus laporan milikmu sendiri.");
        return false;
    }

    // ------------------------------------------------------------------ aksi

    private int simpanAtauCariKategori(String nama) throws SQLException {
        for (Kategori k : kategoriDao.findAll()) {
            if (k.getNamaKategori().equalsIgnoreCase(nama)) return k.getIdKategori();
        }
        Kategori baru = new Kategori(0, nama);
        kategoriDao.insert(baru);
        return baru.getIdKategori();
    }

    private int simpanAtauCariLokasi(String nama) throws SQLException {
        for (Lokasi l : lokasiDao.findAll()) {
            if (l.getNamaLokasi().equalsIgnoreCase(nama)) return l.getIdLokasi();
        }
        Lokasi baru = new Lokasi(0, nama);
        lokasiDao.insert(baru);
        return baru.getIdLokasi();
    }

    private void tambah() {
        try {
            Laporan l = bacaForm();
            if (l.getIdKategori() == -1) l.setIdKategori(simpanAtauCariKategori(tfKategoriLain.getText().trim()));
            if (l.getIdLokasi() == -1) l.setIdLokasi(simpanAtauCariLokasi(tfLokasiLain.getText().trim()));
            l.setIdPengguna(Sesi.getPenggunaAktif().getIdPengguna());
            if (Sesi.isPetugas()) l.setStatus((String) cbStatus.getSelectedItem());
            else l.setStatus("HILANG".equals(l.getJenis()) ? "DILAPORKAN" : "DITEMUKAN");
            laporanDao.insert(l);
            DuoToast.success(this, "Laporan \"" + l.getNamaBarang() + "\" berhasil ditambahkan!");
            kosongkanForm();
            muatData();
        } catch (IllegalArgumentException e) {
            UiHelper.error(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void ubah() {
        Laporan lama = terpilih();
        if (lama == null) { UiHelper.error(this, "Pilih laporan di tabel terlebih dahulu."); return; }
        if (!boleKelola(lama)) return;
        try {
            Laporan l = bacaForm();
            if (l.getIdKategori() == -1) l.setIdKategori(simpanAtauCariKategori(tfKategoriLain.getText().trim()));
            if (l.getIdLokasi() == -1) l.setIdLokasi(simpanAtauCariLokasi(tfLokasiLain.getText().trim()));
            l.setIdLaporan(lama.getIdLaporan());
            l.setStatus(Sesi.isPetugas() ? (String) cbStatus.getSelectedItem() : lama.getStatus());
            laporanDao.update(l);
            DuoToast.success(this, "Laporan berhasil diperbarui!");
            muatData();
        } catch (IllegalArgumentException e) {
            UiHelper.error(this, e.getMessage());
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void hapus() {
        Laporan l = terpilih();
        if (l == null) { UiHelper.error(this, "Pilih laporan di tabel terlebih dahulu."); return; }
        if (!boleKelola(l)) return;
        if (!UiHelper.konfirmasi(this, "Hapus laporan \"" + l.getNamaBarang() + "\"?")) return;
        try {
            laporanDao.delete(l.getIdLaporan());
            DuoToast.info(this, "Laporan berhasil dihapus.");
            kosongkanForm();
            muatData();
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void lihatDetail() {
        Laporan l = terpilih();
        if (l == null) { UiHelper.error(this, "Pilih laporan di tabel terlebih dahulu."); return; }
        Image img = null;
        if (l.getFotoPath() != null && new File(l.getFotoPath()).isFile()) {
            ImageIcon ikon = new ImageIcon(l.getFotoPath());
            if (ikon.getIconWidth() > 0) {
                int lebar = Math.min(240, ikon.getIconWidth());
                int tinggi = Math.min(220, ikon.getIconHeight() * lebar / ikon.getIconWidth());
                img = ikon.getImage().getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            }
        }
        DuoDialog.detailBarang(
                this,
                l.getJenis(),
                l.getNamaBarang(),
                namaKategori.get(l.getIdKategori()),
                namaLokasi.get(l.getIdLokasi()),
                String.valueOf(l.getTanggal()),
                l.getStatus(),
                l.getDeskripsi(),
                img
        );
    }
}
