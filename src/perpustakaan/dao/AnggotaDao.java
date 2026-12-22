package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.database.DatabaseConnection;
import perpustakaan.model.pengguna.Anggota;
import perpustakaan.model.pengguna.Dosen;
import perpustakaan.model.pengguna.Mahasiswa;

public class AnggotaDao implements Dao<Anggota> {

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        List<Anggota> daftar = new ArrayList<>();
        String sql = "SELECT id_anggota, jenis, nama, no_hp, nim, prodi, angkatan, nidn, unit, jabatan "
                + "FROM anggota ORDER BY nama";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(bacaAnggota(rs));
            }
        }
        return daftar;
    }

    public int hitungSemua() throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Anggota> cari(String kataKunci) throws SQLException {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return cariSemua();
        }

        List<Anggota> daftar = new ArrayList<>();
        String sql = "SELECT id_anggota, jenis, nama, no_hp, nim, prodi, angkatan, nidn, unit, jabatan "
                + "FROM anggota WHERE nama LIKE ? OR nim LIKE ? OR nidn LIKE ? ORDER BY nama";
        String pola = "%" + kataKunci.trim() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(bacaAnggota(rs));
                }
            }
        }
        return daftar;
    }

    @Override
    public Anggota cariById(int id) throws SQLException {
        String sql = "SELECT id_anggota, jenis, nama, no_hp, nim, prodi, angkatan, nidn, unit, jabatan "
                + "FROM anggota WHERE id_anggota = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return bacaAnggota(rs);
                }
                return null;
            }
        }
    }

    @Override
    public void simpan(Anggota data) throws SQLException {
        if (!(data instanceof Mahasiswa) && !(data instanceof Dosen)) {
            throw new IllegalArgumentException("Jenis anggota tidak didukung.");
        }

        String sql;
        if (data instanceof Mahasiswa) {
            sql = "INSERT INTO anggota (jenis, nama, no_hp, nim, prodi, angkatan) VALUES (?, ?, ?, ?, ?, ?)";
        } else {
            sql = "INSERT INTO anggota (jenis, nama, no_hp, nidn, unit, jabatan) VALUES (?, ?, ?, ?, ?, ?)";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.getJenis());
            ps.setString(2, data.getNama());
            ps.setString(3, data.getNoHp());

            if (data instanceof Mahasiswa) {
                Mahasiswa mahasiswa = (Mahasiswa) data;
                ps.setString(4, mahasiswa.getNim());
                ps.setString(5, mahasiswa.getProdi());
                ps.setInt(6, mahasiswa.getAngkatan());
            } else {
                Dosen dosen = (Dosen) data;
                ps.setString(4, dosen.getNidn());
                ps.setString(5, dosen.getUnit());
                ps.setString(6, dosen.getJabatan());
            }

            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    data.setId(kunci.getInt(1));
                }
            }
        }
    }

    public boolean punyaPinjamanAktif(int id) throws SQLException {
        if (id <= 0) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM peminjaman WHERE id_anggota = ? AND status = 'DIPINJAM'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public void ubah(Anggota data) throws SQLException {
        if (data == null || data.getId() <= 0) {
            throw new IllegalArgumentException("ID anggota belum valid.");
        }
        if (!(data instanceof Mahasiswa) && !(data instanceof Dosen)) {
            throw new IllegalArgumentException("Jenis anggota tidak didukung.");
        }

        String sql;
        if (data instanceof Mahasiswa) {
            sql = "UPDATE anggota SET jenis = ?, nama = ?, no_hp = ?, nim = ?, prodi = ?, "
                    + "angkatan = ?, nidn = NULL, unit = NULL, jabatan = NULL WHERE id_anggota = ?";
        } else {
            sql = "UPDATE anggota SET jenis = ?, nama = ?, no_hp = ?, nim = NULL, prodi = NULL, "
                    + "angkatan = NULL, nidn = ?, unit = ?, jabatan = ? WHERE id_anggota = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String jenisLama;
            int pinjamanAktif;
            String sqlCek = "SELECT a.jenis, "
                    + "(SELECT COUNT(*) FROM peminjaman p "
                    + "WHERE p.id_anggota = a.id_anggota AND p.status = 'DIPINJAM') AS pinjaman_aktif "
                    + "FROM anggota a WHERE a.id_anggota = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCek)) {
                ps.setInt(1, data.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data anggota tidak ditemukan.");
                    }
                    jenisLama = rs.getString("jenis");
                    pinjamanAktif = rs.getInt("pinjaman_aktif");
                }
            }
            if (pinjamanAktif > 0 && !data.getJenis().equals(jenisLama)) {
                throw new IllegalArgumentException(
                        "Jenis anggota tidak dapat diubah karena masih memiliki peminjaman aktif.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, data.getJenis());
                ps.setString(2, data.getNama());
                ps.setString(3, data.getNoHp());

                if (data instanceof Mahasiswa) {
                    Mahasiswa mahasiswa = (Mahasiswa) data;
                    ps.setString(4, mahasiswa.getNim());
                    ps.setString(5, mahasiswa.getProdi());
                    ps.setInt(6, mahasiswa.getAngkatan());
                } else {
                    Dosen dosen = (Dosen) data;
                    ps.setString(4, dosen.getNidn());
                    ps.setString(5, dosen.getUnit());
                    ps.setString(6, dosen.getJabatan());
                }
                ps.setInt(7, data.getId());

                int baris = ps.executeUpdate();
                if (baris == 0) {
                    throw new SQLException("Data anggota tidak ditemukan.");
                }
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM anggota WHERE id_anggota = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new SQLException("Data anggota tidak ditemukan.");
            }
        }
    }

    private Anggota bacaAnggota(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_anggota");
        String jenis = rs.getString("jenis");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");

        if ("Mahasiswa".equals(jenis)) {
            return new Mahasiswa(id, nama, noHp,
                    rs.getString("nim"),
                    rs.getString("prodi"),
                    rs.getInt("angkatan"));
        }
        if ("Dosen".equals(jenis)) {
            return new Dosen(id, nama, noHp,
                    rs.getString("nidn"),
                    rs.getString("unit"),
                    rs.getString("jabatan"));
        }
        throw new SQLException("Jenis anggota tidak dikenal: " + jenis);
    }
}
