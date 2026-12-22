package perpustakaan.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;
import perpustakaan.model.peminjaman.StatusPeminjaman;

public final class InfoPeminjaman {
    private InfoPeminjaman() {
    }

    public static LocalDate jatuhTempo(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Data peminjaman tidak boleh kosong.");
        }
        return peminjaman.getTanggal().plusDays(peminjaman.getAnggota().getLamaPinjam());
    }

    public static int hariTerlambat(Peminjaman peminjaman, LocalDate tanggalKembali) {
        if (tanggalKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong.");
        }
        long selisih = ChronoUnit.DAYS.between(jatuhTempo(peminjaman), tanggalKembali);
        return selisih > 0 ? (int) selisih : 0;
    }

    public static String statusTampil(Peminjaman peminjaman, LocalDate hariIni) {
        if (peminjaman == null || peminjaman.getStatus() == null) {
            return "-";
        }
        if (peminjaman.getStatus() == StatusPeminjaman.DIKEMBALIKAN) {
            return "Dikembalikan";
        }
        int terlambat = hariTerlambat(peminjaman, hariIni);
        if (terlambat > 0) {
            return "Dipinjam, terlambat " + terlambat + " hari";
        }
        return "Dipinjam";
    }

    public static int estimasiDenda(Peminjaman peminjaman, LocalDate tanggalKembali) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Data peminjaman tidak boleh kosong.");
        }
        if (peminjaman.getStatus() == StatusPeminjaman.DIKEMBALIKAN) {
            int total = 0;
            for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
                total += detail.getDenda();
            }
            return total;
        }
        int terlambat = hariTerlambat(peminjaman, tanggalKembali);
        int total = 0;
        for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
            total += detail.getKoleksi().hitungDenda(terlambat, detail.getJumlah());
        }
        return total;
    }
}
