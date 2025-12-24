package model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commandes")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "table_id", nullable = false)
    private TableResto tableResto;

    @Column(nullable = false)
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCommande statut;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<LigneCommande> lignes = new ArrayList<>();

    @OneToOne(mappedBy = "commande", cascade = CascadeType.ALL)
    private Paiement paiement;

    // CONSTRUCTORS
    public Commande() {
        this.lignes = new ArrayList<>();
        this.date = LocalDateTime.now();
    }

    public Commande(TableResto tableResto, StatutCommande statut) {
        this.tableResto = tableResto;
        this.date = LocalDateTime.now();
        this.statut = statut;
        this.lignes = new ArrayList<>();
    }

    // GETTERS AND SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TableResto getTableResto() {
        return tableResto;
    }

    public void setTableResto(TableResto tableResto) {
        this.tableResto = tableResto;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommande> lignes) {
        this.lignes = lignes;
    }

    public Paiement getPaiement() {
        return paiement;
    }

    public void setPaiement(Paiement paiement) {
        this.paiement = paiement;
    }

    // UTILITY METHODS
    public void ajouterLigne(LigneCommande ligne) {
        if (ligne != null) {
            ligne.setCommande(this);
            this.lignes.add(ligne);
        }
    }

    public double calculerTotal() {
        if (lignes == null || lignes.isEmpty()) {
            return 0.0;
        }

        double total = 0.0;
        for (LigneCommande ligne : lignes) {
            total += ligne.getPrix() * ligne.getQuantite();
        }
        return total;
    }

    @Override
    public String toString() {
        return "Commande{" +
                "id=" + id +
                ", table=" + (tableResto != null ? tableResto.getNumero() : "null") +
                ", date=" + date +
                ", statut=" + statut +
                ", lignes=" + (lignes != null ? lignes.size() : 0) +
                '}';
    }
}