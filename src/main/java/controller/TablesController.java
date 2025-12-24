package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import model.Commande;
import model.StatutCommande;
import model.TableResto;
import service.RestauService;

import java.io.IOException;
import java.util.List;

public class TablesController {

    @FXML
    private GridPane tablesGrid;

    @FXML
    private Label statusLabel;

    private RestauService restauService = new RestauService();

    @FXML
    private void initialize() {
        System.out.println("TablesController initialisé");
        refreshTables();
    }

    @FXML
    private void refreshTables() {
        tablesGrid.getChildren().clear();

        List<TableResto> tables = restauService.listerTables();
        statusLabel.setText("Salle opérationnelle • " + tables.size() + " tables disponibles | " + getStatusSummary(tables));

        int col = 0;
        int row = 0;
        int maxCols = 4; // Configuration responsive

        for (TableResto table : tables) {
            Commande commandeActive = restauService.trouverCommandeActiveParTable(table);
            VBox tableCard = createTableCard(table, commandeActive);
            tablesGrid.add(tableCard, col, row);

            col++;
            if (col >= maxCols) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createTableCard(TableResto table, Commande commande) {
        VBox card = new VBox();
        card.setSpacing(12);
        card.setPadding(new Insets(20));
        card.setPrefWidth(180);
        card.setPrefHeight(200);
        card.setAlignment(Pos.CENTER);

        // Style basé sur le statut
        String[] statusStyles = getStatusStyles(commande);
        String statusColor = statusStyles[0];
        String statusTextColor = statusStyles[1];
        String statusText = statusStyles[2];

        // Style CSS premium avec effets d'ombre et bordures
        String cardStyle = String.format(
                "-fx-background-color: white; " +
                        "-fx-border-color: %s; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 12; " +
                        "-fx-background-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 4);",
                statusColor
        );

        card.setStyle(cardStyle);

        // Icône de la table
        Label icon = new Label("🪑");
        icon.setStyle("-fx-font-size: 36px;");

        // Numéro de table
        Label tableNumber = new Label("Table " + table.getNumero());
        tableNumber.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        // Statut avec badge coloré
        Label statusLabel = new Label(statusText);
        statusLabel.setStyle(String.format(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: %s; -fx-padding: 5 15; " +
                        "-fx-background-color: %s20; -fx-background-radius: 20;",
                statusTextColor, statusColor
        ));

        // Nombre de places
        HBox seatsInfo = new HBox(5);
        seatsInfo.setAlignment(Pos.CENTER);
        Label seatsIcon = new Label("👥");
        Label seatsLabel = new Label("4 places"); // Vous pouvez adapter si vous avez cette info dans TableResto
        seatsLabel.setStyle("-fx-text-fill: #64748b;");
        seatsInfo.getChildren().addAll(seatsIcon, seatsLabel);

        // Bouton d'action
        Button actionButton = new Button(getActionButtonText(commande));
        actionButton.setPrefWidth(140);
        actionButton.setStyle(getButtonStyle(commande));
        actionButton.setCursor(javafx.scene.Cursor.HAND);

        // Définir l'action du bouton
        setButtonAction(actionButton, table, commande);

        // Effet au survol de la carte
        card.setOnMouseEntered(e -> {
            card.setStyle(cardStyle + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 6);");
        });

        card.setOnMouseExited(e -> {
            card.setStyle(cardStyle);
        });

        // Effet au survol du bouton
        actionButton.setOnMouseEntered(e -> {
            actionButton.setStyle(getButtonHoverStyle(commande));
        });

        actionButton.setOnMouseExited(e -> {
            actionButton.setStyle(getButtonStyle(commande));
        });

        card.getChildren().addAll(icon, tableNumber, statusLabel, seatsInfo, actionButton);

        return card;
    }

    private String[] getStatusStyles(Commande commande) {
        if (commande == null) {
            // Table libre
            return new String[] {"#10b981", "#047857", "LIBRE"};
        } else {
            switch (commande.getStatut()) {
                case EN_ATTENTE:
                    return new String[] {"#f59e0b", "#b45309", "EN ATTENTE"};
                case EN_PREPARATION:
                    return new String[] {"#f97316", "#c2410c", "PRÉPARATION"};
                case PRET:
                    return new String[] {"#ef4444", "#b91c1c", "À PAYER"};
                case PAYE:
                    return new String[] {"#94a3b8", "#475569", "PAYÉE"};
                default:
                    return new String[] {"#cbd5e1", "#64748b", "INCONNU"};
            }
        }
    }

    private String getActionButtonText(Commande commande) {
        if (commande == null) {
            return "RÉSERVER";
        } else {
            switch (commande.getStatut()) {
                case EN_ATTENTE:
                    return "MODIFIER";
                case EN_PREPARATION:
                    return "SUIVRE";
                case PRET:
                    return "PAYER";
                case PAYE:
                    return "LIBÉRER";
                default:
                    return "VOIR";
            }
        }
    }

    private String getButtonStyle(Commande commande) {
        if (commande == null) {
            return "-fx-background-color: linear-gradient(to right, #3b82f6, #2563eb); " +
                    "-fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
        } else {
            switch (commande.getStatut()) {
                case EN_ATTENTE:
                    return "-fx-background-color: linear-gradient(to right, #f59e0b, #d97706); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                case EN_PREPARATION:
                    return "-fx-background-color: linear-gradient(to right, #f97316, #ea580c); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                case PRET:
                    return "-fx-background-color: linear-gradient(to right, #ef4444, #dc2626); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                case PAYE:
                    return "-fx-background-color: linear-gradient(to right, #94a3b8, #64748b); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                default:
                    return "-fx-background-color: linear-gradient(to right, #cbd5e1, #94a3b8); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
            }
        }
    }

    private String getButtonHoverStyle(Commande commande) {
        if (commande == null) {
            return "-fx-background-color: linear-gradient(to right, #2563eb, #1d4ed8); " +
                    "-fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
        } else {
            switch (commande.getStatut()) {
                case EN_ATTENTE:
                    return "-fx-background-color: linear-gradient(to right, #d97706, #b45309); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                case EN_PREPARATION:
                    return "-fx-background-color: linear-gradient(to right, #ea580c, #c2410c); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                case PRET:
                    return "-fx-background-color: linear-gradient(to right, #dc2626, #b91c1c); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                case PAYE:
                    return "-fx-background-color: linear-gradient(to right, #64748b, #475569); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
                default:
                    return "-fx-background-color: linear-gradient(to right, #94a3b8, #64748b); " +
                            "-fx-text-fill: white; -fx-font-weight: bold; " +
                            "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-size: 12px;";
            }
        }
    }

    private void setButtonAction(Button button, TableResto table, Commande commande) {
        if (commande == null) {
            button.setOnAction(e -> openNewOrderDialog(table));
        } else {
            switch (commande.getStatut()) {
                case EN_ATTENTE:
                case EN_PREPARATION:
                    button.setOnAction(e -> openOrderDetailsDialog(table, commande));
                    break;
                case PRET:
                    button.setOnAction(e -> openPaymentDialog(commande));
                    break;
                case PAYE:
                    button.setOnAction(e -> libererTable(table));
                    break;
                default:
                    button.setOnAction(e -> openOrderDetailsDialog(table, commande));
            }
        }
    }

    private void libererTable(TableResto table) {
        try {
            Commande commandeActive = restauService.trouverCommandeActiveParTable(table);

            if (commandeActive != null && commandeActive.getStatut() == StatutCommande.PAYE) {
                // Libérer la table
                refreshTables();
                showAlert("Succès", "Table " + table.getNumero() + " libérée avec succès");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur lors de la libération de la table");
        }
    }

    private String getStatusSummary(List<TableResto> tables) {
        int libre = 0;
        int occupee = 0;
        int aPayer = 0;

        for (TableResto table : tables) {
            Commande commande = restauService.trouverCommandeActiveParTable(table);
            if (commande == null) {
                libre++;
            } else if (commande.getStatut() == StatutCommande.PRET) {
                aPayer++;
            } else {
                occupee++;
            }
        }

        return String.format("Libre: %d | Occupée: %d | À payer: %d", libre, occupee, aPayer);
    }

    private void openNewOrderDialog(TableResto table) {
        try {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Nouvelle commande - Table " + table.getNumero());
            dialog.setHeaderText("Sélectionnez les plats pour la table " + table.getNumero());
            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/order-dialog.fxml"));
            dialog.getDialogPane().setContent(loader.load());

            OrderController controller = loader.getController();
            controller.setTable(table);

            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialog.setOnHidden(e -> refreshTables());
            dialog.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le dialogue de commande: " + e.getMessage());
        }
    }

    private void openOrderDetailsDialog(TableResto table, Commande commande) {
        try {
            Commande commandeWithDetails = restauService.getCommandeWithDetails(commande.getId());
            if (commandeWithDetails == null) {
                showAlert("Erreur", "Impossible de charger les détails de la commande");
                return;
            }

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Commande Table " + table.getNumero());
            dialog.setHeaderText("Statut: " + commandeWithDetails.getStatut().getLibelle());
            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/order-dialog.fxml"));
            dialog.getDialogPane().setContent(loader.load());

            OrderController controller = loader.getController();
            controller.setTable(table);
            controller.setCommande(commandeWithDetails);

            if (commandeWithDetails.getStatut() == StatutCommande.PRET) {
                ButtonType payerButton = new ButtonType("Payer", ButtonBar.ButtonData.APPLY);
                dialog.getDialogPane().getButtonTypes().add(payerButton);
            }

            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
            dialog.setOnHidden(e -> refreshTables());

            dialog.showAndWait().ifPresent(buttonType -> {
                if (buttonType.getButtonData() == ButtonBar.ButtonData.APPLY) {
                    openPaymentDialog(commandeWithDetails);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir les détails de commande: " + e.getMessage());
        }
    }

    private void openPaymentDialog(Commande commande) {
        try {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Paiement - Table " + commande.getTableResto().getNumero());
            dialog.setHeaderText("Encaissement de la commande");
            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/payment-dialog.fxml"));

            if (loader.getLocation() == null) {
                showAlert("Erreur", "Fichier payment-dialog.fxml non trouvé");
                return;
            }

            dialog.getDialogPane().setContent(loader.load());

            PaymentController controller = loader.getController();
            if (controller != null) {
                controller.setCommande(commande);
                double montantTotal = restauService.calculerTotal(commande);
                controller.setMontant(montantTotal);
            }

            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
            dialog.setOnHidden(e -> refreshTables());
            dialog.showAndWait();
            refreshTables();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le dialogue de paiement: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Erreur inattendue: " + e.getMessage());
        }
    }

    @FXML
    private void addNewTable() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvelle table");
        dialog.setHeaderText("Ajouter une nouvelle table");
        dialog.setContentText("Numéro de la table:");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        dialog.showAndWait().ifPresent(numeroStr -> {
            try {
                int numero = Integer.parseInt(numeroStr);

                boolean existeDeja = restauService.listerTables().stream()
                        .anyMatch(table -> table.getNumero() == numero);

                if (existeDeja) {
                    showAlert("Erreur", "Une table avec le numéro " + numero + " existe déjà");
                } else {
                    restauService.ajouterTable(numero);
                    refreshTables();
                    showAlert("Succès", "Table " + numero + " ajoutée avec succès");
                }

            } catch (NumberFormatException e) {
                showAlert("Erreur", "Le numéro doit être un entier");
            } catch (Exception e) {
                showAlert("Erreur", "Erreur lors de l'ajout: " + e.getMessage());
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}