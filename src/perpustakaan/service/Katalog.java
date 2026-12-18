package perpustakaan.service;

import java.util.ArrayList;
import java.util.List;

import perpustakaan.model.koleksi.Koleksi;

public class Katalog {
    private final List<Koleksi> daftarKoleksi = new ArrayList<>();

    public void tambah(Koleksi koleksi) {
        if (koleksi == null) {
            throw new IllegalArgumentException("Koleksi tidak boleh kosong");
        }
        daftarKoleksi.add(koleksi);
    }

    public List<Koleksi> cari(String kataKunci) {
        return cari(kataKunci, null);
    }

    public List<Koleksi> cari(String kataKunci, String jenis) {
        String kunci = kataKunci == null ? "" : kataKunci.toLowerCase();
        List<Koleksi> hasil = new ArrayList<>();
        for (Koleksi koleksi : daftarKoleksi) {
            boolean cocokKunci = koleksi.getKode().toLowerCase().contains(kunci)
                    || koleksi.getNama().toLowerCase().contains(kunci);
            boolean cocokJenis = jenis == null || koleksi.getJenis().equalsIgnoreCase(jenis);
            if (cocokKunci && cocokJenis) {
                hasil.add(koleksi);
            }
        }
        return hasil;
    }
}
