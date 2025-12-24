// MenuController.java - UPDATE THIS FILE
package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Categorie;
import model.Plat;
import service.RestauService;

public class MenuController {
    @FXML private Label lblCatCount;
    @FXML private Label lblPlatCount;

    @FXML private TextField txtNomCategorie;
    @FXML private Button btnAjouterCategorie;

    @FXML private TextField txtNomPlat;
    @FXML private TextField txtPrixPlat;
    @FXML private ComboBox<Categorie> comboCategoriesPlat;
    @FXML private Button btnAjouterPlat;

    @FXML private TableView<Categorie> tableCategories;
    @FXML private TableColumn<Categorie, Long> colCatId;
    @FXML private TableColumn<Categorie, String> colCatNom;

    @FXML private TableView<Plat> tablePlats;
    @FXML private TableColumn<Plat, Long> colPlatId;
    @FXML private TableColumn<Plat, String> colPlatNom;
    @FXML private TableColumn<Plat, Double> colPlatPrix;
    @FXML private TableColumn<Plat, String> colPlatCategorie;

    private RestauService restauService = new RestauService();

    @FXML
    private void initialize() {
        System.out.println("MenuController initialisé");

        // Configure category table
        colCatId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCatNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        // Configure dish table
        colPlatId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPlatNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPlatPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPlatCategorie.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createStringBinding(() ->
                        cellData.getValue().getCategorie().getNom()
                )
        );

        // Load data
        refreshCategories();
        refreshPlats();

        // Populate category combo for dishes
        comboCategoriesPlat.setItems(FXCollections.observableArrayList(
                restauService.listerCategories()
        ));
    }


    @FXML
    private void ajouterCategorie() {
        String nom = txtNomCategorie.getText().trim();
        if (nom.isEmpty()) {
            showAlert("Erreur", "Veuillez entrer un nom de catégorie");
            return;
        }

        restauService.ajouterCategorie(nom);
        txtNomCategorie.clear();
        refreshCategories();
        showAlert("Succès", "Catégorie ajoutée: " + nom);
    }

    @FXML
    private void ajouterPlat() {
        String nom = txtNomPlat.getText().trim();
        String prixText = txtPrixPlat.getText().trim();
        Categorie categorie = comboCategoriesPlat.getValue();

        if (nom.isEmpty() || prixText.isEmpty() || categorie == null) {
            showAlert("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        try {
            double prix = Double.parseDouble(prixText);
            if (prix <= 0) {
                showAlert("Erreur", "Le prix doit être positif");
                return;
            }

            restauService.ajouterPlat(nom, prix, categorie);
            txtNomPlat.clear();
            txtPrixPlat.clear();
            refreshPlats();
            showAlert("Succès", "Plat ajouté: " + nom);

        } catch (NumberFormatException e) {
            showAlert("Erreur", "Prix invalide");
        }
    }

    @FXML
    private void supprimerCategorie() {
        Categorie selected = tableCategories.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Erreur", "Veuillez sélectionner une catégorie");
            return;
        }

        // Check if category has dishes
        if (!selected.getPlats().isEmpty()) {
            showAlert("Erreur", "Impossible de supprimer: la catégorie contient des plats");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer la catégorie");
        confirm.setContentText("Voulez-vous vraiment supprimer la catégorie: " + selected.getNom() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            // TODO: Add DAO method to delete category
            // categorieDAO.delete(selected);
            refreshCategories();
            showAlert("Succès", "Catégorie supprimée");
        }
    }

    @FXML
    private void supprimerPlat() {
        // Récupérer le plat sélectionné dans le tableau
        Plat selected = tablePlats.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Erreur", "Veuillez sélectionner un plat");
            return;
        }

        // Demander confirmation à l'utilisateur
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le plat");
        confirm.setContentText("Voulez-vous vraiment supprimer le plat: " + selected.getNom() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                // Appel du service pour supprimer le plat dans la base de données
                restauService.supprimerPlat(selected);

                // Rafraîchir le tableau pour refléter la suppression
                refreshPlats();

                showAlert("Succès", "Plat supprimé avec succès !");
            } catch (Exception e) {
                showAlert("Erreur", "Impossible de supprimer le plat: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    @FXML
    private void ajouterDonneesTest() {
        // Add test categories if empty
        if (restauService.listerCategories().isEmpty()) {
            restauService.ajouterCategorie("Entrées");
            restauService.ajouterCategorie("Plats Principaux");
            restauService.ajouterCategorie("Desserts");
            restauService.ajouterCategorie("Boissons");
        }

        // Add test tables if empty
        if (restauService.listerTables().isEmpty()) {
            for (int i = 1; i <= 10; i++) {
                restauService.ajouterTable(i);
            }
        }

        // Add test dishes if empty
        if (restauService.listerPlats().isEmpty()) {
            var categories = restauService.listerCategories();

            if (!categories.isEmpty()) {
                // Entrées
                restauService.ajouterPlat("Salade César", 8.50, categories.get(0));
                restauService.ajouterPlat("Soupe à l'oignon", 6.50, categories.get(0));

                // Plats principaux
                restauService.ajouterPlat("Steak Frites", 15.90, categories.get(1));
                restauService.ajouterPlat("Poulet Rôti", 12.50, categories.get(1));
                restauService.ajouterPlat("Saumon Grillée", 18.00, categories.get(1));

                // Desserts
                restauService.ajouterPlat("Mousse au Chocolat", 6.00, categories.get(2));
                restauService.ajouterPlat("Crème Brûlée", 7.50, categories.get(2));

                // Boissons
                restauService.ajouterPlat("Coca-Cola", 3.00, categories.get(3));
                restauService.ajouterPlat("Eau Minérale", 2.50, categories.get(3));
                restauService.ajouterPlat("Vin Rouge", 5.00, categories.get(3));
            }
        }

        refreshCategories();
        refreshPlats();
        showAlert("Succès", "Données de test ajoutées avec succès !");
    }

    private void refreshCategories() {
        tableCategories.setItems(FXCollections.observableArrayList(
                restauService.listerCategories()
        ));
        comboCategoriesPlat.setItems(FXCollections.observableArrayList(
                restauService.listerCategories()
        ));
    }

    private void refreshPlats() {
        tablePlats.setItems(FXCollections.observableArrayList(
                restauService.listerPlats()
        ));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}