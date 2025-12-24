package controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import model.Commande;
import model.StatutCommande;
import service.RestauService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CashierController {

    @FXML private TableView<Commande> tableCommandes;
    @FXML private TableColumn<Commande, Long> colId;
    @FXML private TableColumn<Commande, Integer> colTable;
    @FXML private TableColumn<Commande, String> colDate;
    @FXML private TableColumn<Commande, String> colStatut;
    @FXML private TableColumn<Commande, Double> colTotal;

    @FXML private Label lblVentesJour, lblTotalVentes, lblCommandesPayees,
            lblCommandesPretes, lblAEncaisser, lblHeure;

    @FXML private Button btnPayer, btnVoirDetails, btnRefresh;
    @FXML private DatePicker datePickerFiltre;

    private RestauService restauService = new RestauService();
    private Timeline clockTimer;
    private Timeline refreshTimer;

    @FXML
    private void initialize() {
        System.out.println("CashierController initialisé - Version Premium");

        setupTable();
        setupListeners();
        setupButtonEffects();
        startTimers();

        // Date par défaut
        datePickerFiltre.setValue(LocalDate.now());

        // Chargement initial
        refreshCommandes();
    }

    private void setupTable() {
        // Configuration des colonnes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        colTable.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createObjectBinding(() -> {
                    if (cellData.getValue().getTableResto() != null) {
                        return cellData.getValue().getTableResto().getNumero();
                    } else {
                        return 0;
                    }
                })
        );

        colDate.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createStringBinding(() -> {
                    if (cellData.getValue().getDate() != null) {
                        return cellData.getValue().getDate().format(
                                DateTimeFormatter.ofPattern("dd/MM HH:mm")
                        );
                    } else {
                        return "N/A";
                    }
                })
        );

        colStatut.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createStringBinding(() -> {
                    if (cellData.getValue().getStatut() != null) {
                        return cellData.getValue().getStatut().getLibelle();
                    } else {
                        return "N/A";
                    }
                })
        );

        colTotal.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createObjectBinding(() ->
                        restauService.calculerTotal(cellData.getValue())
                )
        );

        // Style de la colonne Total
        colTotal.setCellFactory(column -> new TableCell<Commande, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format("%.2f €", total));
                    setStyle("-fx-font-weight: 700; -fx-text-fill: #2b6cb0; -fx-alignment: CENTER_RIGHT;");
                }
            }
        });

        // Style de la colonne Statut avec badges colorés
        colStatut.setCellFactory(column -> new TableCell<Commande, String>() {
            @Override
            protected void updateItem(String statutLibelle, boolean empty) {
                super.updateItem(statutLibelle, empty);
                if (empty || statutLibelle == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(statutLibelle);

                    String style = "";
                    switch (statutLibelle.trim()) {
                        case "En attente":
                            style = "-fx-background-color: #fefcbf; " +
                                    "-fx-text-fill: #d69e2e; " +
                                    "-fx-font-weight: 700; " +
                                    "-fx-background-radius: 20; " +
                                    "-fx-padding: 4 12; " +
                                    "-fx-alignment: CENTER; " +
                                    "-fx-border-color: #f6e05e; " +
                                    "-fx-border-width: 1;";
                            break;
                        case "En préparation":
                            style = "-fx-background-color: #feebc8; " +
                                    "-fx-text-fill: #ed8936; " +
                                    "-fx-font-weight: 700; " +
                                    "-fx-background-radius: 20; " +
                                    "-fx-padding: 4 12; " +
                                    "-fx-alignment: CENTER; " +
                                    "-fx-border-color: #fbd38d; " +
                                    "-fx-border-width: 1;";
                            break;
                        case "Prêt à servir":
                            style = "-fx-background-color: #fed7d7; " +
                                    "-fx-text-fill: #f56565; " +
                                    "-fx-font-weight: 700; " +
                                    "-fx-background-radius: 20; " +
                                    "-fx-padding: 4 12; " +
                                    "-fx-alignment: CENTER; " +
                                    "-fx-border-color: #fc8181; " +
                                    "-fx-border-width: 1;";
                            break;
                        case "Payé":
                            style = "-fx-background-color: #c6f6d5; " +
                                    "-fx-text-fill: #38a169; " +
                                    "-fx-font-weight: 700; " +
                                    "-fx-background-radius: 20; " +
                                    "-fx-padding: 4 12; " +
                                    "-fx-alignment: CENTER; " +
                                    "-fx-border-color: #9ae6b4; " +
                                    "-fx-border-width: 1;";
                            break;
                        default:
                            style = "";
                            break;
                    }

                    setStyle(style);
                }
            }
        });

        // Style des lignes selon le statut
        tableCommandes.setRowFactory(tv -> new TableRow<Commande>() {
            @Override
            protected void updateItem(Commande commande, boolean empty) {
                super.updateItem(commande, empty);

                if (empty || commande == null) {
                    setStyle("");
                } else {
                    String style;
                    switch (commande.getStatut()) {
                        case EN_ATTENTE:
                            style = "-fx-background-color: #fffff0; -fx-border-color: #fefcbf; -fx-border-width: 0 0 1 0;";
                            break;
                        case EN_PREPARATION:
                            style = "-fx-background-color: #fffaf0; -fx-border-color: #feebc8; -fx-border-width: 0 0 1 0;";
                            break;
                        case PRET:
                            style = "-fx-background-color: #fff5f5; -fx-border-color: #fed7d7; -fx-border-width: 0 0 1 0;";
                            break;
                        case PAYE:
                            style = "-fx-background-color: #f0fff4; -fx-border-color: #c6f6d5; -fx-border-width: 0 0 1 0;";
                            break;
                        default:
                            style = "";
                            break;
                    }
                    ;
                    setStyle(style);

                    // Style de sélection
                    selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                        if (isNowSelected) {
                            setStyle(style + " -fx-border-color: #4299e1; -fx-border-width: 0 0 2 0;");
                        } else {
                            setStyle(style);
                        }
                    });
                }
            }
        });
    }

    private void setupListeners() {
        // Sélection dans la table
        tableCommandes.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> updateButtonStates()
        );

        // Filtre par date
        datePickerFiltre.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                refreshCommandes();
            }
        });
    }

    private void setupButtonEffects() {
        // Effet hover sur le bouton refresh
        setupHoverEffect(btnRefresh,
                "-fx-background-color: rgba(255,255,255,0.3); -fx-border-color: rgba(255,255,255,0.5);",
                "-fx-background-color: rgba(255,255,255,0.2); -fx-border-color: rgba(255,255,255,0.3);");

        setupHoverEffect(btnVoirDetails,
                "-fx-background-color: #3182ce; -fx-effect: dropshadow(gaussian, rgba(49,130,206,0.4), 10, 0, 0, 3);",
                "-fx-background-color: #4299e1; -fx-effect: dropshadow(gaussian, rgba(66,153,225,0.3), 8, 0, 0, 3);");

        setupHoverEffect(btnPayer,
                "-fx-background-color: linear-gradient(to right, #2f8557, #276749); -fx-effect: dropshadow(gaussian, rgba(47,133,87,0.5), 12, 0, 0, 4);",
                "-fx-background-color: linear-gradient(to right, #38a169, #2f8557); -fx-effect: dropshadow(gaussian, rgba(56,161,105,0.4), 10, 0, 0, 4);");
    }

    private void setupHoverEffect(Button button, String hoverStyle, String normalStyle) {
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

    private void startTimers() {
        // Timer pour l'heure
        clockTimer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> updateClock())
        );
        clockTimer.setCycleCount(Timeline.INDEFINITE);
        clockTimer.play();

        // Rafraîchissement automatique toutes les 30 secondes
        refreshTimer = new Timeline(
                new KeyFrame(Duration.seconds(30), e -> refreshCommandes())
        );
        refreshTimer.setCycleCount(Timeline.INDEFINITE);
        refreshTimer.play();
    }

    public void stopTimers() {
        if (clockTimer != null) clockTimer.stop();
        if (refreshTimer != null) refreshTimer.stop();
    }

    private void updateClock() {
        lblHeure.setText(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    @FXML
    private void refreshCommandes() {
        try {
            // Animation du bouton refresh
            animateRefreshButton();

            // Load all commands
            var allCommandes = restauService.listerCommandes();

            // Filter by selected date if not null
            LocalDate selectedDate = datePickerFiltre.getValue();
            List<Commande> filteredCommandes;

            if (selectedDate != null) {
                filteredCommandes = allCommandes.stream()
                        .filter(cmd -> cmd.getDate() != null &&
                                cmd.getDate().toLocalDate().equals(selectedDate))
                        .toList();
            } else {
                filteredCommandes = allCommandes;
            }

            tableCommandes.setItems(FXCollections.observableArrayList(filteredCommandes));

            // Calculate daily sales
            double totalVentes = 0;
            int commandesPayees = 0;
            int commandesPretes = 0;
            double totalPretes = 0;

            for (Commande cmd : filteredCommandes) {
                double total = restauService.calculerTotal(cmd);
                if (cmd.getStatut() == StatutCommande.PAYE) {
                    totalVentes += total;
                    commandesPayees++;
                } else if (cmd.getStatut() == StatutCommande.PRET) {
                    commandesPretes++;
                    totalPretes += total;
                }
            }

            // Mise à jour des statistiques
            lblCommandesPayees.setText(String.valueOf(commandesPayees));
            lblCommandesPretes.setText(String.valueOf(commandesPretes));
            lblAEncaisser.setText(String.format("%.2f €", totalPretes));
            lblTotalVentes.setText(String.format("%.2f €", totalVentes));

            // Mise à jour du titre des ventes
            if (selectedDate != null) {
                if (selectedDate.equals(LocalDate.now())) {
                    lblVentesJour.setText("Aujourd'hui • " +
                            selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                } else {
                    lblVentesJour.setText("Ventes du " +
                            selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                }
            } else {
                lblVentesJour.setText("Toutes les dates");
            }

            updateButtonStates();

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur", "Erreur lors du chargement des commandes: " + e.getMessage());
        }
    }

    private void animateRefreshButton() {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(0), e -> {
                    btnRefresh.setStyle("-fx-background-color: rgba(255,255,255,0.3);" +
                            "-fx-border-color: rgba(255,255,255,0.5);");
                    btnRefresh.setText("⏳");
                }),
                new KeyFrame(Duration.millis(300), e -> btnRefresh.setText("✅")),
                new KeyFrame(Duration.millis(600), e -> btnRefresh.setText("🔄"))
        );
        timeline.setOnFinished(e -> {
            btnRefresh.setStyle("-fx-background-color: rgba(255,255,255,0.2);" +
                    "-fx-border-color: rgba(255,255,255,0.3);");
        });
        timeline.play();
    }

    private void updateButtonStates() {
        Commande selected = tableCommandes.getSelectionModel().getSelectedItem();
        boolean isSelected = selected != null;

        btnVoirDetails.setDisable(!isSelected);
        btnPayer.setDisable(!isSelected || selected.getStatut() != StatutCommande.PRET);

        // Style des boutons désactivés
        if (btnPayer.isDisabled()) {
            btnPayer.setStyle("-fx-background-color: linear-gradient(to right, #a0aec0, #718096); " +
                    "-fx-text-fill: white; -fx-font-weight: 800; " +
                    "-fx-background-radius: 10; -fx-padding: 14 30; " +
                    "-fx-font-size: 15px; -fx-opacity: 0.6;");
        } else {
            btnPayer.setStyle("-fx-background-color: linear-gradient(to right, #38a169, #2f8557); " +
                    "-fx-text-fill: white; -fx-font-weight: 800; " +
                    "-fx-background-radius: 10; -fx-padding: 14 30; " +
                    "-fx-font-size: 15px; " +
                    "-fx-effect: dropshadow(gaussian, rgba(56,161,105,0.4), 10, 0, 0, 4);");
        }

        if (btnVoirDetails.isDisabled()) {
            btnVoirDetails.setStyle("-fx-background-color: #a0aec0; " +
                    "-fx-text-fill: white; -fx-font-weight: 700; " +
                    "-fx-background-radius: 10; -fx-padding: 12 25; " +
                    "-fx-opacity: 0.6;");
        } else {
            btnVoirDetails.setStyle("-fx-background-color: #4299e1; " +
                    "-fx-text-fill: white; -fx-font-weight: 700; " +
                    "-fx-background-radius: 10; -fx-padding: 12 25; " +
                    "-fx-effect: dropshadow(gaussian, rgba(66,153,225,0.3), 8, 0, 0, 3);");
        }
    }

    @FXML
    private void payerCommande() {
        Commande selected = tableCommandes.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getStatut() == StatutCommande.PRET) {
            try {
                // Open payment dialog
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/payment-dialog.fxml"));
                DialogPane dialogPane = loader.load();

                PaymentController controller = loader.getController();
                controller.setCommande(selected);
                controller.setMontant(restauService.calculerTotal(selected));
                controller.setRestauService(restauService);

                Dialog<ButtonType> dialog = new Dialog<>();
                dialog.setDialogPane(dialogPane);
                dialog.setTitle("💳 Paiement - Table " +
                        (selected.getTableResto() != null ? selected.getTableResto().getNumero() : "N/A"));

                // Style du dialog
                dialogPane.setStyle("-fx-background-color: white;" +
                        "-fx-border-color: #38a169;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;");

                // Refresh after payment
                dialog.setOnHidden(e -> {
                    refreshCommandes();
                    showSuccessAlert("Paiement effectué",
                            String.format("Commande #%d • Table %d\nMontant : %.2f €\nPaiement enregistré avec succès.",
                                    selected.getId(),
                                    selected.getTableResto() != null ? selected.getTableResto().getNumero() : 0,
                                    restauService.calculerTotal(selected)));
                });

                dialog.showAndWait();

            } catch (Exception e) {
                e.printStackTrace();
                showErrorAlert("Erreur", "Impossible d'ouvrir le dialogue de paiement: " + e.getMessage());
            }
        } else {
            showErrorAlert("Erreur", "Veuillez sélectionner une commande avec statut 'Prêt à servir'");
        }
    }

    @FXML
    private void voirDetails() {
        Commande selected = tableCommandes.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                StringBuilder details = new StringBuilder();
                details.append("=== DÉTAILS DE LA COMMANDE ===\n\n");
                details.append("📋 ID: ").append(selected.getId()).append("\n");
                details.append("🪑 Table: ").append(selected.getTableResto() != null ?
                        selected.getTableResto().getNumero() : "N/A").append("\n");
                details.append("📅 Date: ").append(selected.getDate().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");

                // Badge statut coloré
                String statutColor = switch (selected.getStatut()) {
                    case EN_ATTENTE -> "#d69e2e";
                    case EN_PREPARATION -> "#ed8936";
                    case PRET -> "#f56565";
                    case PAYE -> "#38a169";
                };
                details.append("📊 Statut: ").append(selected.getStatut().getLibelle()).append("\n\n");

                details.append("🍽️ ARTICLES:\n");
                details.append("─".repeat(40)).append("\n");

                double total = 0;
                if (selected.getLignes() != null) {
                    for (var ligne : selected.getLignes()) {
                        double ligneTotal = ligne.getQuantite() * ligne.getPrix();
                        total += ligneTotal;
                        details.append(String.format("• %-25s %2dx %6.2f€ = %7.2f€\n",
                                ligne.getPlat().getNom(),
                                ligne.getQuantite(),
                                ligne.getPrix(),
                                ligneTotal));
                    }
                }

                details.append("─".repeat(40)).append("\n");
                details.append(String.format("💰 TOTAL: %34.2f€\n", total));

                TextArea textArea = new TextArea(details.toString());
                textArea.setEditable(false);
                textArea.setStyle("-fx-font-family: 'Consolas', monospace; " +
                        "-fx-font-size: 13px; " +
                        "-fx-background-color: #f8fafc;");
                textArea.setPrefSize(450, 350);

                Dialog<Void> dialog = new Dialog<>();
                dialog.setTitle("📄 Détails - Commande #" + selected.getId());

                // Header avec style
                Label header = new Label("Table " +
                        (selected.getTableResto() != null ? selected.getTableResto().getNumero() : "N/A"));
                header.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2b6cb0;");
                dialog.setHeaderText(header.getText());

                dialog.getDialogPane().setContent(textArea);
                dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

                // Style du dialog
                dialog.getDialogPane().setStyle("-fx-background-color: white;" +
                        "-fx-border-color: #4299e1;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;");

                dialog.showAndWait();

            } catch (Exception e) {
                e.printStackTrace();
                showErrorAlert("Erreur", "Impossible d'afficher les détails: " + e.getMessage());
            }
        } else {
            showErrorAlert("Erreur", "Veuillez sélectionner une commande");
        }
    }

    @FXML
    private void afficherToutesCommandes() {
        datePickerFiltre.setValue(null);
        refreshCommandes();
    }

    @FXML
    private void filtrerAujourdhui() {
        datePickerFiltre.setValue(LocalDate.now());
        refreshCommandes();
    }

    @FXML
    private void exporterVentesJour() {
        try {
            LocalDate selectedDate = datePickerFiltre.getValue();

            var commandes = tableCommandes.getItems();
            double totalVentes = 0;
            int nbCommandes = 0;

            StringBuilder rapport = new StringBuilder();
            rapport.append("╔══════════════════════════════════════╗\n");
            rapport.append("║        RAPPORT DES VENTES           ║\n");
            rapport.append("╚══════════════════════════════════════╝\n\n");

            if (selectedDate != null) {
                rapport.append("📅 Date: ").append(selectedDate.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
            } else {
                rapport.append("📅 Période: Toutes dates\n");
            }

            rapport.append("🕐 Généré le: ").append(LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n\n");

            rapport.append("📋 COMMANDES PAYÉES:\n");
            rapport.append("─".repeat(45)).append("\n");

            for (Commande cmd : commandes) {
                if (cmd.getStatut() == StatutCommande.PAYE) {
                    double total = restauService.calculerTotal(cmd);
                    totalVentes += total;
                    nbCommandes++;

                    rapport.append(String.format("• #%03d │ Table %02d │ %8.2f€\n",
                            cmd.getId(),
                            cmd.getTableResto() != null ? cmd.getTableResto().getNumero() : 0,
                            total));
                }
            }

            rapport.append("─".repeat(45)).append("\n");
            rapport.append(String.format("📊 Nombre de commandes: %d\n", nbCommandes));
            rapport.append(String.format("💰 Total des ventes: %.2f€\n", totalVentes));
            rapport.append("─".repeat(45)).append("\n");

            TextArea textArea = new TextArea(rapport.toString());
            textArea.setEditable(false);
            textArea.setStyle("-fx-font-family: 'Consolas', monospace; " +
                    "-fx-font-size: 12px; " +
                    "-fx-background-color: #f8fafc;");
            textArea.setPrefSize(500, 450);

            Dialog<ButtonType> dialog = new Dialog<>();

            dialog.setTitle("📊 Rapport des ventes");

            // Header avec style
            Label header = new Label("Rapport détaillé");
            header.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #2b6cb0;");
            dialog.setHeaderText(header.getText());

            dialog.getDialogPane().setContent(textArea);

            ButtonType exporterButtonType = new ButtonType("💾 Exporter", ButtonBar.ButtonData.OTHER);
            ButtonType imprimerButtonType = new ButtonType("🖨️ Imprimer", ButtonBar.ButtonData.OTHER);
            dialog.getDialogPane().getButtonTypes().addAll(exporterButtonType, imprimerButtonType, ButtonType.CLOSE);

            // Style du dialog
            dialog.getDialogPane().setStyle("-fx-background-color: white;" +
                    "-fx-border-color: #38a169;" +
                    "-fx-border-width: 2;" +
                    "-fx-border-radius: 12;" +
                    "-fx-background-radius: 12;");

            dialog.showAndWait().ifPresent(buttonType -> {
                if (buttonType == exporterButtonType) {
                    showSuccessAlert("Export", "Rapport exporté avec succès (fonctionnalité à implémenter)");
                } else if (buttonType == imprimerButtonType) {
                    showSuccessAlert("Impression", "Rapport envoyé à l'impression (fonctionnalité à implémenter)");
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showErrorAlert("Erreur", "Erreur lors de l'export: " + e.getMessage());
        }
    }

    @FXML
    private void imprimerTicket() {
        Commande selected = tableCommandes.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getStatut() == StatutCommande.PAYE) {
            showSuccessAlert("Impression",
                    String.format("🖨️ Ticket envoyé à l'imprimante\n\n" +
                                    "Commande #%d\n" +
                                    "Table %d\n" +
                                    "Total: %.2f€",
                            selected.getId(),
                            selected.getTableResto() != null ? selected.getTableResto().getNumero() : 0,
                            restauService.calculerTotal(selected)));
        } else {
            showErrorAlert("Erreur", "Veuillez sélectionner une commande payée");
        }
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #38a169;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;");

        alert.show();

        // Fermeture automatique après 2 secondes
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> alert.close()));
        timeline.play();
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #f56565;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;");

        alert.showAndWait();
    }

    // Méthode pour les tests
    public void setRestauService(RestauService service) {
        this.restauService = service;
    }
}