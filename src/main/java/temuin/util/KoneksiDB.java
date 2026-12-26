package temuin.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu-satunya tempat koneksi ke PostgreSQL dibuat.
 * Ubah URL, USER, dan PASSWORD sesuai komputer masing-masing.
 */
public class KoneksiDB {
    private static final String URL      = "jdbc:postgresql://localhost:5432/dbtemuin";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "password";

    private KoneksiDB() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
