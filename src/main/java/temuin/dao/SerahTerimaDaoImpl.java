package temuin.dao;

import temuin.model.SerahTerima;
import temuin.util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SerahTerimaDaoImpl implements SerahTerimaDao {

    private SerahTerima map(ResultSet rs) throws SQLException {
        return new SerahTerima(
            rs.getInt("id_serah_terima"), rs.getInt("id_laporan"), rs.getInt("id_petugas"),
            rs.getString("nama_penerima"), rs.getDate("tanggal_serah").toLocalDate(),
            rs.getString("catatan"));
    }

    /** Simpan serah terima + ubah status laporan menjadi DISERAHKAN (satu transaksi). */
    @Override
    public void insert(SerahTerima s) throws SQLException {
        String sql1 = "INSERT INTO serah_terima (id_laporan, id_petugas, nama_penerima, tanggal_serah, catatan) "
                    + "VALUES (?, ?, ?, ?, ?)";
        String sql2 = "UPDATE laporan SET status = 'DISERAHKAN' WHERE id_laporan = ?";
        try (Connection c = KoneksiDB.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps1 = c.prepareStatement(sql1);
                 PreparedStatement ps2 = c.prepareStatement(sql2)) {
                ps1.setInt(1, s.getIdLaporan());
                ps1.setInt(2, s.getIdPetugas());
                ps1.setString(3, s.getNamaPenerima());
                ps1.setDate(4, Date.valueOf(s.getTanggalSerah()));
                ps1.setString(5, s.getCatatan());
                ps1.executeUpdate();
                ps2.setInt(1, s.getIdLaporan());
                ps2.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    @Override
    public void update(SerahTerima s) throws SQLException {
        String sql = "UPDATE serah_terima SET nama_penerima = ?, tanggal_serah = ?, catatan = ? "
                   + "WHERE id_serah_terima = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNamaPenerima());
            ps.setDate(2, Date.valueOf(s.getTanggalSerah()));
            ps.setString(3, s.getCatatan());
            ps.setInt(4, s.getIdSerahTerima());
            ps.executeUpdate();
        }
    }

    /** Hapus serah terima + kembalikan status laporan menjadi DITEMUKAN. */
    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = KoneksiDB.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps0 = c.prepareStatement(
                    "UPDATE laporan SET status = 'DITEMUKAN' WHERE id_laporan = "
                  + "(SELECT id_laporan FROM serah_terima WHERE id_serah_terima = ?)");
                 PreparedStatement ps1 = c.prepareStatement(
                    "DELETE FROM serah_terima WHERE id_serah_terima = ?")) {
                ps0.setInt(1, id);
                ps0.executeUpdate();
                ps1.setInt(1, id);
                ps1.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    @Override
    public SerahTerima findById(int id) throws SQLException {
        String sql = "SELECT * FROM serah_terima WHERE id_serah_terima = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public List<SerahTerima> findAll() throws SQLException {
        List<SerahTerima> list = new ArrayList<>();
        String sql = "SELECT * FROM serah_terima ORDER BY id_serah_terima";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public List<Object[]> daftarLengkap() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.id_serah_terima, l.nama_barang, s.nama_penerima, p.nama AS petugas, "
                   + "s.tanggal_serah, s.catatan, s.id_laporan "
                   + "FROM serah_terima s "
                   + "JOIN laporan l  ON s.id_laporan = l.id_laporan "
                   + "JOIN pengguna p ON s.id_petugas = p.id_pengguna "
                   + "ORDER BY s.tanggal_serah DESC, s.id_serah_terima DESC";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id_serah_terima"), rs.getString("nama_barang"),
                    rs.getString("nama_penerima"), rs.getString("petugas"),
                    rs.getDate("tanggal_serah"), rs.getString("catatan"), rs.getInt("id_laporan")});
            }
        }
        return list;
    }
}
