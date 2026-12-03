package main.java.model;

public class Udon extends Menu {
    public Udon(String nama, int harga) {
        super(nama, harga);
    }

    public Udon(int id, String nama, int harga) {
        super(id, nama, harga);
    }

    @Override
    public String getKategori() {
        return "Udon";
    }

    @Override
    public String getDeskripsi() {
        return "Udon";
    }
}
