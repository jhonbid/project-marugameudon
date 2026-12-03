package main.java.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import main.java.model.Pengguna;
import main.java.view.Main;

import java.io.IOException;

public class DashboardController {
    @FXML private TabPane tabPane;
    @FXML private Label lblGreeting;
    // Menu Admin
    @FXML private Button btnManageMenu;
    @FXML private Button btnManagePesanan;
    @FXML private Button btnManagePengguna;
    // Menu Kasir
    @FXML private Button btnHitungPesanan;
    @FXML private Button btnCetakStruk;

    private Pengguna penggunaLogin;

    // Dipanggil Main setelah login berhasil. Admin dan Kasir mendapat menu yang berbeda.
    public void setPenggunaLogin(Pengguna pengguna) {
        this.penggunaLogin = pengguna;
        lblGreeting.setText("Hi, " + pengguna.getNama() + " (" + pengguna.getPeran() + ")");
        boolean admin = pengguna.bolehKelola();
        for (Button b : new Button[]{btnManageMenu, btnManagePesanan, btnManagePengguna}) {
            b.setVisible(admin);
            b.setManaged(admin);
        }
        for (Button b : new Button[]{btnHitungPesanan, btnCetakStruk}) {
            b.setVisible(!admin);
            b.setManaged(!admin);
        }
    }

    private boolean isAdmin() {
        return penggunaLogin != null && penggunaLogin.bolehKelola();
    }

    private boolean isKasir() {
        return penggunaLogin != null && !penggunaLogin.bolehKelola();
    }

    // ---- Menu Admin ----
    @FXML
    private void handleManageMenu() {
        if (isAdmin()) {
            openTab("Manage Menu", "/main/resources/menu_table.fxml");
        }
    }

    @FXML
    private void handleManagePesanan() {
        if (isAdmin()) {
            openTab("Manage Pesanan", "/main/resources/pesanan_table.fxml");
        }
    }

    @FXML
    private void handleManagePengguna() {
        if (isAdmin()) {
            openTab("Manage Pengguna", "/main/resources/pengguna_table.fxml");
        }
    }

    // ---- Menu Kasir ----
    @FXML
    private void handleHitungPesanan() {
        if (isKasir()) {
            openTab("Hitung Pesanan", "/main/resources/hitung_pesanan.fxml");
        }
    }

    @FXML
    private void handleCetakStruk() {
        if (isKasir()) {
            openTab("Cetak Struk", "/main/resources/cetak_struk.fxml");
        }
    }

    @FXML
    private void handleLogout() {
        try {
            Stage stage = (Stage) tabPane.getScene().getWindow();
            Main.showLogin(stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Satu tab per menu: kalau tab sudah terbuka, cukup dipilih
    private void openTab(String title, String fxmlFile) {
        for (Tab tab : tabPane.getTabs()) {
            if (title.equals(tab.getText())) {
                tabPane.getSelectionModel().select(tab);
                return;
            }
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Node content = loader.load();

            // Teruskan pengguna yang sedang login ke controller yang membutuhkannya
            Object controller = loader.getController();
            if (controller instanceof HitungPesananController) {
                ((HitungPesananController) controller).setPenggunaLogin(penggunaLogin);
            } else if (controller instanceof PenggunaTableController) {
                ((PenggunaTableController) controller).setPenggunaLogin(penggunaLogin);
            }

            Tab tab = new Tab(title, content);
            tabPane.getTabs().add(tab);
            tabPane.getSelectionModel().select(tab);
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to open " + title);
            alert.showAndWait();
        }
    }
}
