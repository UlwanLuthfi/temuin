package temuin.dao;

import temuin.model.Laporan;
import temuin.util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LaporanDaoImpl implements LaporanDao {

    private static final String KOLOM =
        "id_laporan, id_pengguna, id_kategori, id_lokasi, jenis, nama_barang, deskripsi, tanggal, foto_path, status";

    private Laporan map(ResultSet rs) throws SQLException {
        return new Laporan(
            rs.getInt("id_laporan"), rs.getInt("id_pengguna"), rs.getInt("id_kategori"),
            rs.getInt("id_lokasi"), rs.getString("jenis"), rs.getString("nama_barang"),
            rs.getString("deskripsi"), rs.getDate("tanggal").toLocalDate(),
            rs.getString("foto_path"), rs.getString("status"));
    }

    @Override
    public void insert(Laporan l) throws SQLException {
        String sql = "INSERT INTO laporan (id_pengguna, id_kategori, id_lokasi, jenis, nama_barang, "
                   + "deskripsi, tanggal, foto_path, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, l.getIdPengguna());
            ps.setInt(2, l.getIdKategori());
            ps.setInt(3, l.getIdLokasi());
            ps.setString(4, l.getJenis());
            ps.setString(5, l.getNamaBarang());
            ps.setString(6, l.getDeskripsi());
            ps.setDate(7, Date.valueOf(l.getTanggal()));
            ps.setString(8, l.getFotoPath());
            ps.setString(9, l.getStatus());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Laporan l) throws SQLException {
        String sql = "UPDATE laporan SET id_kategori = ?, id_lokasi = ?, jenis = ?, nama_barang = ?, "
                   + "deskripsi = ?, tanggal = ?, foto_path = ?, status = ? WHERE id_laporan = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, l.getIdKategori());
            ps.setInt(2, l.getIdLokasi());
            ps.setString(3, l.getJenis());
            ps.setString(4, l.getNamaBarang());
            ps.setString(5, l.getDeskripsi());
            ps.setDate(6, Date.valueOf(l.getTanggal()));
            ps.setString(7, l.getFotoPath());
            ps.setString(8, l.getStatus());
            ps.setInt(9, l.getIdLaporan());
            ps.executeUpdate();
        }
    }

    /** Hapus laporan beserta data serah terimanya dalam satu transaksi. */
    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = KoneksiDB.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps1 = c.prepareStatement("DELETE FROM serah_terima WHERE id_laporan = ?");
                 PreparedStatement ps2 = c.prepareStatement("DELETE FROM laporan WHERE id_laporan = ?")) {
                ps1.setInt(1, id);
                ps1.executeUpdate();
                ps2.setInt(1, id);
                ps2.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    @Override
    public Laporan findById(int id) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM laporan WHERE id_laporan = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public List<Laporan> findAll() throws SQLException {
        return cari("");
    }

    @Override
    public List<Laporan> cari(String keyword) throws SQLException {
        return cari(keyword, null);
    }

    @Override
    public List<Laporan> cari(String keyword, Integer idPengguna) throws SQLException {
        List<Laporan> list = new ArrayList<>();
        String sql = "SELECT " + KOLOM + " FROM laporan "
                   + "WHERE (LOWER(nama_barang) LIKE ? OR LOWER(COALESCE(deskripsi, '')) LIKE ?) "
                   + (idPengguna == null ? "" : "AND id_pengguna = ? ")
                   + "ORDER BY tanggal DESC, id_laporan DESC";
        String pola = "%" + keyword.toLowerCase() + "%";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (idPengguna != null) ps.setInt(3, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public List<Object[]> laporanLengkap(String keyword, String jenis) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT l.id_laporan, l.jenis, l.nama_barang, k.nama_kategori, lo.nama_lokasi, "
                   + "p.nama AS pelapor, l.tanggal, l.status "
                   + "FROM laporan l "
                   + "JOIN pengguna p  ON l.id_pengguna = p.id_pengguna "
                   + "JOIN kategori k  ON l.id_kategori = k.id_kategori "
                   + "JOIN lokasi lo   ON l.id_lokasi   = lo.id_lokasi "
                   + "WHERE (LOWER(l.nama_barang) LIKE ? OR LOWER(k.nama_kategori) LIKE ? "
                   + "       OR LOWER(lo.nama_lokasi) LIKE ?) "
                   + "AND (? = 'SEMUA' OR l.jenis = ?) "
                   + "ORDER BY l.tanggal DESC, l.id_laporan DESC";
        String pola = "%" + keyword.toLowerCase() + "%";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            ps.setString(4, jenis);
            ps.setString(5, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getInt("id_laporan"), rs.getString("jenis"), rs.getString("nama_barang"),
                        rs.getString("nama_kategori"), rs.getString("nama_lokasi"),
                        rs.getString("pelapor"), rs.getDate("tanggal"), rs.getString("status")});
                }
            }
        }
        return list;
    }

    @Override
    public Map<String, Integer> ringkasan() throws SQLException {
        Map<String, Integer> hasil = new LinkedHashMap<>();
        String sql = "SELECT COUNT(*) AS total, "
                   + "COUNT(*) FILTER (WHERE jenis = 'HILANG') AS hilang, "
                   + "COUNT(*) FILTER (WHERE jenis = 'TEMUAN') AS temuan, "
                   + "COUNT(*) FILTER (WHERE status = 'DISERAHKAN') AS diserahkan "
                   + "FROM laporan";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                hasil.put("Total Laporan", rs.getInt("total"));
                hasil.put("Barang Hilang", rs.getInt("hilang"));
                hasil.put("Barang Temuan", rs.getInt("temuan"));
                hasil.put("Sudah Diserahkan", rs.getInt("diserahkan"));
            }
        }
        return hasil;
    }
}
