package main.java.controller;

import main.java.database.MenuDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import main.java.model.Lauk;
import main.java.model.Menu;
import main.java.model.Minuman;
import main.java.model.PaketTempura;
import main.java.model.Tempura;
import main.java.model.Udon;

public class MenuTableController {
    @FXML private TextField namaField;
    @FXML private ComboBox<String> kategoriComboBox;
    @FXML private TextField hargaField;
    @FXML private Label lblBonus;
    @FXML private TextField bonusField;
    @FXML private Label lblJumlahBonus;
    @FXML private TextField jumlahBonusField;

    @FXML private TableView<Menu> menuTable;
    @FXML private TableColumn<Menu, Integer> colId;
    @FXML private TableColumn<Menu, String> colNama;
    @FXML private TableColumn<Menu, String> colKategori;
    @FXML private TableColumn<Menu, Integer> colHarga;
    @FXML private TableColumn<Menu, String> colLainnya;

    private final MenuDAO menuDAO = new MenuDAO();
    private ObservableList<Menu> menuList;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colKategori.setCellValueFactory(new PropertyValueFactory<>("kategori"));
        colHarga.setCellValueFactory(new PropertyValueFactory<>("harga"));
        colLainnya.setCellValueFactory(cell -> {
            Menu m = cell.getValue();
            String info = "";
            if (m instanceof PaketTempura) {
                PaketTempura p = (PaketTempura) m;
                info = "Bonus: " + p.getBonus() + ", Jumlah Bonus: " + p.getJumlahBonus();
            }
            return new SimpleStringProperty(info);
        });

        // Field Bonus/Jumlah Bonus hanya untuk PaketTempura
        for (Control c : new Control[]{lblBonus, bonusField, lblJumlahBonus, jumlahBonusField}) {
            c.managedProperty().bind(c.visibleProperty());
        }
        kategoriComboBox.valueProperty().addListener((obs, oldValue, newValue) -> updateKategoriFields());
        updateKategoriFields();

        menuTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                fillForm(newValue);
            } else {
                clearForm();
            }
        });

        loadMenuData();
    }

    public void loadMenuData() {
        menuList = FXCollections.observableArrayList(menuDAO.getAllMenu());
        menuTable.setItems(menuList);
    }

    private void updateKategoriFields() {
        boolean isPaket = "PaketTempura".equals(kategoriComboBox.getValue());
        lblBonus.setVisible(isPaket);
        bonusField.setVisible(isPaket);
        lblJumlahBonus.setVisible(isPaket);
        jumlahBonusField.setVisible(isPaket);
    }

    private void fillForm(Menu m) {
        namaField.setText(m.getNama());
        kategoriComboBox.setValue(m.getKategori());
        kategoriComboBox.setDisable(true);   // kategori tidak bisa diganti karena beda tabel (udon/lauk/tempura/...)
        hargaField.setText(String.valueOf(m.getHarga()));
        if (m instanceof PaketTempura) {
            bonusField.setText(((PaketTempura) m).getBonus());
            jumlahBonusField.setText(String.valueOf(((PaketTempura) m).getJumlahBonus()));
        } else {
            bonusField.clear();
            jumlahBonusField.clear();
        }
    }

    // Mengembalikan null (dan menampilkan alert) jika input tidak valid
    private Menu buildMenuFromForm(int id) {
        if (namaField.getText() == null || namaField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Nama cannot be empty!");
            return null;
        }
        int harga;
        try {
            harga = Integer.parseInt(hargaField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Harga must be a number!");
            return null;
        }

        String nama = namaField.getText().trim();
        String kategori = kategoriComboBox.getValue();

        if ("Udon".equals(kategori)) {
            return new Udon(id, nama, harga);
        } else if ("Lauk".equals(kategori)) {
            return new Lauk(id, nama, harga);
        } else if ("Minuman".equals(kategori)) {
            return new Minuman(id, nama, harga);
        } else if ("Tempura".equals(kategori)) {
            return new Tempura(id, nama, harga);
        }

        // PaketTempura
        if (bonusField.getText() == null || bonusField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Bonus cannot be empty!");
            return null;
        }
        int jumlahBonus;
        try {
            jumlahBonus = Integer.parseInt(jumlahBonusField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Warning", "Jumlah Bonus must be a number!");
            return null;
        }
        return new PaketTempura(id, nama, harga, bonusField.getText().trim(), jumlahBonus);
    }

    @FXML
    private void handleSubmit() {
        Menu menu = buildMenuFromForm(0);
        if (menu == null) {
            return;
        }
        if (menuDAO.insertMenu(menu)) {
            menuList.add(menu);
            clearForm();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to save record to the database.");
        }
    }

    @FXML
    private void handleUpdate() {
        Menu selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a row in the table to update.");
            return;
        }
        Menu updated = buildMenuFromForm(selected.getId());
        if (updated == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to update this record?", ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait();
        if (confirmation.getResult() == ButtonType.YES) {
            if (menuDAO.updateMenu(updated)) {
                menuTable.getSelectionModel().clearSelection();
                loadMenuData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Record updated successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update record to the database.");
            }
        }
    }

    @FXML
    private void handleDelete() {
        Menu selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a row in the table to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this record?", ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait();
        if (confirmation.getResult() == ButtonType.YES) {
            if (menuDAO.deleteMenu(selected.getId())) {
                menuTable.getItems().remove(selected);
                menuTable.getSelectionModel().clearSelection();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Record deleted successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete record from the database.");
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearForm() {
        namaField.clear();
        kategoriComboBox.setDisable(false);
        kategoriComboBox.setValue("Udon");
        hargaField.clear();
        bonusField.clear();
        jumlahBonusField.clear();
    }
}
