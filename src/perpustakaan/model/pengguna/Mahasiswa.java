package perpustakaan.model.pengguna;

public class Mahasiswa extends Anggota {
    private String nim;
    private String prodi;
    private int angkatan;

    public Mahasiswa() {
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi, int angkatan) {
        super(id, nama, noHp);
        setNim(nim);
        setProdi(prodi);
        setAngkatan(angkatan);
    }

    @Override
    public int getBatasPinjam() {
        return 3;
    }

    @Override
    public int getLamaPinjam() {
        return 7;
    }

    @Override
    public String getJenis() {
        return "Mahasiswa";
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong");
        }
        this.nim = nim.trim();
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.trim().isEmpty()) {
            throw new IllegalArgumentException("Program studi tidak boleh kosong");
        }
        this.prodi = prodi.trim();
    }

    public int getAngkatan() {
        return angkatan;
    }

    public void setAngkatan(int angkatan) {
        if (angkatan < 1900 || angkatan > 2100) {
            throw new IllegalArgumentException("Angkatan tidak masuk akal");
        }
        this.angkatan = angkatan;
    }
}
