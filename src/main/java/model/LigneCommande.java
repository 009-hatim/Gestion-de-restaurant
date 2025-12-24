package model;

import jakarta.persistence.*;

@Entity
@Table(name = "lignes_commandes")
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "plat_id", nullable = false)
    private Plat plat;

    @ManyToOne
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    private int quantite;
    private double prix;

    // CONSTRUCTEUR VIDE - ESSENTIEL
    public LigneCommande() {}

    public LigneCommande(Plat plat, Commande commande, int quantite, double prix) {
        this.plat = plat;
        this.commande = commande;
        this.quantite = quantite;
        this.prix = prix;
    }

    // GETTERS ET SETTERS pour tous les champs
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Plat getPlat() { return plat; }
    public void setPlat(Plat plat) { this.plat = plat; }

    public Commande getCommande() { return commande; }
    public void setCommande(Commande commande) { this.commande = commande; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
}