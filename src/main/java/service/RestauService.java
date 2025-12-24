package service;

import dao.*;
import model.*;
import util.HibernateUtil;
import org.hibernate.Session;

import java.util.List;

public class RestauService {

    private CategorieDAO categorieDAO = new CategorieDAO();
    private PlatDAO platDAO = new PlatDAO();
    private TableRestoDAO tableDAO = new TableRestoDAO();
    private CommandeDAO commandeDAO = new CommandeDAO();
    private LigneCommandeDAO ligneDAO = new LigneCommandeDAO();
    private PaiementDAO paiementDAO = new PaiementDAO();

    // ===== CATEGORIES =====
    public void ajouterCategorie(String nom) {
        Categorie c = new Categorie(nom);
        categorieDAO.save(c);
    }

    public List<Categorie> listerCategories() {
        return categorieDAO.findAll();
    }

    // ===== PLATS =====
    public void ajouterPlat(String nom, double prix, Categorie categorie) {
        Plat p = new Plat(nom, prix, categorie);
        platDAO.save(p);
    }

    public List<Plat> listerPlats() {
        return platDAO.findAll();
    }

    public List<Plat> listerPlatsParCategorie(Categorie categorie) {
        return platDAO.findByCategorie(categorie);
    }

    // ===== TABLES =====
    public void ajouterTable(int numero) {
        TableResto t = new TableResto(numero);
        tableDAO.save(t);
    }

    public List<TableResto> listerTables() {
        return tableDAO.findAll();
    }

    // ===== COMMANDES =====
    public Commande creerCommande(TableResto table) {
        Commande c = new Commande(table, StatutCommande.EN_ATTENTE);
        commandeDAO.save(c);
        return commandeDAO.findByIdWithLignes(c.getId());
    }

    public Commande getCommandeWithDetails(Long id) {
        if (id == null) return null;
        return commandeDAO.findByIdWithLignes(id);
    }

    public Commande getActiveCommandeForTable(TableResto table) {
        if (table == null) return null;
        return commandeDAO.findActiveByTableWithLignes(table);
    }

    public List<Commande> listerCommandes() {
        return commandeDAO.findAll();
    }

    // FIXED: Pass StatutCommande object, not string
    public List<Commande> listerCommandesParStatut(StatutCommande statut) {
        try {
            return commandeDAO.findByStatut(statut);
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // ===== LIGNES DE COMMANDE =====
    public void ajouterLigneCommande(Commande commande, Plat plat, int quantite) {
        LigneCommande l = new LigneCommande(
                plat,
                commande,
                quantite,
                plat.getPrix()
        );
        ligneDAO.save(l);
    }

    public void supprimerLignesCommande(Commande commande) {
        if (commande.getLignes() != null) {
            for (LigneCommande ligne : commande.getLignes()) {
                ligneDAO.delete(ligne);
            }
        }
    }

    // ===== CHANGEMENT DE STATUT =====
    public void changerStatutCommande(Commande commande, StatutCommande nouveauStatut) {
        commande.setStatut(nouveauStatut);
        commandeDAO.update(commande);
    }

    // ===== PAIEMENT =====
    public void encaisser(Commande commande) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            var tx = session.beginTransaction();

            Paiement p = new Paiement(commande, calculerTotal(commande));
            session.persist(p);

            commande.setStatut(StatutCommande.PAYE);
            session.merge(commande);

            tx.commit();
        }
    }

    // ===== CALCUL TOTAL =====
    public double calculerTotal(Commande commande) {
        if (commande == null) return 0.0;

        Commande cmdAvecLignes = commandeDAO.findByIdWithLignes(commande.getId());
        if (cmdAvecLignes == null || cmdAvecLignes.getLignes() == null) {
            return 0.0;
        }

        double total = 0;
        for (LigneCommande l : cmdAvecLignes.getLignes()) {
            total += l.getQuantite() * l.getPrix();
        }
        return total;
    }

    // ===== METHODES UTILES =====
    public Commande trouverCommandeActiveParTable(TableResto table) {
        return getActiveCommandeForTable(table);
    }

    public List<Commande> getCommandesAPreparer() {
        return commandeDAO.findByStatut(StatutCommande.EN_ATTENTE);
    }

    public List<Commande> getCommandesEnPreparation() {
        return commandeDAO.findByStatut(StatutCommande.EN_PREPARATION);
    }

    public List<Commande> getCommandesPretes() {
        return commandeDAO.findByStatut(StatutCommande.PRET);
    }


    public boolean isDatabaseEmpty() {
        return listerCategories().isEmpty() && listerTables().isEmpty();
    }

    public void initialiserDonneesParDefaut() {
        ajouterCategorie("Entrées");
        ajouterCategorie("Plats Principaux");
        ajouterCategorie("Desserts");
        ajouterCategorie("Boissons");

        for (int i = 1; i <= 10; i++) {
            ajouterTable(i);
        }

        System.out.println("Données par défaut initialisées");
    }



    public void supprimerCategorie(Categorie categorie) {
        if (!categorie.getPlats().isEmpty()) {
            throw new IllegalStateException("Impossible de supprimer: la catégorie contient des plats");
        }
        categorieDAO.delete(categorie);
    }

    // ===== LIBERER TABLE =====
    public void libererTable(TableResto table) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            var tx = session.beginTransaction();

            // Trouver la commande active de cette table
            Commande commandeActive = commandeDAO.findActiveByTableWithLignes(table); // CHANGEMENT ICI

            if (commandeActive != null) {
                // Marquer comme PAYE si ce n'est pas déjà fait
                commandeActive.setStatut(StatutCommande.PAYE);
                session.merge(commandeActive);
            }

            // Note: La table se libère automatiquement car elle n'a plus de commande active
            tx.commit();
        }
    }




    public void supprimerPlat(Plat plat) {
        platDAO.delete(plat);
    }
}