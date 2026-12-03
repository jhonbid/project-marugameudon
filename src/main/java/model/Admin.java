package main.java.model;

public class Admin extends Pengguna {
    public Admin(String nama, String username, String password) {
        super(nama, username, password);
    }

    public Admin(int id, String nama, String username, String password) {
        super(id, nama, username, password);
    }

    @Override
    public String getPeran() {
        return "Admin";
    }

    @Override
    public boolean bolehKelola() {
        return true;
    }

    // Admin: password minimal 8 karakter
    @Override
    public boolean validate() {
        return dasarValid() && getPassword().length() >= 8;
    }
}
