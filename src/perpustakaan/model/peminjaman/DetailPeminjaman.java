package perpustakaan.model.peminjaman;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import perpustakaan.model.koleksi.Koleksi;

public class DetailPeminjaman {
    private int id;
    private Koleksi koleksi;
    private int jumlah;
    private LocalDate tglKembali;
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Koleksi koleksi, int jumlah) {
        setKoleksi(koleksi);
        setJumlah(jumlah);
    }

    public int hitungDenda(LocalDate tanggalPinjam, int lamaPinjam) {
        if (tanggalPinjam == null) {
            throw new IllegalArgumentException("Tanggal pinjam tidak boleh kosong");
        }
        int hariTerlambat = getHariTerlambat(tanggalPinjam, lamaPinjam);
        denda = koleksi.hitungDenda(hariTerlambat, jumlah);
        return denda;
    }

    public int getHariTerlambat(LocalDate tanggalPinjam, int lamaPinjam) {
        if (tglKembali == null) {
            return 0;
        }
        LocalDate jatuhTempo = tanggalPinjam.plusDays(lamaPinjam);
        long selisih = ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
        return selisih > 0 ? (int) selisih : 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID detail tidak boleh negatif");
        }
        this.id = id;
    }

    public Koleksi getKoleksi() {
        return koleksi;
    }

    public void setKoleksi(Koleksi koleksi) {
        if (koleksi == null) {
            throw new IllegalArgumentException("Koleksi tidak boleh kosong");
        }
        this.koleksi = koleksi;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah koleksi harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public int getDenda() {
        return denda;
    }

    public void setDenda(int denda) {
        if (denda < 0) {
            throw new IllegalArgumentException("Denda tidak boleh negatif");
        }
        this.denda = denda;
    }
}
