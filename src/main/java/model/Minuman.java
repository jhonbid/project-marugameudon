package main.java.model;

public class Minuman extends Menu {
    public Minuman(String nama, int harga) {
        super(nama, harga);
    }

    public Minuman(int id, String nama, int harga) {
        super(id, nama, harga);
    }

    @Override
    public String getKategori() {
        return "Minuman";
    }

    @Override
    public String getDeskripsi() {
        return "Minuman";
    }
}
