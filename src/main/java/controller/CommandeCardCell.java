package controller;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.*;
import model.Commande;
import model.StatutCommande;

public class CommandeCardCell extends ListCell<Commande> {

    @Override
    protected void updateItem(Commande commande, boolean empty) {
        super.updateItem(commande, empty);

        if (empty || commande == null) {
            setGraphic(null);
            setStyle("");
            return;
        }

        // Styles selon le statut
        String borderColor = getBorderColor(commande.getStatut());
        String backgroundColor = getBackgroundColor(commande.getStatut());
        String statusColor = getStatusColor(commande.getStatut());
        String icon = getStatusIcon(commande.getStatut());

        // Carte principale avec style optimisé
        VBox card = new VBox(10);
        card.setStyle(String.format("""
            -fx-padding: 16;
            -fx-background-radius: 10;
            -fx-border-radius: 10;
            -fx-background-color: %s;
            -fx-border-color: %s;
            -fx-border-width: 2;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 6, 0, 0, 2);
        """, backgroundColor, borderColor));

        // Header compact
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        // Icone statut
        Label statusIcon = new Label(icon);
        statusIcon.setStyle(String.format("-fx-font-size: 18px; -fx-text-fill: %s;", statusColor));

        // Informations principales
        VBox infoBox = new VBox(3);
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Commande #" + commande.getId());
        title.setStyle("-fx-font-weight: 700; -fx-font-size: 15px; -fx-text-fill: #2c3e50;");

        Label table = new Label("Table " + commande.getTableResto().getNumero());
        table.setStyle("-fx-font-weight: 600; -fx-font-size: 13px; -fx-text-fill: #3498db;");

        titleRow.getChildren().addAll(title, table);

        // Badge statut
        HBox statusBox = new HBox(5);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        Label statusDot = new Label("●");
        statusDot.setStyle(String.format("-fx-font-size: 10px; -fx-text-fill: %s;", statusColor));

        Label statusLabel = new Label(commande.getStatut().getLibelle().toUpperCase());
        statusLabel.setStyle(String.format(
                "-fx-font-weight: 700; -fx-font-size: 11px; -fx-text-fill: %s;", statusColor));

        statusBox.getChildren().addAll(statusDot, statusLabel);

        infoBox.getChildren().addAll(titleRow, statusBox);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Indicateur de quantité
        if (commande.getLignes() != null && !commande.getLignes().isEmpty()) {
            int totalItems = commande.getLignes().stream()
                    .mapToInt(l -> l.getQuantite())
                    .sum();

            Label itemsBadge = new Label("📦 " + totalItems);
            itemsBadge.setStyle(
                    "-fx-font-weight: 600; -fx-font-size: 11px; " +
                            "-fx-text-fill: #7f8c8d; " +
                            "-fx-padding: 3 8; " +
                            "-fx-background-color: rgba(255,255,255,0.7); " +
                            "-fx-background-radius: 10;");

            header.getChildren().addAll(statusIcon, infoBox, spacer, itemsBadge);
        } else {
            header.getChildren().addAll(statusIcon, infoBox, spacer);
        }

        // Liste des plats (compacte)
        VBox platsContainer = new VBox(4);
        if (commande.getLignes() != null) {
            commande.getLignes().forEach(ligne -> {
                HBox platRow = new HBox(6);
                platRow.setAlignment(Pos.CENTER_LEFT);

                Label platNom = new Label("• " + ligne.getPlat().getNom());
                platNom.setStyle("-fx-font-weight: 600; -fx-font-size: 13px; -fx-text-fill: #34495e;");

                Label quantite = new Label("×" + ligne.getQuantite());
                quantite.setStyle("-fx-font-weight: 600; -fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

                Region platSpacer = new Region();
                HBox.setHgrow(platSpacer, Priority.ALWAYS);

                Label prix = new Label(String.format("%.2f€", ligne.getPrix() * ligne.getQuantite()));
                prix.setStyle("-fx-font-weight: 700; -fx-font-size: 13px; -fx-text-fill: #2c3e50;");

                platRow.getChildren().addAll(platNom, quantite, platSpacer, prix);
                platsContainer.getChildren().add(platRow);
            });
        }

        card.getChildren().addAll(header, platsContainer);
        setGraphic(card);

        // Effet hover léger
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle().replace(
                "rgba(0,0,0,0.08)", "rgba(0,0,0,0.12)"
        )));

        card.setOnMouseExited(e -> card.setStyle(card.getStyle().replace(
                "rgba(0,0,0,0.12)", "rgba(0,0,0,0.08)"
        )));
    }

    private String getStatusIcon(StatutCommande statut) {
        return switch (statut) {
            case EN_ATTENTE -> "⏳";
            case EN_PREPARATION -> "🔥";
            case PRET -> "✅";
            default -> "📋";
        };
    }

    private String getBorderColor(StatutCommande statut) {
        return switch (statut) {
            case EN_ATTENTE -> "#ffd166";
            case EN_PREPARATION -> "#ff9e6d";
            case PRET -> "#06d6a0";
            default -> "#dfe6e9";
        };
    }

    private String getBackgroundColor(StatutCommande statut) {
        return switch (statut) {
            case EN_ATTENTE -> "#fff9e6";
            case EN_PREPARATION -> "#fff1e6";
            case PRET -> "#e8fcf5";
            default -> "white";
        };
    }

    private String getStatusColor(StatutCommande statut) {
        return switch (statut) {
            case EN_ATTENTE -> "#f59e0b";
            case EN_PREPARATION -> "#f97316";
            case PRET -> "#06d6a0";
            default -> "#7f8c8d";
        };
    }
}