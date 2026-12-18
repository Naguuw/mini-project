package perpustakaan.view;

import java.time.LocalDate;
import java.util.List;

import perpustakaan.model.koleksi.Buku;
import perpustakaan.model.koleksi.Koleksi;
import perpustakaan.model.koleksi.Skripsi;
import perpustakaan.model.peminjaman.DetailPeminjaman;
import perpustakaan.model.peminjaman.Peminjaman;
import perpustakaan.model.pengguna.Anggota;
import perpustakaan.model.pengguna.Dosen;
import perpustakaan.model.pengguna.Mahasiswa;
import perpustakaan.model.pengguna.Petugas;
import perpustakaan.service.Katalog;

public class DemoPerpustakaan {
    public void jalankan() {
        Mahasiswa mahasiswa = new Mahasiswa(1, "Nadia Kusuma", "081377845210",
                "202410012", "Teknologi Informasi", 2024);
        Dosen dosen = new Dosen(2, "Dr. Hendra Wijaya", "081255690812",
                "0015088702", "Prodi Informatika", "Lektor Kepala");
        Petugas petugas = new Petugas(1, "loket01", "sari2026", "Sari Oktaviani");

        System.out.println("=== ATURAN PINJAM ANGGOTA ===");
        Anggota[] daftarAnggota = {mahasiswa, dosen};
        for (Anggota anggota : daftarAnggota) {
            System.out.println(anggota.getJenis() + " - " + anggota.getNama()
                    + ": maksimal " + anggota.getBatasPinjam() + " koleksi, "
                    + anggota.getLamaPinjam() + " hari");
        }
        System.out.println();

        Buku bukuRekayasa = new Buku(1, "BK-101", "Dasar Rekayasa Perangkat Lunak", 5,
                "9786021234567", "Rizky Ananda", "Pustaka Nusantara", 2022, 2);
        Buku bukuJaringan = new Buku(2, "BK-102", "Jaringan Komputer Terapan", 4,
                "9786027654321", "Dwi Cahyani", "Media Informatika", 2024, 1);
        Skripsi skripsi = new Skripsi(3, "SK-201",
                "Klasifikasi Buku Perpustakaan Menggunakan Metode Naive Bayes", 2,
                "Intan Permatasari", 2024, "Informatika", "Dr. Bambang Setiawan");

        System.out.println("=== DAFTAR KOLEKSI ===");
        Koleksi[] daftarKoleksi = {bukuRekayasa, bukuJaringan, skripsi};
        for (Koleksi koleksi : daftarKoleksi) {
            System.out.println(koleksi.getKode() + " - " + koleksi.getNama()
                    + " (" + koleksi.getJenis() + "), stok " + koleksi.getStok()
                    + ", denda 3 hari: " + rupiah(koleksi.hitungDenda(3, 1)));
        }
        System.out.println();

        Katalog katalog = new Katalog();
        katalog.tambah(bukuRekayasa);
        katalog.tambah(bukuJaringan);
        katalog.tambah(skripsi);

        System.out.println("=== PENCARIAN KOLEKSI ===");
        tampilkanPencarian("Cari 'komputer'", katalog.cari("komputer"));
        tampilkanPencarian("Cari 'buku' jenis Skripsi", katalog.cari("buku", "Skripsi"));
        System.out.println();

        LocalDate tanggalPinjam = LocalDate.of(2026, 12, 1);
        Peminjaman peminjaman = new Peminjaman("PJM-2026-101", tanggalPinjam, mahasiswa, petugas);
        peminjaman.tambahDetail(bukuRekayasa, 2);
        peminjaman.tambahDetail(skripsi, 1);

        System.out.println("=== PEMINJAMAN MAHASISWA ===");
        System.out.println("No. Peminjaman: " + peminjaman.getNoPeminjaman());
        System.out.println("Anggota: " + peminjaman.getAnggota().getNama());
        System.out.println("Tanggal Pinjam: " + tanggalPinjam);
        System.out.println("Jatuh Tempo: " + tanggalPinjam.plusDays(mahasiswa.getLamaPinjam()));
        System.out.println("Total Koleksi: " + peminjaman.getTotalKoleksi());
        for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
            System.out.println("- " + detail.getKoleksi().getNama()
                    + " x" + detail.getJumlah());
        }

        LocalDate tanggalKembali = LocalDate.of(2026, 12, 11);
        peminjaman.kembalikan(tanggalKembali);
        System.out.println("Tanggal Kembali: " + tanggalKembali + " (terlambat 3 hari)");
        System.out.println("Status: " + peminjaman.getStatus().getLabel());
        System.out.println("Total Denda: " + rupiah(peminjaman.getTotalDenda()));
        System.out.println();

        Peminjaman peminjamanDosen = new Peminjaman("PJM-2026-102", tanggalPinjam, dosen, petugas);
        peminjamanDosen.tambahDetail(bukuJaringan, 1);
        peminjamanDosen.kembalikan(LocalDate.of(2026, 12, 17));

        System.out.println("=== PEMINJAMAN DOSEN ===");
        System.out.println("Anggota: " + peminjamanDosen.getAnggota().getNama());
        System.out.println("Jatuh Tempo: " + tanggalPinjam.plusDays(dosen.getLamaPinjam()));
        System.out.println("Tanggal Kembali: " + peminjamanDosen.getDaftarDetail().get(0).getTglKembali());
        System.out.println("Total Denda: " + rupiah(peminjamanDosen.getTotalDenda()));
        System.out.println();

        System.out.println("=== VALIDASI DATA ===");
        try {
            bukuRekayasa.setStok(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Stok negatif ditolak: " + e.getMessage());
        }
        try {
            bukuRekayasa.setIsbn("  ");
        } catch (IllegalArgumentException e) {
            System.out.println("ISBN kosong ditolak: " + e.getMessage());
        }
        try {
            new Mahasiswa(0, "   ", "08123", "202410013", "Teknologi Informasi", 2024);
        } catch (IllegalArgumentException e) {
            System.out.println("Nama kosong ditolak: " + e.getMessage());
        }

        System.out.println();
        System.out.println("Selesai");
    }

    private static void tampilkanPencarian(String label, List<Koleksi> hasil) {
        System.out.print(label + ": ");
        if (hasil.isEmpty()) {
            System.out.println("tidak ada hasil");
            return;
        }
        for (int i = 0; i < hasil.size(); i++) {
            if (i > 0) {
                System.out.print(", ");
            }
            System.out.print(hasil.get(i).getNama());
        }
        System.out.println();
    }

    private static String rupiah(int nominal) {
        return "Rp" + String.format("%,d", nominal).replace(',', '.');
    }
}
