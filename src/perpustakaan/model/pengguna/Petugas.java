package perpustakaan.model.pengguna;

public class Petugas {
    private int id;
    private String username;
    private String password;
    private String nama;

    public Petugas() {
    }

    public Petugas(int id, String username, String password, String nama) {
        setId(id);
        setUsername(username);
        setPassword(password);
        setNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("ID petugas tidak boleh negatif");
        }
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password tidak boleh kosong");
        }
        this.password = password;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama petugas tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    @Override
    public String toString() {
        return nama + " (" + username + ")";
    }
}
