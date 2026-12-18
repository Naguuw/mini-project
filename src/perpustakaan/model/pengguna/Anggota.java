package perpustakaan.model.pengguna;

public abstract class Anggota {
    private int id;
    private String nama;
    private String noHp;

    public Anggota() {
    }

    public Anggota(int id, String nama, String noHp) {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
    }

    public abstract int getBatasPinjam();

    public abstract int getLamaPinjam();

    public abstract String getJenis();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID anggota tidak boleh negatif");
        }
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama anggota tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.trim().isEmpty()) {
            throw new IllegalArgumentException("No. HP anggota tidak boleh kosong");
        }
        this.noHp = noHp.trim();
    }

    @Override
    public String toString() {
        return getJenis() + " - " + nama;
    }
}
