package perpustakaan.util;

public final class KesalahanIsian {
    private final String field;
    private final String pesan;

    public KesalahanIsian(String field, String pesan) {
        this.field = field;
        this.pesan = pesan;
    }

    public String getField() {
        return field;
    }

    public String getPesan() {
        return pesan;
    }
}
