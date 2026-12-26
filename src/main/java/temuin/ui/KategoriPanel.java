package temuin.ui;

import temuin.dao.KategoriDao;
import temuin.dao.KategoriDaoImpl;
import temuin.model.Kategori;
import temuin.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD master data kategori barang dengan desain modern & playful. */
public class KategoriPanel extends HalamanPanel {
    private final KategoriDao dao = new KategoriDaoImpl();
    private final DuoInput.DuoTextField tfNama = new DuoInput.DuoTextField(24, "Contoh: Elektronik, Kunci, Dompet...");
    private final DuoBadge lblCount = new DuoBadge("0 Kategori", DuoTheme.PURPLE_SOFT, DuoTheme.PURPLE_TEXT,
            new Color(0xDFB8FF), DuoTheme.IconType.TAG);
    private final DefaultTableModel model = UiHelper.modelTabel("ID", "Nama Kategori");
    private final JTable tabel = new JTable(model);
    private List<Kategori> data = new ArrayList<>();

    public KategoriPanel() {
        tfNama.icon(DuoTheme.IconType.TAG);

        DuoCard formCard = new DuoCard(new BorderLayout(12, 12));
        formCard.pad(16, 20);
        formCard.accentTop(DuoTheme.PURPLE);

        JPanel formRow = new JPanel(new BorderLayout(12, 0));
        formRow.setOpaque(false);

        JPanel inputWrap = new JPanel(new BorderLayout(10, 0));
        inputWrap.setOpaque(false);
        inputWrap.add(DuoInput.fieldLabel("Nama Kategori"), BorderLayout.WEST);
        inputWrap.add(tfNama, BorderLayout.CENTER);
        formRow.add(inputWrap, BorderLayout.CENTER);
        formRow.add(lblCount, BorderLayout.EAST);

        DuoButton tambah = new DuoButton("Tambah", DuoButton.Variant.PRIMARY, DuoTheme.IconType.PLUS);
        DuoButton ubah = new DuoButton("Ubah", DuoButton.Variant.SECONDARY, DuoTheme.IconType.EDIT);
        DuoButton hapus = new DuoButton("Hapus", DuoButton.Variant.DANGER, DuoTheme.IconType.TRASH);
        DuoButton bersih = new DuoButton("Bersihkan", DuoButton.Variant.OUTLINE, DuoTheme.IconType.REFRESH);
        tambah.addActionListener(e -> simpan(false));
        ubah.addActionListener(e -> simpan(true));
        hapus.addActionListener(e -> hapus());
        bersih.addActionListener(e -> { tabel.clearSelection(); tfNama.setText(""); });
        tfNama.addActionListener(e -> simpan(tabel.getSelectedRow() >= 0));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(hapus);
        tombol.add(bersih);

        formCard.add(formRow, BorderLayout.CENTER);
        formCard.add(tombol, BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int i = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && i >= 0) tfNama.setText(data.get(i).getNamaKategori());
        });
        DuoTable.setPreferredColumnWidths(tabel, 60, 400);

        add(formCard, BorderLayout.NORTH);
        add(DuoTable.wrap(
                tabel,
                "Belum ada kategori barang",
                "Tambahkan kategori pertamamu untuk memudahkan pengelompokan laporan."
        ), BorderLayout.CENTER);
    }

    @Override
    public void muatData() {
        try {
            data = dao.findAll();
            model.setRowCount(0);
            for (Kategori k : data) model.addRow(new Object[]{k.getIdKategori(), k.getNamaKategori()});
            lblCount.setBadge(data.size() + " Kategori", DuoTheme.PURPLE_SOFT, DuoTheme.PURPLE_TEXT,
                    new Color(0xDFB8FF), DuoTheme.IconType.TAG);
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void simpan(boolean ubah) {
        String nama = tfNama.getText().trim();
        if (nama.isEmpty()) { UiHelper.error(this, "Nama kategori wajib diisi."); return; }
        if (nama.length() > 50) { UiHelper.error(this, "Nama kategori maksimal 50 karakter."); return; }
        int i = tabel.getSelectedRow();
        if (ubah && i < 0) { UiHelper.error(this, "Pilih kategori di tabel terlebih dahulu."); return; }
        try {
            if (ubah) dao.update(new Kategori(data.get(i).getIdKategori(), nama));
            else dao.insert(new Kategori(0, nama));
            DuoToast.success(this, ubah ? "Kategori berhasil diperbarui!" : "Kategori \"" + nama + "\" ditambahkan!");
            tfNama.setText("");
            tabel.clearSelection();
            muatData();
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void hapus() {
        int i = tabel.getSelectedRow();
        if (i < 0) { UiHelper.error(this, "Pilih kategori di tabel terlebih dahulu."); return; }
        if (!UiHelper.konfirmasi(this, "Hapus kategori \"" + data.get(i).getNamaKategori() + "\"?")) return;
        try {
            dao.delete(data.get(i).getIdKategori());
            DuoToast.info(this, "Kategori berhasil dihapus.");
            tfNama.setText("");
            muatData();
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }
}
