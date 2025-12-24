package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Commande;

import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import model.Paiement;
import model.StatutCommande;
import service.RestauService;

import java.time.format.DateTimeFormatter;

public class PaymentController {

    @FXML
    private Label lblTableInfo;

    @FXML
    private Label lblMontantTotal;

    @FXML
    private RadioButton radioEspeces;

    @FXML
    private RadioButton radioCarte;

    @FXML
    private RadioButton radioCheque;

    @FXML
    private TextField txtMontantDonne;

    @FXML
    private Label lblMontantRendu;

    @FXML
    private Button btnValiderPaiement;

    @FXML
    private Button btnAnnuler;

    private Commande commande;
    private double montantTotal;
    private RestauService restauService = new RestauService();

    private ToggleGroup modePaiementGroup = new ToggleGroup();

    public void setCommande(Commande commande) {
        this.commande = commande;
        updateUI();
    }

    public void setMontant(double montant) {
        this.montantTotal = montant;
        updateUI();
    }

    public void setRestauService(RestauService restauService) {
        this.restauService = restauService;
    }

    @FXML
    public void initialize() {
        // Configurer le groupe de boutons radio
        radioEspeces.setToggleGroup(modePaiementGroup);
        radioCarte.setToggleGroup(modePaiementGroup);
        radioCheque.setToggleGroup(modePaiementGroup);

        // Sélectionner espèces par défaut
        radioEspeces.setSelected(true);

        // Écouter les changements dans le montant donné
        txtMontantDonne.textProperty().addListener((obs, oldVal, newVal) -> {
            calculerMonnaie();
        });

        // Mettre à jour l'état du bouton valider
        txtMontantDonne.textProperty().addListener((obs, oldVal, newVal) -> {
            updateValiderButtonState();
        });
    }

