package perpustakaan.model.laporan;

public class RekapAnggota {
    private int idAnggota;
    private String jenis;
    private String nama;
    private int jumlahTransaksi;
    private int totalKoleksi;
    private int totalDenda;

    public RekapAnggota() {
    }

    public RekapAnggota(int idAnggota, String jenis, String nama, int jumlahTransaksi, int totalKoleksi,
            int totalDenda) {
        this.idAnggota = idAnggota;
        this.jenis = jenis;
        this.nama = nama;
        this.jumlahTransaksi = jumlahTransaksi;
        this.totalKoleksi = totalKoleksi;
        this.totalDenda = totalDenda;
    }

    public int getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(int idAnggota) {
        this.idAnggota = idAnggota;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public void setJumlahTransaksi(int jumlahTransaksi) {
        this.jumlahTransaksi = jumlahTransaksi;
    }

    public int getTotalKoleksi() {
        return totalKoleksi;
    }

    public void setTotalKoleksi(int totalKoleksi) {
        this.totalKoleksi = totalKoleksi;
    }

    public int getTotalDenda() {
        return totalDenda;
    }

    public void setTotalDenda(int totalDenda) {
        this.totalDenda = totalDenda;
    }
}
