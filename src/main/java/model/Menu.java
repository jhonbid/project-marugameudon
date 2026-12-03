package main.java.model;

// Class Menu (abstract) implements Struk. Atribut id ditambahkan untuk kebutuhan database
// (sama seperti Perangkat/Person di project MVCGUI_FXML).
public abstract class Menu implements Struk {
    private int id;
    private String nama;
    private int harga;

    public Menu(String nama, int harga) {
        this(0, nama, harga);
    }

    public Menu(int id, String nama, int harga) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public String getNama() {
        return nama;
    }

    public String getNama(String catatan) {
        return catatan + nama;
    }

    public int getHarga() {
        return harga;
    }

    public int hitungHarga(int jumlah) {
        return harga * jumlah;
    }

    public double hitungPajak(int jumlah) {
        return hitungHarga(jumlah) * PB1;
    }

    public String rp(long nilai) {
        return String.format("Rp %,d", nilai);
    }

    @Override
    public String cetakBaris(int jumlah) {
        return getNama() + " (" + getDeskripsi() + ")\n   "
                + jumlah + " x " + rp(harga) + " = " + rp(hitungHarga(jumlah));
    }

    public abstract String getKategori();

    public abstract String getDeskripsi();
}
