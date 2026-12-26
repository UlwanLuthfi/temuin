package temuin.dao;

import temuin.model.Lokasi;
import temuin.util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LokasiDaoImpl implements LokasiDao {

    @Override
    public void insert(Lokasi k) throws SQLException {
        String sql = "INSERT INTO lokasi (nama_lokasi) VALUES (?)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNamaLokasi());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) k.setIdLokasi(rs.getInt(1));
            }
        }
    }

    @Override
    public void update(Lokasi k) throws SQLException {
        String sql = "UPDATE lokasi SET nama_lokasi = ? WHERE id_lokasi = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaLokasi());
            ps.setInt(2, k.getIdLokasi());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM lokasi WHERE id_lokasi = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Lokasi findById(int id) throws SQLException {
        String sql = "SELECT id_lokasi, nama_lokasi FROM lokasi WHERE id_lokasi = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Lokasi(rs.getInt(1), rs.getString(2)) : null;
            }
        }
    }

    @Override
    public List<Lokasi> findAll() throws SQLException {
        List<Lokasi> list = new ArrayList<>();
        String sql = "SELECT id_lokasi, nama_lokasi FROM lokasi ORDER BY id_lokasi";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Lokasi(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }
}
