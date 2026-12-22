package perpustakaan.model.peminjaman;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.pengguna.Anggota;
import perpustakaan.model.pengguna.Petugas;

public class Peminjaman {
    private int id;
    private String noPeminjaman;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private StatusPeminjaman status;
    private final List<DetailPeminjaman> daftarDetail = new ArrayList<>();

    public Peminjaman() {
        this.status = StatusPeminjaman.DIPINJAM;
    }

    public Peminjaman(String noPeminjaman, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        setNoPeminjaman(noPeminjaman);
        setTanggal(tanggal);
        setAnggota(anggota);
        setPetugas(petugas);
        this.status = StatusPeminjaman.DIPINJAM;
    }

    public void tambahDetail(Koleksi koleksi, int jumlah) {
        daftarDetail.add(new DetailPeminjaman(koleksi, jumlah));
    }

    public void tambahDetail(DetailPeminjaman detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail peminjaman tidak boleh kosong");
        }
        daftarDetail.add(detail);
    }

    public void kembalikan(LocalDate tanggalKembali) {
        if (tanggalKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong");
        }
        if (tanggalKembali.isBefore(tanggal)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam");
        }
        for (DetailPeminjaman detail : daftarDetail) {
            detail.setTglKembali(tanggalKembali);
            detail.hitungDenda(tanggal, anggota.getLamaPinjam());
        }
        this.status = StatusPeminjaman.DIKEMBALIKAN;
    }

    public int getTotalDenda() {
        int total = 0;
        if (status == StatusPeminjaman.DIKEMBALIKAN) {
            for (DetailPeminjaman detail : daftarDetail) {
                total += detail.getDenda();
            }
            return total;
        }
        for (DetailPeminjaman detail : daftarDetail) {
            total += detail.hitungDenda(tanggal, anggota.getLamaPinjam());
        }
        return total;
    }

    public int getTotalKoleksi() {
        int total = 0;
        for (DetailPeminjaman detail : daftarDetail) {
            total += detail.getJumlah();
        }
        return total;
    }

    public List<DetailPeminjaman> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID peminjaman tidak boleh negatif");
        }
        this.id = id;
    }

    public String getNoPeminjaman() {
        return noPeminjaman;
    }

    public void setNoPeminjaman(String noPeminjaman) {
        if (noPeminjaman == null || noPeminjaman.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor peminjaman tidak boleh kosong");
        }
        this.noPeminjaman = noPeminjaman.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal pinjam tidak boleh kosong");
        }
        this.tanggal = tanggal;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota tidak boleh kosong");
        }
        this.anggota = anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas tidak boleh kosong");
        }
        this.petugas = petugas;
    }

    public StatusPeminjaman getStatus() {
        return status;
    }

    public void setStatus(StatusPeminjaman status) {
        if (status == null) {
            throw new IllegalArgumentException("Status peminjaman tidak boleh kosong");
        }
        this.status = status;
    }
}
