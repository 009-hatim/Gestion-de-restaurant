package model;

public enum StatutCommande {
    EN_ATTENTE("En attente"),
    EN_PREPARATION("En préparation"),
    PRET("Prêt à servir"),
    PAYE("Payé");

    private final String libelle;

    StatutCommande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}