package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.*;
import service.RestauService;

import java.util.HashMap;
import java.util.Map;

public class OrderController {

    @FXML private Label lblTableInfo;
    @FXML private ComboBox<Categorie> comboCategories;
    @FXML private ListView<Plat> listPlats;
    @FXML private Spinner<Integer> spinnerQuantite;
    @FXML private ListView<String> listPanier;
    @FXML private Label lblTotal;
    @FXML private Button btnSaveOrder;
    @FXML private Button btnMarkAsReady;

    private TableResto table;
    private Commande commande;

    private final RestauService restauService = new RestauService();
    private final Map<Plat, Integer> panier = new HashMap<>();

    /* ===================== INIT ===================== */

    @FXML
    private void initialize() {
        SpinnerValueFactory<Integer> vf =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1);
        spinnerQuantite.setValueFactory(vf);

        listPlats.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Plat plat, boolean empty) {
                super.updateItem(plat, empty);
                setText(empty || plat == null
                        ? null
                        : plat.getNom() + " - " + String.format("%.2f €", plat.getPrix()));
            }
        });
    }

    /* ===================== SETTERS ===================== */

    public void setTable(TableResto table) {
        this.table = table;
        lblTableInfo.setText("Table " + table.getNumero());

        comboCategories.setItems(
                FXCollections.observableArrayList(restauService.listerCategories())
        );

        listPlats.setItems(
                FXCollections.observableArrayList(restauService.listerPlats())
        );
    }

    @FXML
    private void cancel() {
        // Fermer la fenêtre/dialogue actuelle
        javafx.stage.Stage stage = (javafx.stage.Stage) lblTableInfo.getScene().getWindow();
        stage.close();
    }

    public void setCommande(Commande commande) {
        this.commande = commande;
        panier.clear();

        if (commande != null && commande.getLignes() != null) {
            for (LigneCommande l : commande.getLignes()) {
                panier.put(l.getPlat(), l.getQuantite());
            }
        }
        updatePanier();
    }

    /* ===================== ACTIONS ===================== */

    @FXML
    private void loadPlatsByCategory() {
        Categorie c = comboCategories.getValue();
        listPlats.setItems(FXCollections.observableArrayList(
                c == null
                        ? restauService.listerPlats()
                        : restauService.listerPlatsParCategorie(c)
        ));
    }

    @FXML
    private void addToOrder() {
        Plat plat = listPlats.getSelectionModel().getSelectedItem();
        if (plat == null) {
            alert("Erreur", "Sélectionnez un plat");
            return;
        }

        int qte = spinnerQuantite.getValue();
        panier.put(plat, panier.getOrDefault(plat, 0) + qte);
        updatePanier();
    }

    @FXML
    private void removeFromOrder() {
        String selected = listPanier.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        panier.entrySet().removeIf(e -> selected.startsWith(e.getKey().getNom()));
        updatePanier();
    }

    /* ===================== SAVE ===================== */

    @FXML
    public void saveOrder() {

        if (panier.isEmpty()) {
            alert("Erreur", "Le panier est vide");
            return;
        }

        // 1️⃣ CREATE command ONCE
        if (commande == null) {
            commande = restauService.creerCommande(table);
        } else {
            restauService.supprimerLignesCommande(commande);
        }

        // 2️⃣ ADD lines
        for (Map.Entry<Plat, Integer> e : panier.entrySet()) {
            restauService.ajouterLigneCommande(
                    commande,
                    e.getKey(),
                    e.getValue()
            );
        }
    }

    /* ===================== KITCHEN ===================== */

    @FXML
    private void markAsReady() {
        if (commande != null) {
            restauService.changerStatutCommande(commande, StatutCommande.PRET);
        }
    }

    /* ===================== UI HELPERS ===================== */

    private void updatePanier() {
        listPanier.getItems().clear();
        double total = 0;

        for (var e : panier.entrySet()) {
            double st = e.getKey().getPrix() * e.getValue();
            total += st;

            listPanier.getItems().add(
                    e.getKey().getNom() + " - " + e.getValue() + "x = " +
                            String.format("%.2f €", st)
            );
        }
        lblTotal.setText(String.format("Total: %.2f €", total));
        btnSaveOrder.setDisable(panier.isEmpty());
    }

    private void alert(String t, String m) {
        new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK)
                .showAndWait();
    }
}
