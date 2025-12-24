package model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tables_resto")
public class TableResto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private int numero;

    @OneToMany(mappedBy = "tableResto")
    private List<Commande> commandes;

    public TableResto() {}

    public TableResto(int numero) {
        this.numero = numero;
    }

    public Long getId() { return id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public List<Commande> getCommandes() { return commandes; }
    public void setCommandes(List<Commande> commandes) { this.commandes = commandes; }
}
