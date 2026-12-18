package perpustakaan.model.pengguna;

public class Dosen extends Anggota {
    private String nidn;
    private String unit;
    private String jabatan;

    public Dosen() {
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit, String jabatan) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
        setJabatan(jabatan);
    }

    @Override
    public int getBatasPinjam() {
        return 6;
    }

    @Override
    public int getLamaPinjam() {
        return 14;
    }

    @Override
    public String getJenis() {
        return "Dosen";
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        if (nidn == null || nidn.trim().isEmpty()) {
            throw new IllegalArgumentException("NIDN tidak boleh kosong");
        }
        this.nidn = nidn.trim();
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("Unit kerja tidak boleh kosong");
        }
        this.unit = unit.trim();
    }

    public String getJabatan() {
        return jabatan;
    }

    public void setJabatan(String jabatan) {
        if (jabatan == null || jabatan.trim().isEmpty()) {
            throw new IllegalArgumentException("Jabatan tidak boleh kosong");
        }
        this.jabatan = jabatan.trim();
    }
}
