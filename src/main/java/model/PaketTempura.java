package main.java.model;

// PaketTempura extends Tempura (sesuai class diagram), atribut: bonus, jumlahBonus
public class PaketTempura extends Tempura {
    private String bonus;
    private int jumlahBonus;

    public PaketTempura(String nama, int harga, String bonus, int jumlahBonus) {
        super(nama, harga);
        this.bonus = bonus;
        this.jumlahBonus = jumlahBonus;
    }

    public PaketTempura(int id, String nama, int harga, String bonus, int jumlahBonus) {
        super(id, nama, harga);
        this.bonus = bonus;
        this.jumlahBonus = jumlahBonus;
    }

    public String getBonus() {
        return bonus;
    }

    public void setBonus(String bonus) {
        this.bonus = bonus;
    }

    public int getJumlahBonus() {
        return jumlahBonus;
    }

    public void setJumlahBonus(int jumlahBonus) {
        this.jumlahBonus = jumlahBonus;
    }

    @Override
    public String getKategori() {
        return "PaketTempura";
    }

    @Override
    public String getDeskripsi() {
        return "Paket tempura, bonus " + jumlahBonus + " " + bonus;
    }

    @Override
    public String cetakBaris(int jumlah) {
        return super.cetakBaris(jumlah) + "\n   Bonus: " + jumlahBonus + " " + bonus;
    }
}
