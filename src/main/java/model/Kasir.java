package main.java.model;

public class Kasir extends Pengguna {
    public Kasir(String nama, String username, String password) {
        super(nama, username, password);
    }

    public Kasir(int id, String nama, String username, String password) {
        super(id, nama, username, password);
    }

    @Override
    public String getPeran() {
        return "Kasir";
    }

    @Override
    public boolean bolehKelola() {
        return false;
    }

    // Kasir: password minimal 6 karakter
    @Override
    public boolean validate() {
        return dasarValid() && getPassword().length() >= 6;
    }
}
