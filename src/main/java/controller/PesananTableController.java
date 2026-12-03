package main.java.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import main.java.database.PesananDAO;
import main.java.model.Pesanan;

import java.time.format.DateTimeFormatter;

// Layar Admin (Manage Pesanan): melihat semua pesanan yang masuk, melihat struknya, dan menghapus pesanan.
public class PesananTableController {
    @FXML private TableView<Pesanan> pesananTable;
    @FXML private TableColumn<Pesanan, Integer> colId;
    @FXML private TableColumn<Pesanan, String> colWaktu;
    @FXML private TableColumn<Pesanan, String> colMenu;
    @FXML private TableColumn<Pesanan, String> colTotal;
    @FXML private TableColumn<Pesanan, String> colBayar;
    @FXML private TableColumn<Pesanan, String> colKembali;
    @FXML private TableColumn<Pesanan, String> colKasir;

    private final PesananDAO pesananDAO = new PesananDAO();
    private ObservableList<Pesanan> pesananList;

    private static String rp(long nilai) {
        return String.format("Rp %,d", nilai);
    }

    @FXML
    public void initialize() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colWaktu.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTglWaktu() == null ? "" : cell.getValue().getTglWaktu().format(format)));
        colMenu.setCellValueFactory(cell -> {
            Pesanan p = cell.getValue();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < p.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(p.getMenu(i).getNama()).append(" x").append(p.getJumlah(i));
            }
            return new SimpleStringProperty(sb.toString());
        });
        colTotal.setCellValueFactory(cell -> new SimpleStringProperty(rp(cell.getValue().hitungTotalBulat())));
        // bayar = 0 untuk pesanan lama hasil upgrade database (uang bayar waktu itu tidak tercatat)
        colBayar.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getBayar() == 0 ? "-" : rp(cell.getValue().getBayar())));
        colKembali.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getBayar() == 0 ? "-"
                        : rp(cell.getValue().getBayar() - cell.getValue().hitungTotalBulat())));
        colKasir.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getKasir() == null ? "-" : cell.getValue().getKasir().getNama()));

        loadPesananData();
    }

    public void loadPesananData() {
        pesananList = FXCollections.observableArrayList(pesananDAO.getAllPesanan());
        pesananTable.setItems(pesananList);
    }

    @FXML
    private void handleRefresh() {
        loadPesananData();
    }

    @FXML
    private void handleLihatStruk() {
        Pesanan selected = pesananTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a row in the table to view its receipt.");
            return;
        }
        if (selected.getBayar() == 0) {
            showAlert(Alert.AlertType.INFORMATION, "Info",
                    "Uang bayar pesanan ini tidak tercatat (pesanan dari versi database sebelumnya), jadi struk tidak bisa dibuat.");
            return;
        }
        StrukController.tampilkan(selected.buatStruk(selected.getBayar()));
    }

    @FXML
    private void handleDelete() {
        Pesanan selected = pesananTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a row in the table to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this record?", ButtonType.YES, ButtonType.NO);
        confirmation.showAndWait();
        if (confirmation.getResult() == ButtonType.YES) {
            if (pesananDAO.deletePesanan(selected.getId())) {
                pesananTable.getItems().remove(selected);
                pesananTable.getSelectionModel().clearSelection();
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
}
