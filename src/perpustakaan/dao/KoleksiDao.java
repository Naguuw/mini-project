package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.database.DatabaseConnection;
import perpustakaan.model.koleksi.Buku;
import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.koleksi.Skripsi;

public class KoleksiDao implements Dao<Koleksi> {

    @Override
    public List<Koleksi> cariSemua() throws SQLException {
        List<Koleksi> daftar = new ArrayList<>();
        String sql = "SELECT id_koleksi, kode, nama, jenis, stok, isbn, pengarang, penerbit, "
                + "tahun_terbit, edisi, penulis, tahun, bidang_ilmu, pembimbing "
                + "FROM koleksi ORDER BY kode";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(bacaKoleksi(rs));
            }
        }
        return daftar;
    }

    public int hitungSemua() throws SQLException {
        String sql = "SELECT COUNT(*) FROM koleksi";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Koleksi> cari(String kataKunci) throws SQLException {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return cariSemua();
        }

        List<Koleksi> daftar = new ArrayList<>();
        String sql = "SELECT id_koleksi, kode, nama, jenis, stok, isbn, pengarang, penerbit, "
                + "tahun_terbit, edisi, penulis, tahun, bidang_ilmu, pembimbing "
                + "FROM koleksi WHERE kode LIKE ? OR nama LIKE ? ORDER BY kode";
        String pola = "%" + kataKunci.trim() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(bacaKoleksi(rs));
                }
            }
        }
        return daftar;
    }

    @Override
    public Koleksi cariById(int id) throws SQLException {
        String sql = "SELECT id_koleksi, kode, nama, jenis, stok, isbn, pengarang, penerbit, "
                + "tahun_terbit, edisi, penulis, tahun, bidang_ilmu, pembimbing "
                + "FROM koleksi WHERE id_koleksi = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return bacaKoleksi(rs);
                }
                return null;
            }
        }
    }

    public Koleksi cariByKode(String kode) throws SQLException {
        if (kode == null || kode.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT id_koleksi, kode, nama, jenis, stok, isbn, pengarang, penerbit, "
                + "tahun_terbit, edisi, penulis, tahun, bidang_ilmu, pembimbing "
                + "FROM koleksi WHERE kode = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return bacaKoleksi(rs);
                }
                return null;
            }
        }
    }

    public boolean kodeSudahDipakai(String kode, int idDikecualikan) throws SQLException {
        String sql = "SELECT COUNT(*) FROM koleksi WHERE kode = ? AND id_koleksi <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode == null ? "" : kode.trim());
            ps.setInt(2, idDikecualikan);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public void simpan(Koleksi data) throws SQLException {
        if (!(data instanceof Buku) && !(data instanceof Skripsi)) {
            throw new IllegalArgumentException("Jenis koleksi tidak didukung.");
        }

        String sql;
        if (data instanceof Buku) {
            sql = "INSERT INTO koleksi (kode, nama, jenis, stok, isbn, pengarang, penerbit, tahun_terbit, edisi) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        } else {
            sql = "INSERT INTO koleksi (kode, nama, jenis, stok, penulis, tahun, bidang_ilmu, pembimbing) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.getKode());
            ps.setString(2, data.getNama());
            ps.setString(3, data.getJenis());
            ps.setInt(4, data.getStok());

            if (data instanceof Buku) {
                Buku buku = (Buku) data;
                ps.setString(5, buku.getIsbn());
                ps.setString(6, buku.getPengarang());
                ps.setString(7, buku.getPenerbit());
                ps.setInt(8, buku.getTahunTerbit());
                ps.setInt(9, buku.getEdisi());
            } else {
                Skripsi skripsi = (Skripsi) data;
                ps.setString(5, skripsi.getPenulis());
                ps.setInt(6, skripsi.getTahun());
                ps.setString(7, skripsi.getBidangIlmu());
                ps.setString(8, skripsi.getPembimbing());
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
        String sql = "SELECT COUNT(*) FROM detail_peminjaman dp "
                + "JOIN peminjaman p ON p.id_peminjaman = dp.id_peminjaman "
                + "WHERE dp.id_koleksi = ? AND p.status = 'DIPINJAM'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public void ubah(Koleksi data) throws SQLException {
        if (data == null || data.getId() <= 0) {
            throw new IllegalArgumentException("ID koleksi belum valid.");
        }
        if (!(data instanceof Buku) && !(data instanceof Skripsi)) {
            throw new IllegalArgumentException("Jenis koleksi tidak didukung.");
        }

        String sql;
        if (data instanceof Buku) {
            sql = "UPDATE koleksi SET kode = ?, nama = ?, jenis = ?, stok = ?, isbn = ?, pengarang = ?, "
                    + "penerbit = ?, tahun_terbit = ?, edisi = ?, penulis = NULL, tahun = NULL, "
                    + "bidang_ilmu = NULL, pembimbing = NULL WHERE id_koleksi = ?";
        } else {
            sql = "UPDATE koleksi SET kode = ?, nama = ?, jenis = ?, stok = ?, isbn = NULL, pengarang = NULL, "
                    + "penerbit = NULL, tahun_terbit = NULL, edisi = NULL, penulis = ?, tahun = ?, "
                    + "bidang_ilmu = ?, pembimbing = ? WHERE id_koleksi = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String jenisLama;
            int stokLama;
            int pinjamanAktif;
            String sqlCek = "SELECT k.jenis, k.stok, "
                    + "(SELECT COUNT(*) FROM detail_peminjaman dp "
                    + "JOIN peminjaman p ON p.id_peminjaman = dp.id_peminjaman "
                    + "WHERE dp.id_koleksi = k.id_koleksi AND p.status = 'DIPINJAM') AS pinjaman_aktif "
                    + "FROM koleksi k WHERE k.id_koleksi = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCek)) {
                ps.setInt(1, data.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data koleksi tidak ditemukan.");
                    }
                    jenisLama = rs.getString("jenis");
                    stokLama = rs.getInt("stok");
                    pinjamanAktif = rs.getInt("pinjaman_aktif");
                }
            }
            if (pinjamanAktif > 0 && !data.getJenis().equals(jenisLama)) {
                throw new IllegalArgumentException(
                        "Jenis koleksi tidak dapat diubah karena masih dipakai pada peminjaman aktif.");
            }
            if (pinjamanAktif > 0 && data.getStok() != stokLama) {
                throw new IllegalArgumentException(
                        "Stok koleksi tidak dapat diubah selama masih ada peminjaman aktif.");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, data.getKode());
                ps.setString(2, data.getNama());
                ps.setString(3, data.getJenis());
                ps.setInt(4, data.getStok());

                if (data instanceof Buku) {
                    Buku buku = (Buku) data;
                    ps.setString(5, buku.getIsbn());
                    ps.setString(6, buku.getPengarang());
                    ps.setString(7, buku.getPenerbit());
                    ps.setInt(8, buku.getTahunTerbit());
                    ps.setInt(9, buku.getEdisi());
                    ps.setInt(10, data.getId());
                } else {
                    Skripsi skripsi = (Skripsi) data;
                    ps.setString(5, skripsi.getPenulis());
                    ps.setInt(6, skripsi.getTahun());
                    ps.setString(7, skripsi.getBidangIlmu());
                    ps.setString(8, skripsi.getPembimbing());
                    ps.setInt(9, data.getId());
                }

                int baris = ps.executeUpdate();
                if (baris == 0) {
                    throw new SQLException("Data koleksi tidak ditemukan.");
                }
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM koleksi WHERE id_koleksi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new SQLException("Data koleksi tidak ditemukan.");
            }
        }
    }

    private Koleksi bacaKoleksi(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_koleksi");
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        int stok = rs.getInt("stok");
        String jenis = rs.getString("jenis");

        if ("Buku".equals(jenis)) {
            return new Buku(id, kode, nama, stok,
                    rs.getString("isbn"),
                    rs.getString("pengarang"),
                    rs.getString("penerbit"),
                    rs.getInt("tahun_terbit"),
                    rs.getInt("edisi"));
        }
        if ("Skripsi".equals(jenis)) {
            return new Skripsi(id, kode, nama, stok,
                    rs.getString("penulis"),
                    rs.getInt("tahun"),
                    rs.getString("bidang_ilmu"),
                    rs.getString("pembimbing"));
        }
        throw new SQLException("Jenis koleksi tidak dikenal: " + jenis);
    }
}
