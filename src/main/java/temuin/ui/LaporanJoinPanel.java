package temuin.ui;

import temuin.dao.LaporanDao;
import temuin.dao.LaporanDaoImpl;
import temuin.model.Laporan;
import temuin.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

/** Halaman laporan lengkap: JOIN + pencarian + filter chip playful ala Duolingo. */
public class LaporanJoinPanel extends HalamanPanel {
    private final LaporanDao laporanDao = new LaporanDaoImpl();
    private final DuoInput.DuoTextField tfCari = new DuoInput.DuoTextField(22, "Cari barang, kategori, atau lokasi...");
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"SEMUA", "HILANG", "TEMUAN"});
    private final DuoButton chipSemua = new DuoButton("Semua", DuoButton.Variant.SECONDARY);
    private final DuoButton chipHilang = new DuoButton("Hilang", DuoButton.Variant.OUTLINE);
    private final DuoButton chipTemuan = new DuoButton("Temuan", DuoButton.Variant.OUTLINE);
    private final DuoBadge lblResult = new DuoBadge("0 Hasil", DuoTheme.GREEN_SOFT, DuoTheme.GREEN_TEXT,
            new Color(0xA6E977), DuoTheme.IconType.LIST);

    private final DefaultTableModel model = UiHelper.modelTabel(
            "ID", "Jenis", "Nama Barang", "Kategori", "Lokasi", "Pelapor", "Tanggal", "Status");
    private final JTable tabel = new JTable(model);

    public LaporanJoinPanel() {
        tfCari.icon(DuoTheme.IconType.SEARCH);
        DuoInput.styleComboBox(cbJenis);

        DuoButton btnCari = new DuoButton("Cari", DuoButton.Variant.PRIMARY, DuoTheme.IconType.SEARCH)
                .fontSize(12.5f).padding(7, 14);
        btnCari.addActionListener(e -> muatData());
        tfCari.addActionListener(e -> muatData());

        chipSemua.fontSize(12f).padding(6, 14);
        chipHilang.fontSize(12f).padding(6, 14);
        chipTemuan.fontSize(12f).padding(6, 14);

        chipSemua.addActionListener(e -> pilihFilter("SEMUA"));
        chipHilang.addActionListener(e -> pilihFilter("HILANG"));
        chipTemuan.addActionListener(e -> pilihFilter("TEMUAN"));

        DuoCard filterCard = new DuoCard(new BorderLayout(12, 10));
        filterCard.pad(14, 18);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);
        searchRow.add(tfCari);
        searchRow.add(btnCari);
        searchRow.add(Box.createHorizontalStrut(6));
        searchRow.add(chipSemua);
        searchRow.add(chipHilang);
        searchRow.add(chipTemuan);

        DuoButton btnDetail = new DuoButton("Detail", DuoButton.Variant.PURPLE, DuoTheme.IconType.EYE)
                .fontSize(12f).padding(6, 14);
        btnDetail.addActionListener(e -> lihatDetail());

        JPanel rightRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightRow.setOpaque(false);
        rightRow.add(btnDetail);
        rightRow.add(lblResult);

        filterCard.add(searchRow, BorderLayout.WEST);
        filterCard.add(rightRow, BorderLayout.EAST);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DuoTable.setPreferredColumnWidths(tabel, 58, 92, 180, 125, 125, 150, 98, 122);
        JComponent tableCard = DuoTable.wrap(
                tabel,
                "Tidak ada laporan yang cocok",
                "Coba pilih filter 'Semua' atau gunakan kata kunci yang berbeda."
        );

        add(filterCard, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    private void pilihFilter(String jenis) {
        cbJenis.setSelectedItem(jenis);
        chipSemua.setVariant("SEMUA".equals(jenis) ? DuoButton.Variant.SECONDARY : DuoButton.Variant.OUTLINE);
        chipHilang.setVariant("HILANG".equals(jenis) ? DuoButton.Variant.DANGER : DuoButton.Variant.OUTLINE);
        chipTemuan.setVariant("TEMUAN".equals(jenis) ? DuoButton.Variant.TEAL : DuoButton.Variant.OUTLINE);
        muatData();
    }

    private void lihatDetail() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            UiHelper.error(this, "Pilih laporan di tabel terlebih dahulu.");
            return;
        }
        int id = (int) model.getValueAt(baris, 0);
        try {
            Laporan l = laporanDao.findById(id);
            if (l == null) {
                UiHelper.error(this, "Data laporan tidak ditemukan.");
                return;
            }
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
                    String.valueOf(model.getValueAt(baris, 3)),
                    String.valueOf(model.getValueAt(baris, 4)),
                    String.valueOf(l.getTanggal()),
                    l.getStatus(),
                    l.getDeskripsi(),
                    img
            );
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }

    @Override
    public void muatData() {
        try {
            model.setRowCount(0);
            String jenis = (String) cbJenis.getSelectedItem();
            List<Object[]> hasil = laporanDao.laporanLengkap(tfCari.getText().trim(), jenis);
            for (Object[] baris : hasil) {
                model.addRow(baris);
            }
            lblResult.setBadge(hasil.size() + " Hasil", DuoTheme.GREEN_SOFT, DuoTheme.GREEN_TEXT,
                    new Color(0xA6E977), DuoTheme.IconType.LIST);
        } catch (SQLException e) {
            UiHelper.errorDb(this, e);
        }
    }
}
