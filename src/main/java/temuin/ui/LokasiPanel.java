package temuin.ui;

import temuin.dao.LokasiDao;
import temuin.dao.LokasiDaoImpl;
import temuin.model.Lokasi;
import temuin.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD master data lokasi kampus dengan desain modern & playful. */
public class LokasiPanel extends HalamanPanel {
    private final LokasiDao dao = new LokasiDaoImpl();
    private final DuoInput.DuoTextField tfNama = new DuoInput.DuoTextField(24, "Contoh: Perpustakaan, Kantin, Musala...");
    private final DuoBadge lblCount = new DuoBadge("0 Lokasi", DuoTheme.BLUE_SOFT, DuoTheme.BLUE_TEXT,
            new Color(0x98DCFC), DuoTheme.IconType.PIN);
    private final DefaultTableModel model = UiHelper.modelTabel("ID", "Nama Lokasi");
    private final JTable tabel = new JTable(model);
    private List<Lokasi> data = new ArrayList<>();

    public LokasiPanel() {
        tfNama.icon(DuoTheme.IconType.PIN);

        DuoCard formCard = new DuoCard(new BorderLayout(12, 12));
        formCard.pad(16, 20);
        formCard.accentTop(DuoTheme.BLUE);

        JPanel formRow = new JPanel(new BorderLayout(12, 0));
        formRow.setOpaque(false);

        JPanel inputWrap = new JPanel(new BorderLayout(10, 0));
        inputWrap.setOpaque(false);
        inputWrap.add(DuoInput.fieldLabel("Nama Lokasi"), BorderLayout.WEST);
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
            if (!e.getValueIsAdjusting() && i >= 0) tfNama.setText(data.get(i).getNamaLokasi());
        });
        DuoTable.setPreferredColumnWidths(tabel, 60, 400);

        add(formCard, BorderLayout.NORTH);
        add(DuoTable.wrap(
                tabel,
                "Belum ada lokasi kampus",
                "Tambahkan titik lokasi seperti kelas, kantin, atau area parkir."
        ), BorderLayout.CENTER);
    }

    @Override
    public void muatData() {
        try {
            data = dao.findAll();
            model.setRowCount(0);
            for (Lokasi k : data) model.addRow(new Object[]{k.getIdLokasi(), k.getNamaLokasi()});
            lblCount.setBadge(data.size() + " Lokasi", DuoTheme.BLUE_SOFT, DuoTheme.BLUE_TEXT,
                    new Color(0x98DCFC), DuoTheme.IconType.PIN);
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void simpan(boolean ubah) {
        String nama = tfNama.getText().trim();
        if (nama.isEmpty()) { UiHelper.error(this, "Nama lokasi wajib diisi."); return; }
        if (nama.length() > 50) { UiHelper.error(this, "Nama lokasi maksimal 50 karakter."); return; }
        int i = tabel.getSelectedRow();
        if (ubah && i < 0) { UiHelper.error(this, "Pilih lokasi di tabel terlebih dahulu."); return; }
        try {
            if (ubah) dao.update(new Lokasi(data.get(i).getIdLokasi(), nama));
            else dao.insert(new Lokasi(0, nama));
            DuoToast.success(this, ubah ? "Lokasi berhasil diperbarui!" : "Lokasi \"" + nama + "\" ditambahkan!");
            tfNama.setText("");
            tabel.clearSelection();
            muatData();
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    private void hapus() {
        int i = tabel.getSelectedRow();
        if (i < 0) { UiHelper.error(this, "Pilih lokasi di tabel terlebih dahulu."); return; }
        if (!UiHelper.konfirmasi(this, "Hapus lokasi \"" + data.get(i).getNamaLokasi() + "\"?")) return;
        try {
            dao.delete(data.get(i).getIdLokasi());
            DuoToast.info(this, "Lokasi berhasil dihapus.");
            tfNama.setText("");
            muatData();
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }
}
