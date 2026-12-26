package temuin.dao;

import temuin.model.Pengguna;
import java.sql.SQLException;

public interface PenggunaDao {
    /** Mengembalikan Mahasiswa/Petugas sesuai kolom role, atau null jika login salah. */
    Pengguna login(String email, String password) throws SQLException;
}
