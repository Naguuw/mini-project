package perpustakaan.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import perpustakaan.dao.KoleksiDao;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;
import perpustakaan.model.peminjaman.StatusPeminjaman;

public class PeminjamanService {
    private final PeminjamanDao peminjamanDao;
    private final KoleksiDao koleksiDao;

    public PeminjamanService() {
        this(new PeminjamanDao(), new KoleksiDao());
    }

    public PeminjamanService(PeminjamanDao peminjamanDao, KoleksiDao koleksiDao) {
        this.peminjamanDao = peminjamanDao;
        this.koleksiDao = koleksiDao;
    }

    public List<Peminjaman> cariSemua() throws SQLException {
        return peminjamanDao.cariSemua();
    }

    public List<Peminjaman> cari(String kataKunci) throws SQLException {
        return peminjamanDao.cari(kataKunci);
    }

    public Peminjaman cariById(int id) throws SQLException {
        return peminjamanDao.cariById(id);
    }

    public int totalKoleksiDipinjam(int idAnggota) throws SQLException {
        return peminjamanDao.totalKoleksiDipinjam(idAnggota);
    }

    public Peminjaman simpanPinjam(Peminjaman data) throws SQLException {
        if (data == null) {
            throw new IllegalArgumentException("Data peminjaman tidak boleh kosong.");
        }
        if (data.getAnggota() == null) {
            throw new IllegalArgumentException("Anggota wajib dipilih.");
        }
        if (data.getPetugas() == null) {
            throw new IllegalArgumentException("Petugas tidak boleh kosong.");
        }
        if (data.getTanggal() == null) {
            throw new IllegalArgumentException("Tanggal pinjam tidak boleh kosong.");
        }

        List<DetailPeminjaman> daftarDetail = data.getDaftarDetail();
        if (daftarDetail.isEmpty()) {
            throw new IllegalArgumentException("Detail peminjaman belum diisi.");
        }

        int totalBaru = 0;
        Set<Integer> idKoleksi = new HashSet<>();
        for (DetailPeminjaman detail : daftarDetail) {
            Koleksi pilihan = detail.getKoleksi();
            if (pilihan == null || pilihan.getId() <= 0) {
                throw new IllegalArgumentException("Koleksi tidak valid.");
            }
            if (!idKoleksi.add(pilihan.getId())) {
                throw new IllegalArgumentException("Koleksi yang sama sudah ada dalam daftar detail.");
            }

            Koleksi terbaru = koleksiDao.cariById(pilihan.getId());
            if (terbaru == null) {
                throw new IllegalArgumentException("Koleksi tidak ditemukan.");
            }
            if (detail.getJumlah() > terbaru.getStok()) {
                throw new IllegalArgumentException("Stok " + terbaru.getNama()
                        + " tidak cukup (tersedia " + terbaru.getStok() + ").");
            }
            detail.setKoleksi(terbaru);
            totalBaru += detail.getJumlah();
        }

        int aktif = peminjamanDao.totalKoleksiDipinjam(data.getAnggota().getId());
        int batas = data.getAnggota().getBatasPinjam();
        if (aktif + totalBaru > batas) {
            throw new IllegalArgumentException("Batas pinjam " + data.getAnggota().getJenis()
                    + " adalah " + batas + " koleksi. Saat ini terpinjam " + aktif + " koleksi.");
        }

        final int maksPercobaan = 3;
        for (int percobaan = 1; percobaan <= maksPercobaan; percobaan++) {
            data.setNoPeminjaman(peminjamanDao.nomorBerikutnya(data.getTanggal()));
            try {
                peminjamanDao.simpanPinjam(data);
                return data;
            } catch (SQLException e) {
                if (!nomorPeminjamanBentrok(e) || percobaan == maksPercobaan) {
                    throw e;
                }
            }
        }
        throw new SQLException("Gagal menyimpan peminjaman karena nomor peminjaman bentrok.");
    }

    private boolean nomorPeminjamanBentrok(SQLException e) {
        for (SQLException galat = e; galat != null; galat = galat.getNextException()) {
            if (galat.getErrorCode() == 2627 || galat.getErrorCode() == 2601) {
                return true;
            }
        }
        return false;
    }

    public int kembalikan(int idPeminjaman, LocalDate tanggalKembali) throws SQLException {
        if (tanggalKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong.");
        }

        Peminjaman data = peminjamanDao.cariById(idPeminjaman);
        if (data == null) {
            throw new IllegalArgumentException("Data peminjaman tidak ditemukan.");
        }
        if (data.getStatus() != StatusPeminjaman.DIPINJAM) {
            throw new IllegalArgumentException("Peminjaman ini sudah dikembalikan.");
        }

        data.kembalikan(tanggalKembali);
        int totalDenda = data.getTotalDenda();
        peminjamanDao.simpanPengembalian(data);
        return totalDenda;
    }
}
