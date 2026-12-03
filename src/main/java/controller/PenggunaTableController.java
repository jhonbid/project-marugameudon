package main.java.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import main.java.database.PenggunaDAO;
import main.java.model.Admin;
import main.java.model.Kasir;
import main.java.model.Pengguna;

public class PenggunaTableController {
    @FXML private TextField namaField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> peranComboBox;

    @FXML private TableView<Pengguna> penggunaTable;
    @FXML private TableColumn<Pengguna, Integer> colId;
    @FXML private TableColumn<Pengguna, String> colNama;
    @FXML private TableColumn<Pengguna, String> colUsername;
    @FXML private TableColumn<Pengguna, String> colPeran;

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private ObservableList<Pengguna> penggunaList;
    private Pengguna penggunaLogin;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colPeran.setCellValueFactory(new PropertyValueFactory<>("peran"));

        penggunaTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                fillForm(newValue);
            } else {
                clearForm();
            }
        });

        loadPenggunaData();
    }

    public void setPenggunaLogin(Pengguna pengguna) {
        this.penggunaLogin = pengguna;
    }

    public void loadPenggunaData() {
        penggunaList = FXCollections.observableArrayList(penggunaDAO.getAllPengguna());
        penggunaTable.setItems(penggunaList);
    }

    private void fillForm(Pengguna p) {
        namaField.setText(p.getNama());
        usernameField.setText(p.getUsername());
        passwordField.setText(p.getPassword());
        peranComboBox.setValue(p.getPeran());
    }

    private boolean isSelf(Pengguna p) {
        return penggunaLogin != null && penggunaLogin.getId() == p.getId();
    }

    // Peran dari combo box menentukan subclass yang dibuat (Admin atau Kasir)
    private Pengguna buildPenggunaFromForm(int id) {
        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if ("Admin".equals(peranComboBox.getValue())) {
            return new Admin(id, nama, username, password);
        }
        return new Kasir(id, nama, username, password);
    }

    // validate() dari subclass + cek username belum dipakai pengguna lain
    private boolean isFormValid(Pengguna pengguna) {
        if (!pengguna.validate()) {
            String aturan = (pengguna instanceof Admin) ? "at least 8" : "at least 6";
            showAlert(Alert.AlertType.WARNING, "Invalid " + pengguna.getPeran(),
                    "Name cannot be empty.\n" +
                    "Username: 3-30 characters (letters, digits, underscore).\n" +
                    "Password: " + aturan + " characters.");
            return false;
        }
        for (Pengguna lain : penggunaList) {
            if (lain.getId() != pengguna.getId() && lain.getUsername().equals(pengguna.getUsername())) {
                showAlert(Alert.AlertType.WARNING, "Warning", "Username is already used by another user.");
                return false;
            }
        }
        return true;
    }

    @FXML
    private void handleSubmit() {
        Pengguna pengguna = buildPenggunaFromForm(0);
        if (!isFormValid(pengguna)) {
            return;
        }
        if (penggunaDAO.insertPengguna(pengguna)) {
            penggunaList.add(pengguna);
            clearForm();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to save record to the database.");
        }
    }

    @FXML
    private void handleUpdate() {
        Pengguna selected = penggunaTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a row in the table to update.");
            return;
        }
        Pengguna updated = buildPenggunaFromForm(selected.getId());
        if (isSelf(selected) && !updated.getPeran().equals(selected.getPeran())) {
            showAlert(Alert.AlertType.WARNING, "Warning", "You cannot change the role of the account you are logged in with.");
            return;
        }
        if (!isFormValid(updated)) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to update this record?", ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait();
        if (confirmation.getResult() == ButtonType.YES) {
            if (penggunaDAO.updatePengguna(updated)) {
                penggunaTable.getSelectionModel().clearSelection();
                loadPenggunaData();
                clearForm();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Record updated successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update record to the database.");
            }
        }
    }

    @FXML
    private void handleDelete() {
        Pengguna selected = penggunaTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a row in the table to delete.");
            return;
        }
        if (isSelf(selected)) {
            showAlert(Alert.AlertType.WARNING, "Warning", "You cannot delete the account you are logged in with.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this record?", ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait();
        if (confirmation.getResult() == ButtonType.YES) {
            if (penggunaDAO.deletePengguna(selected.getId())) {
                penggunaTable.getItems().remove(selected);
                penggunaTable.getSelectionModel().clearSelection();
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
        usernameField.clear();
        passwordField.clear();
        peranComboBox.setValue("Kasir");
    }
}
