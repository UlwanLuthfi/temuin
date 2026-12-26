package temuin.dao;

import temuin.model.Mahasiswa;
import temuin.model.Pengguna;
import temuin.model.Petugas;
import temuin.util.KoneksiDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PenggunaDaoImpl implements PenggunaDao {

    @Override
    public Pengguna login(String email, String password) throws SQLException {
        String sql = "SELECT id_pengguna, nama, email, password, no_hp, role "
                   + "FROM pengguna WHERE email = ? AND password = ?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                // Polymorphism: tipe variabel Pengguna, objek Mahasiswa / Petugas
                Pengguna p = "PETUGAS".equals(rs.getString("role")) ? new Petugas() : new Mahasiswa();
                p.setIdPengguna(rs.getInt("id_pengguna"));
                p.setNama(rs.getString("nama"));
                p.setEmail(rs.getString("email"));
                p.setPassword(rs.getString("password"));
                p.setNoHp(rs.getString("no_hp"));
                return p;
            }
        }
    }
}
