package perpustakaan.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

import perpustakaan.dao.LaporanDao;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.model.laporan.RekapAnggota;
import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;

public class LaporanService {
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final PeminjamanDao peminjamanDao;
    private final LaporanDao laporanDao;

    public LaporanService() {
        this(new PeminjamanDao(), new LaporanDao());
    }

    public LaporanService(PeminjamanDao peminjamanDao, LaporanDao laporanDao) {
        this.peminjamanDao = peminjamanDao;
        this.laporanDao = laporanDao;
    }

    public List<String> daftarNomorPeminjaman() throws SQLException {
        List<String> nomor = new ArrayList<>();
        for (Peminjaman peminjaman : peminjamanDao.cariSemua()) {
            nomor.add(peminjaman.getNoPeminjaman());
        }
        return nomor;
    }

    public Peminjaman buktiPeminjaman(String nomor) throws SQLException {
        if (nomor == null || nomor.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor peminjaman wajib diisi.");
        }
        return peminjamanDao.cariByNomor(nomor.trim());
    }

    public LocalDate parseTanggal(String teks, String label) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        try {
            return LocalDate.parse(teks.trim(), FORMAT_TANGGAL);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " harus memakai format dd-MM-yyyy yang valid.");
        }
    }

    public List<RekapAnggota> rekapPeriode(String tanggalAwal, String tanggalAkhir) throws SQLException {
        LocalDate awal = parseTanggal(tanggalAwal, "Tanggal awal");
        LocalDate akhir = parseTanggal(tanggalAkhir, "Tanggal akhir");
        return rekapPeriode(awal, akhir);
    }

    public List<RekapAnggota> rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null) {
            throw new IllegalArgumentException("Tanggal awal wajib diisi.");
        }
        if (akhir == null) {
            throw new IllegalArgumentException("Tanggal akhir wajib diisi.");
        }
        if (awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        return laporanDao.rekapPeriode(awal, akhir);
    }

    public static int totalTransaksi(List<RekapAnggota> daftar) {
        int total = 0;
        for (RekapAnggota rekap : daftar) {
            total += rekap.getJumlahTransaksi();
        }
        return total;
    }

    public static int totalKoleksi(List<RekapAnggota> daftar) {
        int total = 0;
        for (RekapAnggota rekap : daftar) {
            total += rekap.getTotalKoleksi();
        }
        return total;
    }

    public static int totalDenda(List<RekapAnggota> daftar) {
        int total = 0;
        for (RekapAnggota rekap : daftar) {
            total += rekap.getTotalDenda();
        }
        return total;
    }

    public static int totalDendaTersimpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            return 0;
        }
        int total = 0;
        for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
            total += detail.getDenda();
        }
        return total;
    }
}
