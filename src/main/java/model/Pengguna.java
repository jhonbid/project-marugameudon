package main.java.model;

// Abstract class Pengguna: parent dari Admin dan Kasir (pola sama seperti Person -> Seller/Buyer di materi).
// Atribut id ditambahkan untuk primary key database.
public abstract class Pengguna {
    private int id;
    private String nama;
    private String username;
    private String password;

    public Pengguna(String nama, String username, String password) {
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    public Pengguna(int id, String nama, String username, String password) {
        this(nama, username, password);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Pemeriksaan dasar yang sama untuk semua pengguna: nama terisi, username 3-30 huruf/angka/underscore, password terisi
    protected boolean dasarValid() {
        return nama != null && !nama.trim().isEmpty()
                && username != null && username.matches("\\w{3,30}")
                && password != null && !password.isEmpty();
    }

    // Peran pengguna: "Admin" atau "Kasir" (disimpan di kolom pengguna.peran)
    public abstract String getPeran();

    // true = Admin (menu Manage Menu/Pesanan/Pengguna). false = Kasir (menu Hitung Pesanan dan Cetak Struk)
    public abstract boolean bolehKelola();

    // Aturan validasi data pengguna, diisi oleh masing-masing subclass
    public abstract boolean validate();
}
