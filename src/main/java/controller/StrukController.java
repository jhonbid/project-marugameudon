package main.java.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

// Controller untuk tampilan struk (struk.fxml). Isi struk dibuat oleh Pesanan.buatStruk(...)
public class StrukController {
    @FXML private TextArea strukArea;

    // Buka jendela struk. Dipakai oleh Hitung Pesanan, Cetak Struk, dan Manage Pesanan.
    public static void tampilkan(String struk) {
        try {
            FXMLLoader loader = new FXMLLoader(StrukController.class.getResource("/main/resources/struk.fxml"));
            Parent root = loader.load();
            StrukController controller = loader.getController();
            controller.setStruk(struk);

            Stage stage = new Stage();
            stage.setTitle("Struk");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Failed to open the receipt window.").showAndWait();
        }
    }

    public void setStruk(String struk) {
        strukArea.setText(struk);
    }

    @FXML
    private void handleTutup() {
        ((Stage) strukArea.getScene().getWindow()).close();
    }
}
