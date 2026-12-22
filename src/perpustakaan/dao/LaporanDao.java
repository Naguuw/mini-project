package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.database.DatabaseConnection;
import perpustakaan.model.laporan.RekapAnggota;

public class LaporanDao {
    public List<RekapAnggota> rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Periode rekap wajib diisi.");
        }

        String sql = "SELECT a.id_anggota, a.jenis, a.nama, "
                + "COUNT(DISTINCT p.id_peminjaman) AS jumlah_transaksi, "
                + "COALESCE(SUM(dp.jumlah), 0) AS total_koleksi, "
                + "COALESCE(SUM(dp.denda), 0) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "JOIN detail_peminjaman dp ON dp.id_peminjaman = p.id_peminjaman "
                + "JOIN koleksi k ON k.id_koleksi = dp.id_koleksi "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id_anggota, a.jenis, a.nama "
                + "ORDER BY total_koleksi DESC, a.nama ASC";

        List<RekapAnggota> daftar = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new RekapAnggota(
                            rs.getInt("id_anggota"),
                            rs.getString("jenis"),
                            rs.getString("nama"),
                            rs.getInt("jumlah_transaksi"),
                            rs.getInt("total_koleksi"),
                            rs.getInt("total_denda")));
                }
            }
        }
        return daftar;
    }
}
