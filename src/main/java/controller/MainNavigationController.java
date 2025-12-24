package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.io.IOException;

public class MainNavigationController {

    @FXML
    private BorderPane mainPane;

    @FXML
    private Label lblStatus;

    @FXML
    private void showMenuView() {
        loadView("/view/menu-view.fxml");
        if (lblStatus != null) {
            lblStatus.setText("Vue: Gestion du menu");
        }
    }

    @FXML
    private void showTablesView() {
        loadView("/view/tables-view.fxml");
        if (lblStatus != null) {
            lblStatus.setText("Vue: Salle des tables");
        }
    }

    @FXML
    private void showKitchenView() {
        loadView("/view/kitchen-view.fxml");
        if (lblStatus != null) {
            lblStatus.setText("Vue: Commandes cuisine");
        }
    }

    @FXML
    private void showCashierView() {
        loadView("/view/cashier-view.fxml");
        if (lblStatus != null) {
            lblStatus.setText("Vue: Caisse");
        }
    }

    @FXML
    private void quitApp() {
        Stage stage = (Stage) mainPane.getScene().getWindow();
        stage.close();
    }

    private void loadView(String fxmlPath) {
        try {
            System.out.println("Chargement de: " + fxmlPath);

            // Utiliser getClass().getResource() directement
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            if (loader.getLocation() == null) {
                throw new IOException("Fichier non trouvé: " + fxmlPath);
            }

            Parent view = loader.load();
            mainPane.setCenter(view);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la vue: " + fxmlPath + "\n" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}