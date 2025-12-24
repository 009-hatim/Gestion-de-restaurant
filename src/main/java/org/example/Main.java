package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Charger l'écran de navigation principal
        Parent root = FXMLLoader.load(getClass().getResource("/view/main-navigation.fxml"));

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setTitle("RestManager - Gestion de Restaurant");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}