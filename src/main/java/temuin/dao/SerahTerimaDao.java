package temuin.dao;

import temuin.model.SerahTerima;
import java.sql.SQLException;
import java.util.List;

public interface SerahTerimaDao extends CrudDao<SerahTerima> {
    /** SerahTerima JOIN laporan JOIN pengguna (petugas). */
    List<Object[]> daftarLengkap() throws SQLException;
}
