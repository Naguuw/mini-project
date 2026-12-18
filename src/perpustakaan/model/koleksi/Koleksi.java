package perpustakaan.model.koleksi;

public abstract class Koleksi {
    private int id;
    private String kode;
    private String nama;
    private int stok;

    public Koleksi() {
    }

    public Koleksi(int id, String kode, String nama, int stok) {
        setId(id);
        setKode(kode);
        setNama(nama);
        setStok(stok);
    }

    public abstract int hitungDenda(int hariTerlambat, int jumlah);

    public abstract String getJenis();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID koleksi tidak boleh negatif");
        }
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode koleksi tidak boleh kosong");
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama koleksi tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pinjam harus lebih dari 0");
        }
        if (jumlah > stok) {
            throw new IllegalArgumentException("Stok " + nama + " tidak cukup (tersedia " + stok + ")");
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah kembali harus lebih dari 0");
        }
        stok += jumlah;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
