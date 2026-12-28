package temuin.dao;

import temuin.model.Kategori;
import temuin.util.KoneksiDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriDaoImpl implements KategoriDao {

    @Override
    public void insert(Kategori k) throws SQLException {
        String sql = "INSERT INTO kategori (nama_kategori) VALUES (?)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getNamaKategori());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) k.setIdKategori(rs.getInt(1));
            }
        }
    }

    @Override
    public void update(Kategori k) throws SQLException {
        String sql = "UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKategori());
            ps.setInt(2, k.getIdKategori());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Kategori findById(int id) throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori FROM kategori WHERE id_kategori = ?";
        try (Connection c = KoneksiDB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Kategori(rs.getInt(1), rs.getString(2)) : null;
            }
        }
    }

    @Override
    public List<Kategori> findAll() throws SQLException {
        List<Kategori> list = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori FROM kategori ORDER BY id_kategori";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Kategori(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }
}
