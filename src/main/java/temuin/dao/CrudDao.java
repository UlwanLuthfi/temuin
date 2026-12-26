package temuin.dao;

import java.sql.SQLException;
import java.util.List;

/** Interface DAO generik: operasi dasar CRUD untuk semua tabel utama. */
public interface CrudDao<T> {
    void insert(T obj) throws SQLException;
    void update(T obj) throws SQLException;
    void delete(int id) throws SQLException;
    T findById(int id) throws SQLException;
    List<T> findAll() throws SQLException;
}
