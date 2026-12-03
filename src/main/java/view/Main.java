package main.java.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import main.java.controller.DashboardController;
import main.java.model.Pengguna;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        showLogin(primaryStage);
    }

    public static void showLogin(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(Main.class.getResource("/main/resources/login_form.fxml"));
        stage.setScene(new Scene(root));
        stage.setTitle("Marugame Udon - Login");
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    public static void showDashboard(Stage stage, Pengguna pengguna) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/main/resources/main_window.fxml"));
        Parent root = loader.load();
        DashboardController controller = loader.getController();
        controller.setPenggunaLogin(pengguna);
        stage.setScene(new Scene(root, 1000, 650));
        stage.setTitle("Marugame Udon");
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