    private void updateUI() {
        if (commande != null) {
            lblTableInfo.setText(String.format("Table %d - Commande du %s",
                    commande.getTableResto().getNumero(),
                    commande.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        }

        lblMontantTotal.setText(String.format("%.2f €", montantTotal));
        calculerMonnaie();
        updateValiderButtonState();
    }

    private void calculerMonnaie() {
        try {
            double montantDonne = Double.parseDouble(txtMontantDonne.getText());
            double monnaie = montantDonne - montantTotal;

            if (monnaie >= 0) {
                lblMontantRendu.setText(String.format("%.2f €", monnaie));
                lblMontantRendu.setStyle("-fx-text-fill: green;");
            } else {
                lblMontantRendu.setText(String.format("-%.2f €", Math.abs(monnaie)));
                lblMontantRendu.setStyle("-fx-text-fill: red;");
            }
        } catch (NumberFormatException e) {
            lblMontantRendu.setText("0.00 €");
            lblMontantRendu.setStyle("-fx-text-fill: black;");
        }
    }

    private void updateValiderButtonState() {
        if (txtMontantDonne.getText().isEmpty()) {
            btnValiderPaiement.setDisable(true);
            return;
        }

        try {
            double montantDonne = Double.parseDouble(txtMontantDonne.getText());
            boolean montantSuffisant = montantDonne >= montantTotal;

            // Si paiement par carte/chèque, le montant doit être exact
            if (radioCarte.isSelected() || radioCheque.isSelected()) {
                montantSuffisant = Math.abs(montantDonne - montantTotal) < 0.01;
            }

            btnValiderPaiement.setDisable(!montantSuffisant);
        } catch (NumberFormatException e) {
            btnValiderPaiement.setDisable(true);
        }
    }

    @FXML
    private void handleModePaiementChange() {
        if (radioCarte.isSelected() || radioCheque.isSelected()) {
            // Pour carte/chèque, pré-remplir avec le montant exact
            txtMontantDonne.setText(String.format("%.2f", montantTotal));
            txtMontantDonne.setDisable(true);
        } else {
            // Pour espèces, permettre n'importe quel montant
            txtMontantDonne.setDisable(false);
        }

        calculerMonnaie();
        updateValiderButtonState();
    }

    @FXML
    private void handleValiderPaiement() {
        try {
            // Valider les données
            if (commande == null) {
                showAlert("Erreur", "Aucune commande sélectionnée");
                return;
            }

            // Récupérer le mode de paiement
            String modePaiement = "ESPECES";
            if (radioCarte.isSelected()) modePaiement = "CARTE";
            else if (radioCheque.isSelected()) modePaiement = "CHEQUE";

            // Récupérer le montant donné
            double montantDonne = Double.parseDouble(txtMontantDonne.getText());

            // Vérifier si le montant est suffisant
            if (montantDonne < montantTotal && !radioCarte.isSelected() && !radioCheque.isSelected()) {
                showAlert("Erreur", "Le montant donné est insuffisant");
                return;
            }

            // Créer la facture/ticket
            String ticket = genererTicket(modePaiement, montantDonne);

            // Enregistrer le paiement
            restauService.encaisser(commande);

            // LIBÉRER LA TABLE
            restauService.libererTable(commande.getTableResto());

            // Afficher le ticket
            afficherTicket(ticket);

            // AJOUTEZ CETTE LIGNE POUR FORCER LE RAFRAÎCHISSEMENT
            commande.setStatut(StatutCommande.PAYE); // Met à jour l'objet en mémoire

            // Fermer la fenêtre
            ((Stage) lblTableInfo.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors du paiement: " + e.getMessage());
        }
    }

    @FXML
    private void handleAnnuler() {
        ((Stage) lblTableInfo.getScene().getWindow()).close();
    }

    @FXML
    private void handleCalculerMonnaie() {
        calculerMonnaie();
    }

    private String genererTicket(String modePaiement, double montantDonne) {
        StringBuilder ticket = new StringBuilder();
        ticket.append("================================\n");
        ticket.append("         RESTAURANT XYZ         \n");
        ticket.append("================================\n");
        ticket.append(String.format("Table: %d\n", commande.getTableResto().getNumero()));
        ticket.append(String.format("Date: %s\n",
                java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))));
        ticket.append("--------------------------------\n");

        // Détails des plats
        double total = 0;
        if (commande.getLignes() != null) {
            for (var ligne : commande.getLignes()) {
                String nomPlat = ligne.getPlat().getNom();
                if (nomPlat.length() > 20) {
                    nomPlat = nomPlat.substring(0, 17) + "...";
                }

                ticket.append(String.format("%-20s %2dx %6.2f\n",
                        nomPlat,
                        ligne.getQuantite(),
                        ligne.getPrix()));
                total += ligne.getQuantite() * ligne.getPrix();
            }
        }

        ticket.append("--------------------------------\n");
        ticket.append(String.format("SOUS-TOTAL: %21.2f €\n", total));

        // Appliquer la remise si présente
        double remise = total - montantTotal;
        if (remise > 0.01) {
            ticket.append(String.format("REMISE: %24.2f €\n", remise));
        }

        ticket.append(String.format("TOTAL: %25.2f €\n", montantTotal));
        ticket.append("--------------------------------\n");
        ticket.append(String.format("Mode paiement: %s\n", modePaiement));
        ticket.append(String.format("Montant reçu: %19.2f €\n", montantDonne));

        double monnaie = montantDonne - montantTotal;
        if (monnaie >= 0) {
            ticket.append(String.format("Monnaie rendue: %16.2f €\n", monnaie));
        }

        ticket.append("================================\n");
        ticket.append("      MERCI DE VOTRE VISITE     \n");
        ticket.append("================================\n");

        return ticket.toString();
    }

    private void afficherTicket(String ticket) {
        TextArea textArea = new TextArea(ticket);
        textArea.setEditable(false);
        textArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");

        // Option pour imprimer
        Button btnImprimer = new Button("Imprimer");
        btnImprimer.setOnAction(e -> {
            // Ici vous pourriez ajouter la logique d'impression
            showAlert("Information", "Fonction d'impression à implémenter");
        });

        Button btnFermer = new Button("Fermer");
        btnFermer.setOnAction(e -> ((Stage) textArea.getScene().getWindow()).close());

        VBox vbox = new VBox(10, textArea, new HBox(10, btnImprimer, btnFermer));
        vbox.setStyle("-fx-padding: 15;");

        Stage ticketStage = new Stage();
        ticketStage.setTitle("Ticket de caisse - Table " + commande.getTableResto().getNumero());
        ticketStage.setScene(new javafx.scene.Scene(vbox, 400, 500));
        ticketStage.show();
    }

    @FXML
    private void handleMontantExact() {
        txtMontantDonne.setText(String.format("%.2f", montantTotal));
        calculerMonnaie();
    }

    @FXML
    private void handleMontant50() {
        txtMontantDonne.setText("50.00");
        calculerMonnaie();
    }

    @FXML
    private void handleMontant100() {
        txtMontantDonne.setText("100.00");
        calculerMonnaie();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}