package perpustakaan.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ValidasiKoleksi {
    private ValidasiKoleksi() {
    }

    public static List<KesalahanIsian> periksa(String jenis, Map<String, String> isian) {
        List<KesalahanIsian> daftar = new ArrayList<>();
        periksaTeks(daftar, isian, "kode", "Kode koleksi tidak boleh kosong");
        periksaTeks(daftar, isian, "nama", "Nama koleksi tidak boleh kosong");
        periksaStok(daftar, isian);

        if ("Skripsi".equals(jenis)) {
            periksaTeks(daftar, isian, "penulis", "Penulis skripsi tidak boleh kosong");
            periksaTahun(daftar, isian, "tahun", "Tahun harus berupa angka.",
                    "Tahun skripsi tidak masuk akal");
            periksaTeks(daftar, isian, "bidangIlmu", "Bidang ilmu tidak boleh kosong");
            periksaTeks(daftar, isian, "pembimbing", "Pembimbing tidak boleh kosong");
        } else {
            periksaTeks(daftar, isian, "isbn", "ISBN tidak boleh kosong");
            periksaTeks(daftar, isian, "pengarang", "Pengarang buku tidak boleh kosong");
            periksaTeks(daftar, isian, "penerbit", "Penerbit buku tidak boleh kosong");
            periksaTahun(daftar, isian, "tahunTerbit", "Tahun terbit harus berupa angka.",
                    "Tahun terbit tidak masuk akal");
            periksaEdisi(daftar, isian);
        }
        return daftar;
    }

    private static void periksaTeks(List<KesalahanIsian> daftar, Map<String, String> isian,
            String field, String pesanKosong) {
        if (nilai(isian, field).isEmpty()) {
            daftar.add(new KesalahanIsian(field, pesanKosong));
        }
    }

    private static void periksaStok(List<KesalahanIsian> daftar, Map<String, String> isian) {
        String teks = nilai(isian, "stok");
        int stok;
        try {
            stok = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            daftar.add(new KesalahanIsian("stok", "Stok harus berupa angka."));
            return;
        }
        if (stok < 0) {
            daftar.add(new KesalahanIsian("stok", "Stok tidak boleh negatif"));
        }
    }

    private static void periksaTahun(List<KesalahanIsian> daftar, Map<String, String> isian,
            String field, String pesanAngka, String pesanRentang) {
        String teks = nilai(isian, field);
        int tahun;
        try {
            tahun = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            daftar.add(new KesalahanIsian(field, pesanAngka));
            return;
        }
        if (tahun < 1900 || tahun > 2100) {
            daftar.add(new KesalahanIsian(field, pesanRentang));
        }
    }

    private static void periksaEdisi(List<KesalahanIsian> daftar, Map<String, String> isian) {
        String teks = nilai(isian, "edisi");
        int edisi;
        try {
            edisi = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            daftar.add(new KesalahanIsian("edisi", "Edisi harus berupa angka."));
            return;
        }
        if (edisi < 1) {
            daftar.add(new KesalahanIsian("edisi", "Edisi minimal 1"));
        }
    }

    private static String nilai(Map<String, String> isian, String field) {
        if (isian == null) {
            return "";
        }
        String nilai = isian.get(field);
        return nilai == null ? "" : nilai.trim();
    }
}
