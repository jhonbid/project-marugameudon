package main.java.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Class Pesanan: daftarMenu + daftarJumlah (ArrayList paralel, index sama) + hitung total + struk.
// Atribut id, tglWaktu, bayar, dan kasir ditambahkan untuk kebutuhan database.
// Rumus hitung dan format struk mengikuti Pesanan.java di project MarugameUdon_Kasir.
public class Pesanan {
    private int id;
    private LocalDateTime tglWaktu;
    private long bayar;
    private Kasir kasir;   // Kasir yang melayani pesanan (kolom pesanan.kasir_id)
    private ArrayList<Menu> daftarMenu = new ArrayList<>();
    private ArrayList<Integer> daftarJumlah = new ArrayList<>();

    public Pesanan() {
    }

    public Pesanan(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getTglWaktu() {
        return tglWaktu;
    }

    public void setTglWaktu(LocalDateTime tglWaktu) {
        this.tglWaktu = tglWaktu;
    }

    public long getBayar() {
        return bayar;
    }

    public void setBayar(long bayar) {
        this.bayar = bayar;
    }

    public Kasir getKasir() {
        return kasir;
    }

    public void setKasir(Kasir kasir) {
        this.kasir = kasir;
    }

    public void tambah(Menu menu, int jumlah) {
        daftarMenu.add(menu);
        daftarJumlah.add(jumlah);
    }

    public void hapus(int index) {
        daftarMenu.remove(index);
        daftarJumlah.remove(index);
    }

    public void kosongkan() {
        daftarMenu.clear();
        daftarJumlah.clear();
    }

    public boolean isEmpty() {
        return daftarMenu.isEmpty();
    }

    public int size() {
        return daftarMenu.size();
    }

    public Menu getMenu(int index) {
        return daftarMenu.get(index);
    }

    public int getJumlah(int index) {
        return daftarJumlah.get(index);
    }

    public ArrayList<Menu> getDaftarMenu() {
        return daftarMenu;
    }

    public ArrayList<Integer> getDaftarJumlah() {
        return daftarJumlah;
    }

    // Subtotal (sebelum pajak) = jumlah harga semua item
    public int hitungTotal() {
        int total = 0;
        for (int i = 0; i < daftarMenu.size(); i++) {
            total += daftarMenu.get(i).hitungHarga(daftarJumlah.get(i));
        }
        return total;
    }

    public int hitungTotalKategori(String kategori) {
        int total = 0;
        for (int i = 0; i < daftarMenu.size(); i++) {
            if (daftarMenu.get(i).getKategori().equalsIgnoreCase(kategori)) {
                total += daftarMenu.get(i).hitungHarga(daftarJumlah.get(i));
            }
        }
        return total;
    }

    public long hitungPajakBulat() {
        double pajak = 0;
        for (int i = 0; i < daftarMenu.size(); i++) {
            pajak += daftarMenu.get(i).hitungPajak(daftarJumlah.get(i));
        }
        return Math.round(pajak);
    }

    // Total yang harus dibayar = subtotal + pajak (hitungTotalBulat di project MarugameUdon_Kasir)
    public long hitungTotalBulat() {
        return hitungTotal() + hitungPajakBulat();
    }

    // Satu baris struk "label : Rp nilai" (Subtotal, TOTAL, Bayar, Kembali)
    public String baris(String label, long nilai) {
        return String.format("%-8s : Rp %,d%n", label, nilai);
    }

    public String buatStruk(long bayar) {
        long total = hitungTotalBulat();
        String s = "========= MARUGAME UDON =========\n";
        for (int i = 0; i < daftarMenu.size(); i++) {
            s += (i + 1) + ". " + daftarMenu.get(i).cetakBaris(daftarJumlah.get(i)) + "\n";
        }
        s += "---------------------------------\n";
        s += baris("Subtotal", hitungTotal());
        s += String.format("PPN %.0f%% : Rp %,d%n", Struk.PB1 * 100, hitungPajakBulat());
        s += baris("TOTAL", total);
        s += baris("Bayar", bayar);
        s += baris("Kembali", bayar - total);
        s += "=================================\n";
        s += "      Terima kasih, selamat makan!\n";
        return s;
    }

    // Simpan struk ke file (ditambahkan di akhir file). Mengembalikan false kalau gagal menulis.
    public boolean simpanStruk(String namaFile, String struk) {
        try (FileWriter fw = new FileWriter(namaFile, true)) {
            fw.write(struk);
            fw.write(System.lineSeparator());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
