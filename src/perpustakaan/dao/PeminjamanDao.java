package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import perpustakaan.database.DatabaseConnection;
import perpustakaan.model.koleksi.Buku;
import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.koleksi.Skripsi;
import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;
import perpustakaan.model.peminjaman.StatusPeminjaman;
import perpustakaan.model.pengguna.Anggota;
import perpustakaan.model.pengguna.Dosen;
import perpustakaan.model.pengguna.Mahasiswa;
import perpustakaan.model.pengguna.Petugas;

public class PeminjamanDao {
    private static final String SELECT_HEADER =
            "SELECT p.id_peminjaman, p.no_peminjaman, p.tanggal, p.status, "
            + "a.id_anggota, a.jenis AS a_jenis, a.nama AS a_nama, a.no_hp AS a_no_hp, "
            + "a.nim AS a_nim, a.prodi AS a_prodi, a.angkatan AS a_angkatan, "
            + "a.nidn AS a_nidn, a.unit AS a_unit, a.jabatan AS a_jabatan, "
            + "pt.id_petugas, pt.username, pt.password, pt.nama AS pt_nama "
            + "FROM peminjaman p "
            + "JOIN anggota a ON a.id_anggota = p.id_anggota "
            + "JOIN petugas pt ON pt.id_petugas = p.id_petugas ";

