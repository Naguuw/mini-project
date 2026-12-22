package perpustakaan.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ValidasiAnggota {
    private ValidasiAnggota() {
    }

    public static List<KesalahanIsian> periksa(String jenis, Map<String, String> isian) {
        List<KesalahanIsian> daftar = new ArrayList<>();
        periksaTeks(daftar, isian, "nama", "Nama anggota tidak boleh kosong");
        periksaTeks(daftar, isian, "noHp", "No. HP anggota tidak boleh kosong");

        if ("Dosen".equals(jenis)) {
            periksaTeks(daftar, isian, "nidn", "NIDN tidak boleh kosong");
            periksaTeks(daftar, isian, "unit", "Unit kerja tidak boleh kosong");
            periksaTeks(daftar, isian, "jabatan", "Jabatan tidak boleh kosong");
        } else {
            periksaTeks(daftar, isian, "nim", "NIM tidak boleh kosong");
            periksaTeks(daftar, isian, "prodi", "Program studi tidak boleh kosong");
            periksaAngkatan(daftar, isian);
        }
        return daftar;
    }

    private static void periksaTeks(List<KesalahanIsian> daftar, Map<String, String> isian,
            String field, String pesanKosong) {
        if (nilai(isian, field).isEmpty()) {
            daftar.add(new KesalahanIsian(field, pesanKosong));
        }
    }

    private static void periksaAngkatan(List<KesalahanIsian> daftar, Map<String, String> isian) {
        String teks = nilai(isian, "angkatan");
        int angkatan;
        try {
            angkatan = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            daftar.add(new KesalahanIsian("angkatan", "Angkatan harus berupa angka."));
            return;
        }
        if (angkatan < 1900 || angkatan > 2100) {
            daftar.add(new KesalahanIsian("angkatan", "Angkatan tidak masuk akal"));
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
