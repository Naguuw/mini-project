package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;

public interface Dao<T> {
    List<T> cariSemua() throws SQLException;

    T cariById(int id) throws SQLException;

    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(int id) throws SQLException;
}
