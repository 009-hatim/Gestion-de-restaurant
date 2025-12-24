package model;
import jakarta.persistence.*;
import java.util.List;
@Entity
@Table( name = "categories")
public class Categorie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false, unique = true)
    private String nom;
    @OneToMany(mappedBy = "categorie", cascade = CascadeType.ALL)
    private List<Plat> plats;
    public Categorie() {}

    public Categorie(String nom) {
        this.nom = nom;
    }
    public Long getId() { return id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public List<Plat> getPlats() { return plats; }
    public void setPlats(List<Plat> plats) { this.plats = plats; }

    @Override
    public String toString() {
        return nom;
    }


}
