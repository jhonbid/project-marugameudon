package main.java.model;

public class Tempura extends Menu {
    public Tempura(String nama, int harga) {
        super(nama, harga);
    }

    public Tempura(int id, String nama, int harga) {
        super(id, nama, harga);
    }

    @Override
    public String getKategori() {
        return "Tempura";
    }

    @Override
    public String getDeskripsi() {
        return "Tempura";
    }
}
