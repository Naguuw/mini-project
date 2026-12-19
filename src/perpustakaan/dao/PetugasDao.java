package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.database.DatabaseConnection;
import perpustakaan.model.pengguna.Petugas;

public class PetugasDao implements Dao<Petugas> {

    @Override
    public List<Petugas> cariSemua() throws SQLException {
        List<Petugas> daftar = new ArrayList<>();
        String sql = "SELECT id_petugas, username, password, nama FROM petugas ORDER BY nama";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(bacaPetugas(rs));
            }
        }
        return daftar;
    }

    public Petugas cariByUsername(String username) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT id_petugas, username, password, nama FROM petugas WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return bacaPetugas(rs);
                }
                return null;
            }
        }
    }

    @Override
    public Petugas cariById(int id) throws SQLException {
        String sql = "SELECT id_petugas, username, password, nama FROM petugas WHERE id_petugas = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return bacaPetugas(rs);
                }
                return null;
            }
        }
    }

    @Override
    public void simpan(Petugas data) throws SQLException {
        String sql = "INSERT INTO petugas (username, password, nama) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiData(ps, data);
            ps.executeUpdate();

            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    data.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Petugas data) throws SQLException {
        String sql = "UPDATE petugas SET username = ?, password = ?, nama = ? WHERE id_petugas = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiData(ps, data);
            ps.setInt(4, data.getId());

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new SQLException("Data petugas tidak ditemukan.");
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM petugas WHERE id_petugas = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            int baris = ps.executeUpdate();
            if (baris == 0) {
                throw new SQLException("Data petugas tidak ditemukan.");
            }
        }
    }

    private Petugas bacaPetugas(ResultSet rs) throws SQLException {
        return new Petugas(
                rs.getInt("id_petugas"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("nama"));
    }

    private void isiData(PreparedStatement ps, Petugas data) throws SQLException {
        ps.setString(1, data.getUsername());
        ps.setString(2, data.getPassword());
        ps.setString(3, data.getNama());
    }
}
