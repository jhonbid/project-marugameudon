package main.java.model;

public class Lauk extends Menu {
    public Lauk(String nama, int harga) {
        super(nama, harga);
    }

    public Lauk(int id, String nama, int harga) {
        super(id, nama, harga);
    }

    @Override
    public String getKategori() {
        return "Lauk";
    }

    @Override
    public String getDeskripsi() {
        return "Lauk";
    }
}