    public List<Peminjaman> cariSemua() throws SQLException {
        List<Peminjaman> daftar = new ArrayList<>();
        String sql = SELECT_HEADER + "ORDER BY p.tanggal DESC, p.id_peminjaman DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(bacaHeader(rs));
            }
            lampirkanDetail(conn, daftar);
        }
        return daftar;
    }

    public List<Peminjaman> cari(String kataKunci) throws SQLException {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return cariSemua();
        }

        List<Peminjaman> daftar = new ArrayList<>();
        String sql = SELECT_HEADER
                + "WHERE p.no_peminjaman LIKE ? OR a.nama LIKE ? "
                + "ORDER BY p.tanggal DESC, p.id_peminjaman DESC";
        String pola = "%" + kataKunci.trim() + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(bacaHeader(rs));
                }
            }
            lampirkanDetail(conn, daftar);
        }
        return daftar;
    }

    public Peminjaman cariById(int id) throws SQLException {
        return cariSatu(SELECT_HEADER + "WHERE p.id_peminjaman = ?", ps -> ps.setInt(1, id));
    }

    public Peminjaman cariByNomor(String nomor) throws SQLException {
        if (nomor == null || nomor.trim().isEmpty()) {
            return null;
        }
        return cariSatu(SELECT_HEADER + "WHERE p.no_peminjaman = ?", ps -> ps.setString(1, nomor.trim()));
    }

    private Peminjaman cariSatu(String sql, PengisiParameter pengisi) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            pengisi.isi(ps);

            List<Peminjaman> daftar = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    daftar.add(bacaHeader(rs));
                }
            }
            if (daftar.isEmpty()) {
                return null;
            }
            lampirkanDetail(conn, daftar);
            return daftar.get(0);
        }
    }

    public String nomorBerikutnya(LocalDate tanggal) throws SQLException {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal peminjaman tidak boleh kosong.");
        }

        String prefix = "PJM-" + tanggal.getYear() + "-";
        int terbesar = 0;
        String sql = "SELECT no_peminjaman FROM peminjaman WHERE no_peminjaman LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nomor = rs.getString(1);
                    if (nomor == null || !nomor.startsWith(prefix)) {
                        continue;
                    }
                    try {
                        int urutan = Integer.parseInt(nomor.substring(prefix.length()));
                        if (urutan > terbesar) {
                            terbesar = urutan;
                        }
                    } catch (NumberFormatException e) {
                        // Abaikan nomor lama yang formatnya tidak sesuai.
                    }
                }
            }
        }
        return String.format("%s%03d", prefix, terbesar + 1);
    }

    public int totalKoleksiDipinjam(int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(dp.jumlah), 0) "
                + "FROM detail_peminjaman dp "
                + "JOIN peminjaman p ON p.id_peminjaman = dp.id_peminjaman "
                + "WHERE p.id_anggota = ? AND p.status = 'DIPINJAM'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void simpanPinjam(Peminjaman data) throws SQLException {
        if (data == null) {
            throw new IllegalArgumentException("Data peminjaman tidak boleh kosong.");
        }

        String sqlHeader = "INSERT INTO peminjaman (no_peminjaman, tanggal, id_anggota, id_petugas, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_peminjaman (id_peminjaman, id_koleksi, jumlah, tgl_kembali, denda) "
                + "VALUES (?, ?, ?, NULL, 0)";
        String sqlKurangiStok = "UPDATE koleksi SET stok = stok - ? WHERE id_koleksi = ? AND stok >= ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idPeminjaman;
                try (PreparedStatement ps = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, data.getNoPeminjaman());
                    ps.setDate(2, Date.valueOf(data.getTanggal()));
                    ps.setInt(3, data.getAnggota().getId());
                    ps.setInt(4, data.getPetugas().getId());
                    ps.setString(5, data.getStatus().name());
                    ps.executeUpdate();

                    try (ResultSet kunci = ps.getGeneratedKeys()) {
                        if (!kunci.next()) {
                            throw new SQLException("Gagal mengambil ID peminjaman baru.");
                        }
                        idPeminjaman = kunci.getInt(1);
                    }
                }

                data.setId(idPeminjaman);
                for (DetailPeminjaman detail : data.getDaftarDetail()) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlDetail, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, idPeminjaman);
                        ps.setInt(2, detail.getKoleksi().getId());
                        ps.setInt(3, detail.getJumlah());
                        ps.executeUpdate();

                        try (ResultSet kunci = ps.getGeneratedKeys()) {
                            if (kunci.next()) {
                                detail.setId(kunci.getInt(1));
                            }
                        }
                    }

                    try (PreparedStatement ps = conn.prepareStatement(sqlKurangiStok)) {
                        ps.setInt(1, detail.getJumlah());
                        ps.setInt(2, detail.getKoleksi().getId());
                        ps.setInt(3, detail.getJumlah());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Stok " + detail.getKoleksi().getNama() + " tidak cukup.");
                        }
                    }
                }

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                batalkan(conn, e);
                throw e;
            } finally {
                kembalikanAutoCommit(conn);
            }
        }
    }

    public void simpanPengembalian(Peminjaman data) throws SQLException {
        if (data == null || data.getId() <= 0) {
            throw new IllegalArgumentException("ID peminjaman belum valid.");
        }
        if (data.getDaftarDetail().isEmpty()) {
            throw new SQLException("Detail peminjaman tidak ditemukan.");
        }

        String sqlStatus = "UPDATE peminjaman SET status = ? WHERE id_peminjaman = ? AND status = ?";
        String sqlDetail = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? "
                + "WHERE id_detail = ? AND id_peminjaman = ?";
        String sqlTambahStok = "UPDATE koleksi SET stok = stok + ? WHERE id_koleksi = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlStatus)) {
                    ps.setString(1, StatusPeminjaman.DIKEMBALIKAN.name());
                    ps.setInt(2, data.getId());
                    ps.setString(3, StatusPeminjaman.DIPINJAM.name());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Transaksi tidak ditemukan atau sudah dikembalikan.");
                    }
                }

                for (DetailPeminjaman detail : data.getDaftarDetail()) {
                    if (detail.getTglKembali() == null) {
                        throw new SQLException("Tanggal kembali detail belum diisi.");
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                        ps.setDate(1, Date.valueOf(detail.getTglKembali()));
                        ps.setInt(2, detail.getDenda());
                        ps.setInt(3, detail.getId());
                        ps.setInt(4, data.getId());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Detail peminjaman tidak ditemukan.");
                        }
                    }

                    try (PreparedStatement ps = conn.prepareStatement(sqlTambahStok)) {
                        ps.setInt(1, detail.getJumlah());
                        ps.setInt(2, detail.getKoleksi().getId());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Koleksi tidak ditemukan.");
                        }
                    }
                }

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                batalkan(conn, e);
                throw e;
            } finally {
                kembalikanAutoCommit(conn);
            }
        }
    }

    private void lampirkanDetail(Connection conn, List<Peminjaman> daftar) throws SQLException {
        if (daftar.isEmpty()) {
            return;
        }

        Map<Integer, Peminjaman> peta = new HashMap<>();
        for (Peminjaman peminjaman : daftar) {
            peta.put(peminjaman.getId(), peminjaman);
        }

        final int ukuranBatch = 500;
        String sql = "SELECT dp.id_detail, dp.id_peminjaman, dp.jumlah, dp.tgl_kembali, dp.denda, "
                + "k.id_koleksi, k.kode, k.nama, k.jenis, k.stok, k.isbn, k.pengarang, k.penerbit, "
                + "k.tahun_terbit, k.edisi, k.penulis, k.tahun, k.bidang_ilmu, k.pembimbing "
                + "FROM detail_peminjaman dp "
                + "JOIN koleksi k ON k.id_koleksi = dp.id_koleksi "
                + "WHERE dp.id_peminjaman IN (";
        String sql2 = ") ORDER BY dp.id_detail";

        for (int mulai = 0; mulai < daftar.size(); mulai += ukuranBatch) {
            int selesai = Math.min(mulai + ukuranBatch, daftar.size());
            int jumlah = selesai - mulai;
            StringBuilder sqlBatch = new StringBuilder(sql);
            for (int i = 0; i < jumlah; i++) {
                if (i > 0) {
                    sqlBatch.append(", ");
                }
                sqlBatch.append("?");
            }
            sqlBatch.append(sql2);

            try (PreparedStatement ps = conn.prepareStatement(sqlBatch.toString())) {
                for (int i = 0; i < jumlah; i++) {
                    ps.setInt(i + 1, daftar.get(mulai + i).getId());
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Peminjaman peminjaman = peta.get(rs.getInt("id_peminjaman"));
                        if (peminjaman != null) {
                            peminjaman.tambahDetail(bacaDetail(rs));
                        }
                    }
                }
            }
        }
    }

    private Peminjaman bacaHeader(ResultSet rs) throws SQLException {
        Peminjaman peminjaman = new Peminjaman();
        peminjaman.setId(rs.getInt("id_peminjaman"));
        peminjaman.setNoPeminjaman(rs.getString("no_peminjaman"));
        peminjaman.setTanggal(rs.getDate("tanggal").toLocalDate());

        int idAnggota = rs.getInt("id_anggota");
        String jenis = rs.getString("a_jenis");
        Anggota anggota;
        if ("Mahasiswa".equals(jenis)) {
            anggota = new Mahasiswa(idAnggota,
                    rs.getString("a_nama"),
                    rs.getString("a_no_hp"),
                    rs.getString("a_nim"),
                    rs.getString("a_prodi"),
                    rs.getInt("a_angkatan"));
        } else if ("Dosen".equals(jenis)) {
            anggota = new Dosen(idAnggota,
                    rs.getString("a_nama"),
                    rs.getString("a_no_hp"),
                    rs.getString("a_nidn"),
                    rs.getString("a_unit"),
                    rs.getString("a_jabatan"));
        } else {
            throw new SQLException("Jenis anggota tidak dikenal: " + jenis);
        }

        Petugas petugas = new Petugas(
                rs.getInt("id_petugas"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("pt_nama"));

        peminjaman.setAnggota(anggota);
        peminjaman.setPetugas(petugas);
        peminjaman.setStatus(StatusPeminjaman.valueOf(rs.getString("status")));
        return peminjaman;
    }

    private DetailPeminjaman bacaDetail(ResultSet rs) throws SQLException {
        Koleksi koleksi = bacaKoleksi(rs);
        DetailPeminjaman detail = new DetailPeminjaman(koleksi, rs.getInt("jumlah"));
        detail.setId(rs.getInt("id_detail"));

        Date tanggalKembali = rs.getDate("tgl_kembali");
        if (tanggalKembali != null) {
            detail.setTglKembali(tanggalKembali.toLocalDate());
        }
        detail.setDenda(rs.getInt("denda"));
        return detail;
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

    private void batalkan(Connection conn, Exception penyebab) {
        try {
            conn.rollback();
        } catch (SQLException rollbackError) {
            penyebab.addSuppressed(rollbackError);
        }
    }

    private void kembalikanAutoCommit(Connection conn) {
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignored) {
            // Koneksi akan ditutup oleh try-with-resources.
        }
    }

    @FunctionalInterface
    private interface PengisiParameter {
        void isi(PreparedStatement ps) throws SQLException;
    }
}
