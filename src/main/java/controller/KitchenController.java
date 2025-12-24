package controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;
import model.Commande;
import model.LigneCommande;
import model.StatutCommande;
import service.RestauService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class KitchenController {

    @FXML private ListView<Commande> listCommandes;
    @FXML private Label lblTotal, lblEnAttente, lblEnPreparation, lblPretes;
    @FXML private Label lblSelectedCommande, lblTotalCommande, lblLastUpdate, lblTimer;
    @FXML private Button btnMarquerEnPreparation, btnMarquerPret, btnRefresh;
    @FXML private ListView<String> listDetailsCommande;

    private final RestauService restauService = new RestauService();
    private Timeline refreshTimer;
    private Timeline clockTimer;

    @FXML
    private void initialize() {
        // Style personnalisé des cellules
        listCommandes.setCellFactory(list -> new CommandeCardCell());

        // Optimisation de la performance de la ListView
        listCommandes.setFixedCellSize(180);

        // Personnalisation de la ListView des détails
        listDetailsCommande.setCellFactory(list -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.contains("TOTAL")) {
                        setStyle("-fx-font-weight: 700; -fx-font-size: 14px; -fx-text-fill: #3498db; -fx-padding: 8 0 0 0;");
                    } else if (item.contains("•")) {
                        setStyle("-fx-font-size: 13px; -fx-text-fill: #2c3e50; -fx-padding: 3 0;");
                    } else if (item.isEmpty()) {
                        setText("");
                        setStyle("");
                    } else {
                        setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
                    }
                }
            }
        });

        // Gestion de la sélection
        listCommandes.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> updateDetails(newVal)
        );

        // Effets hover sur les boutons
        setupButtonEffects();

        // Timers optimisés
        startAutoRefresh();

        // Mise à jour initiale
        refreshCommandes();
    }

    // ===================== REFRESH AUTOMATIQUE OPTIMISÉ =====================
    private void startAutoRefresh() {
        refreshTimer = new Timeline(
                new KeyFrame(Duration.seconds(20), e -> refreshCommandes())
        );
        refreshTimer.setCycleCount(Timeline.INDEFINITE);
        refreshTimer.play();

        // Timer pour l'heure
        clockTimer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> updateClock())
        );
        clockTimer.setCycleCount(Timeline.INDEFINITE);
        clockTimer.play();
    }

    public void stopTimers() {
        if (refreshTimer != null) refreshTimer.stop();
        if (clockTimer != null) clockTimer.stop();
    }

    private void updateClock() {
        lblTimer.setText(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    // ===================== REFRESH MANUEL OPTIMISÉ =====================
    @FXML
    private void refreshCommandes() {
        try {
            // Récupération des données
            var enAttente = restauService.listerCommandesParStatut(StatutCommande.EN_ATTENTE);
            var enPrep = restauService.listerCommandesParStatut(StatutCommande.EN_PREPARATION);
            var pretes = restauService.listerCommandesParStatut(StatutCommande.PRET);

            var all = FXCollections.<Commande>observableArrayList();
            all.addAll(enAttente);
            all.addAll(enPrep);
            all.addAll(pretes);

            // Mise à jour de la liste (évite les rafraîchissements inutiles)
            if (!listCommandes.getItems().equals(all)) {
                listCommandes.setItems(all);
            }

            // Mise à jour des stats
            lblTotal.setText(String.valueOf(all.size()));
            lblEnAttente.setText(String.valueOf(enAttente.size()));
            lblEnPreparation.setText(String.valueOf(enPrep.size()));
            lblPretes.setText(String.valueOf(pretes.size()));

            // Dernière mise à jour
            String updateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            lblLastUpdate.setText("Dernière mise à jour : " + updateTime);

            // Effet visuel de confirmation
            animateRefreshButton();

            // Mise à jour des boutons
            updateButtonStates();

        } catch (Exception e) {
            showErrorAlert("Erreur de connexion", "Impossible de charger les commandes");
        }
    }

    // ===================== ANIMATION BOUTON REFRESH =====================
    private void animateRefreshButton() {
        // Animation plus fluide
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(0), e -> {
                    btnRefresh.setStyle("-fx-background-color: rgba(255,255,255,0.25);" +
                            "-fx-border-color: rgba(255,255,255,0.5);");
                    btnRefresh.setText("🔄");
                }),
                new KeyFrame(Duration.millis(300), e -> btnRefresh.setText("⏳")),
                new KeyFrame(Duration.millis(600), e -> btnRefresh.setText("✅"))
        );
        timeline.setOnFinished(e -> {
            btnRefresh.setText("🔄");
            btnRefresh.setStyle("-fx-background-color: rgba(255,255,255,0.15);" +
                    "-fx-border-color: rgba(255,255,255,0.3);");
        });
        timeline.play();
    }

    // ===================== DÉTAILS COMMANDE OPTIMISÉ =====================
    private void updateDetails(Commande commande) {
        listDetailsCommande.getItems().clear();

        if (commande == null) {
            lblSelectedCommande.setText("Aucune commande sélectionnée");
            lblTotalCommande.setText("0,00 €");
            updateButtonStates();
            return;
        }

        // Titre de la commande avec statut
        String statutColor = switch (commande.getStatut()) {
            case EN_ATTENTE -> "#f59e0b";
            case EN_PREPARATION -> "#f97316";
            case PRET -> "#22c55e";
            default -> "#7f8c8d";
        };

        lblSelectedCommande.setText(String.format(
                "Commande #%d • Table %d • %s",
                commande.getId(),
                commande.getTableResto().getNumero(),
                commande.getStatut().getLibelle()
        ));

        double total = 0;
        if (commande.getLignes() != null && !commande.getLignes().isEmpty()) {
            for (LigneCommande l : commande.getLignes()) {
                double ligneTotal = l.getQuantite() * l.getPrix();
                total += ligneTotal;

                listDetailsCommande.getItems().add(
                        String.format("• %s  x%d  @ %.2f€  = %.2f€",
                                l.getPlat().getNom(),
                                l.getQuantite(),
                                l.getPrix(),
                                ligneTotal)
                );
            }

            // Ajout d'un séparateur visuel
            listDetailsCommande.getItems().add("");

            // Résumé
            int totalArticles = commande.getLignes().stream()
                    .mapToInt(LigneCommande::getQuantite)
                    .sum();
            listDetailsCommande.getItems().add(
                    String.format("Résumé : %d articles • %d plat%s",
                            totalArticles,
                            commande.getLignes().size(),
                            commande.getLignes().size() > 1 ? "s" : "")
            );
        } else {
            listDetailsCommande.getItems().add("Aucun détail disponible");
        }

        listDetailsCommande.getItems().add("");
        listDetailsCommande.getItems().add("TOTAL COMMANDE");

        lblTotalCommande.setText(String.format("%.2f €", total));
        updateButtonStates();
    }

    // ===================== GESTION DES BOUTONS OPTIMISÉE =====================
    private void updateButtonStates() {
        Commande selected = listCommandes.getSelectionModel().getSelectedItem();

        if (selected == null) {
            setButtonDisabled(btnMarquerEnPreparation, true, "#ff9e6d");
            setButtonDisabled(btnMarquerPret, true, "#06d6a0");
            return;
        }

        boolean canMarkPrep = selected.getStatut() == StatutCommande.EN_ATTENTE;
        boolean canMarkReady = selected.getStatut() == StatutCommande.EN_PREPARATION;

        setButtonDisabled(btnMarquerEnPreparation, !canMarkPrep, "#ff9e6d");
        setButtonDisabled(btnMarquerPret, !canMarkReady, "#06d6a0");
    }

    private void setButtonDisabled(Button button, boolean disabled, String baseColor) {
        button.setDisable(disabled);
        if (disabled) {
            button.setStyle(String.format(
                    "-fx-background-color: linear-gradient(to right, %s, %s);" +
                            "-fx-background-radius: 10;" +
                            "-fx-padding: 15;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: 700;" +
                            "-fx-text-fill: white;" +
                            "-fx-opacity: 0.4;",
                    baseColor + "80", baseColor + "40"));
        } else {
            button.setStyle(String.format(
                    "-fx-background-color: linear-gradient(to right, %s, %s);" +
                            "-fx-background-radius: 10;" +
                            "-fx-padding: 15;" +
                            "-fx-cursor: hand;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: 700;" +
                            "-fx-text-fill: white;" +
                            "-fx-effect: dropshadow(gaussian, %s, 8, 0, 0, 3);",
                    baseColor, darkenColor(baseColor, 20), baseColor + "40"));
        }
    }

    private String darkenColor(String hex, int percent) {
        // Simplification: retourne une couleur plus foncée
        return "#" + Integer.toHexString(
                Integer.parseInt(hex.substring(1), 16) * (100 - percent) / 100
        );
    }

    @FXML
    private void marquerEnPreparation() {
        Commande selected = listCommandes.getSelectionModel().getSelectedItem();
        if (selected != null) {
            restauService.changerStatutCommande(selected, StatutCommande.EN_PREPARATION);
            showSuccessAlert("Commande mise en préparation",
                    String.format("Commande #%d • Table %d\nLa commande est maintenant en cours de préparation",
                            selected.getId(), selected.getTableResto().getNumero()));
            refreshCommandes();
        }
    }

    @FXML
    private void marquerPret() {
        Commande selected = listCommandes.getSelectionModel().getSelectedItem();
        if (selected != null) {
            restauService.changerStatutCommande(selected, StatutCommande.PRET);
            showSuccessAlert("Commande prête à servir",
                    String.format("Commande #%d • Table %d\nLa commande est prête à être servie",
                            selected.getId(), selected.getTableResto().getNumero()));
            refreshCommandes();
        }
    }

    // ===================== EFFETS VISUELS OPTIMISÉS =====================
    private void setupButtonEffects() {
        // Effet hover sur le bouton refresh
        setupHoverEffect(btnRefresh,
                "-fx-background-color: rgba(255,255,255,0.25); -fx-border-color: rgba(255,255,255,0.5);",
                "-fx-background-color: rgba(255,255,255,0.15); -fx-border-color: rgba(255,255,255,0.3);");

        // Effets sur les boutons d'action
        setupActionButtonHover(btnMarquerEnPreparation, "#ff9e6d");
        setupActionButtonHover(btnMarquerPret, "#06d6a0");
    }

    private void setupHoverEffect(Button button, String hoverStyle, String normalStyle) {
        button.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> button.setStyle(hoverStyle));
        button.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            if (!button.isDisabled()) {
                button.setStyle(normalStyle);
            }
        });
    }

    private void setupActionButtonHover(Button button, String baseColor) {
        String normalStyle = String.format(
                "-fx-background-color: linear-gradient(to right, %s, %s);" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 15;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-text-fill: white;" +
                        "-fx-effect: dropshadow(gaussian, %s, 8, 0, 0, 3);",
                baseColor, darkenColor(baseColor, 20), baseColor + "40");

        String hoverStyle = normalStyle + "-fx-effect: dropshadow(gaussian, " + baseColor + "80, 12, 0, 0, 4);";

        button.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            if (!button.isDisabled()) {
                button.setStyle(hoverStyle);
            }
        });

        button.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            if (!button.isDisabled()) {
                button.setStyle(normalStyle);
            }
        });
    }

    // ===================== ALERTES OPTIMISÉES =====================
    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #06d6a0;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(6,214,160,0.3), 10, 0, 0, 3);");

        alert.show();

        // Fermeture automatique après 1.5 secondes
        PauseTransition delay = new PauseTransition(Duration.seconds(1.5));
        delay.setOnFinished(event -> alert.close());
        delay.play();
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #e74c3c;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;");

        alert.showAndWait();
    }
}