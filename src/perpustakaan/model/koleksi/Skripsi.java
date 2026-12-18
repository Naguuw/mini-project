package perpustakaan.model.koleksi;

public class Skripsi extends Koleksi {
    private static final int DENDA_PER_HARI = 3500;

    private String penulis;
    private int tahun;
    private String bidangIlmu;
    private String pembimbing;

    public Skripsi() {
    }

    public Skripsi(int id, String kode, String nama, int stok,
                   String penulis, int tahun, String bidangIlmu, String pembimbing) {
        super(id, kode, nama, stok);
        setPenulis(penulis);
        setTahun(tahun);
        setBidangIlmu(bidangIlmu);
        setPembimbing(pembimbing);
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
        return "Skripsi";
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        if (penulis == null || penulis.trim().isEmpty()) {
            throw new IllegalArgumentException("Penulis skripsi tidak boleh kosong");
        }
        this.penulis = penulis.trim();
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        if (tahun < 1900 || tahun > 2100) {
            throw new IllegalArgumentException("Tahun skripsi tidak masuk akal");
        }
        this.tahun = tahun;
    }

    public String getBidangIlmu() {
        return bidangIlmu;
    }

    public void setBidangIlmu(String bidangIlmu) {
        if (bidangIlmu == null || bidangIlmu.trim().isEmpty()) {
            throw new IllegalArgumentException("Bidang ilmu tidak boleh kosong");
        }
        this.bidangIlmu = bidangIlmu.trim();
    }

    public String getPembimbing() {
        return pembimbing;
    }

    public void setPembimbing(String pembimbing) {
        if (pembimbing == null || pembimbing.trim().isEmpty()) {
            throw new IllegalArgumentException("Pembimbing tidak boleh kosong");
        }
        this.pembimbing = pembimbing.trim();
    }
}
