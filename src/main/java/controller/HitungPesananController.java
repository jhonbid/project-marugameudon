package main.java.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import main.java.database.MenuDAO;
import main.java.database.PesananDAO;
import main.java.model.Kasir;
import main.java.model.Menu;
import main.java.model.Pengguna;
import main.java.model.Pesanan;
import main.java.model.Struk;

// Layar Kasir: menghitung pesanan (daftarMenu + daftarJumlah), subtotal + PPN = TOTAL, lalu bayar dan simpan.
public class HitungPesananController {
    private static final String FILE_STRUK = "struk.txt";   // sama seperti project MarugameUdon_Kasir

    @FXML private ComboBox<Menu> menuComboBox;
    @FXML private TextField jumlahField;

    // Isi pesanan yang sedang dibuat (belum disimpan)
    @FXML private TableView<Integer> keranjangTable;
    @FXML private TableColumn<Integer, Integer> colNo;
    @FXML private TableColumn<Integer, String> colItemNama;
    @FXML private TableColumn<Integer, String> colItemKategori;
    @FXML private TableColumn<Integer, Integer> colItemJumlah;
    @FXML private TableColumn<Integer, String> colItemHarga;
    @FXML private TableColumn<Integer, String> colItemSubtotal;
    @FXML private Label lblSubtotal;
    @FXML private Label lblPajak;
    @FXML private Label lblTotal;
    @FXML private TextField bayarField;

    private final MenuDAO menuDAO = new MenuDAO();
    private final PesananDAO pesananDAO = new PesananDAO();
    private final Pesanan pesananBaru = new Pesanan();
    private Pengguna penggunaLogin;   // Kasir yang sedang login, dicatat di pesanan.kasir_id

    private static String rp(long nilai) {
        return String.format("Rp %,d", nilai);
    }

    @FXML
    public void initialize() {
        menuComboBox.setConverter(new StringConverter<Menu>() {
            @Override
            public String toString(Menu m) {
                return m == null ? "" : m.getNama() + " (" + m.getKategori() + ") - " + rp(m.getHarga());
            }

            @Override
            public Menu fromString(String s) {
                return null;
            }
        });
        // Daftar menu dimuat ulang tiap dropdown dibuka, supaya menu baru dari Admin langsung muncul
        menuComboBox.setOnShowing(e -> loadMenu());
        loadMenu();

        // Baris keranjang diwakili index item di pesananBaru
        colNo.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue() + 1).asObject());
        colItemNama.setCellValueFactory(cell ->
                new SimpleStringProperty(pesananBaru.getMenu(cell.getValue()).getNama()));
        colItemKategori.setCellValueFactory(cell ->
                new SimpleStringProperty(pesananBaru.getMenu(cell.getValue()).getKategori()));
        colItemJumlah.setCellValueFactory(cell ->
                new SimpleIntegerProperty(pesananBaru.getJumlah(cell.getValue())).asObject());
        colItemHarga.setCellValueFactory(cell ->
                new SimpleStringProperty(rp(pesananBaru.getMenu(cell.getValue()).getHarga())));
        colItemSubtotal.setCellValueFactory(cell -> {
            int i = cell.getValue();
            return new SimpleStringProperty(rp(pesananBaru.getMenu(i).hitungHarga(pesananBaru.getJumlah(i))));
        });

        refreshKeranjang();
    }

    // Dipanggil DashboardController setelah tab dibuka
    public void setPenggunaLogin(Pengguna pengguna) {
        this.penggunaLogin = pengguna;
    }

    private void loadMenu() {
        Menu dipilih = menuComboBox.getValue();
        menuComboBox.setItems(FXCollections.observableArrayList(menuDAO.getAllMenu()));
        if (dipilih != null) {
            for (Menu m : menuComboBox.getItems()) {
                if (m.getId() == dipilih.getId()) {
                    menuComboBox.setValue(m);
                    break;
                }
            }
        }
    }

    private void refreshKeranjang() {
        ObservableList<Integer> rows = FXCollections.observableArrayList();
        for (int i = 0; i < pesananBaru.size(); i++) {
            rows.add(i);
        }
        keranjangTable.setItems(rows);
        lblSubtotal.setText("Subtotal : " + rp(pesananBaru.hitungTotal()));
        lblPajak.setText(String.format("PPN %.0f%% : ", Struk.PB1 * 100) + rp(pesananBaru.hitungPajakBulat()));
        lblTotal.setText("TOTAL : " + rp(pesananBaru.hitungTotalBulat()));
    }

    @FXML
    private void handleTambah() {
        Menu menu = menuComboBox.getValue();
        if (menu == null) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please choose a menu!");
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(jumlahField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Jumlah must be a number!");
            return;
        }
        if (jumlah <= 0) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Jumlah must be greater than 0!");
            return;
        }
        pesananBaru.tambah(menu, jumlah);
        jumlahField.clear();
        refreshKeranjang();
    }

    @FXML
    private void handleHapusItem() {
        int index = keranjangTable.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an item in the order list to remove.");
            return;
        }
        pesananBaru.hapus(index);
        refreshKeranjang();
    }

    @FXML
    private void handleKosongkan() {
        pesananBaru.kosongkan();
        bayarField.clear();
        refreshKeranjang();
    }

    // Bayar: cek uang cukup, simpan ke database (bersama kasirnya), tampilkan struk, dan tambahkan ke struk.txt
    @FXML
    private void handleBayar() {
        if (pesananBaru.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Warning", "The order is empty!");
            return;
        }
        long bayar;
        try {
            bayar = Long.parseLong(bayarField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Bayar must be a number!");
            return;
        }
        long total = pesananBaru.hitungTotalBulat();
        if (bayar < total) {
            showAlert(Alert.AlertType.WARNING, "Warning",
                    "Uang bayar kurang. Total yang harus dibayar " + rp(total) + ".");
            return;
        }

        pesananBaru.setBayar(bayar);
        pesananBaru.setKasir(penggunaLogin instanceof Kasir ? (Kasir) penggunaLogin : null);
        if (!pesananDAO.insertPesanan(pesananBaru)) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to save record to the database.");
            return;
        }

        String struk = pesananBaru.buatStruk(bayar);
        boolean fileOk = pesananBaru.simpanStruk(FILE_STRUK, struk);

        pesananBaru.kosongkan();
        pesananBaru.setBayar(0);
        bayarField.clear();
        refreshKeranjang();

        StrukController.tampilkan(struk);
        if (!fileOk) {
            showAlert(Alert.AlertType.WARNING, "Warning",
                    "Pesanan tersimpan di database, tetapi struk gagal ditulis ke " + FILE_STRUK + ".");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
