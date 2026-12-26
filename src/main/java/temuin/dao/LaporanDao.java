package temuin.dao;

import temuin.model.Laporan;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface LaporanDao extends CrudDao<Laporan> {
    /** Pencarian berdasarkan kata kunci nama barang / deskripsi. */
    List<Laporan> cari(String keyword) throws SQLException;

    /** Pencarian laporan berdasarkan kata kunci, opsional difilter per id_pengguna. */
    List<Laporan> cari(String keyword, Integer idPengguna) throws SQLException;

    /** Laporan JOIN pengguna, kategori, lokasi (untuk halaman laporan). */
    List<Object[]> laporanLengkap(String keyword, String jenis) throws SQLException;

    /** Jumlah laporan per jenis dan status untuk dashboard. */
    Map<String, Integer> ringkasan() throws SQLException;
}
