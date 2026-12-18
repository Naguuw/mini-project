package perpustakaan.model.koleksi;

public class Buku extends Koleksi {
    private static final int DENDA_PER_HARI = 1000;

    private String isbn;
    private String pengarang;
    private String penerbit;
    private int tahunTerbit;
    private int edisi;

    public Buku() {
    }

    public Buku(int id, String kode, String nama, int stok,
                String isbn, String pengarang, String penerbit, int tahunTerbit, int edisi) {
        super(id, kode, nama, stok);
        setIsbn(isbn);
        setPengarang(pengarang);
        setPenerbit(penerbit);
        setTahunTerbit(tahunTerbit);
        setEdisi(edisi);
    }

    @Override
    public int hitungDenda(int hariTerlambat, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah koleksi harus lebih dari 0");
        }
        if (hariTerlambat <= 0) {
            return 0;
        }
        return hariTerlambat * jumlah * DENDA_PER_HARI;
    }

    @Override
    public String getJenis() {
        return "Buku";
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN tidak boleh kosong");
        }
        this.isbn = isbn.trim();
    }

    public String getPengarang() {
        return pengarang;
    }

    public void setPengarang(String pengarang) {
        if (pengarang == null || pengarang.trim().isEmpty()) {
            throw new IllegalArgumentException("Pengarang buku tidak boleh kosong");
        }
        this.pengarang = pengarang.trim();
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        if (penerbit == null || penerbit.trim().isEmpty()) {
            throw new IllegalArgumentException("Penerbit buku tidak boleh kosong");
        }
        this.penerbit = penerbit.trim();
    }

    public int getTahunTerbit() {
        return tahunTerbit;
    }

    public void setTahunTerbit(int tahunTerbit) {
        if (tahunTerbit < 1900 || tahunTerbit > 2100) {
            throw new IllegalArgumentException("Tahun terbit tidak masuk akal");
        }
        this.tahunTerbit = tahunTerbit;
    }

    public int getEdisi() {
        return edisi;
    }

    public void setEdisi(int edisi) {
        if (edisi < 1) {
            throw new IllegalArgumentException("Edisi minimal 1");
        }
        this.edisi = edisi;
    }
}
