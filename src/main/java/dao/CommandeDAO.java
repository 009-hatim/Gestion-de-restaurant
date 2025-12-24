package dao;

import model.Commande;
import model.StatutCommande;
import model.TableResto;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

import java.util.List;

public class CommandeDAO {

    public void save(Commande c) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(c);
            tx.commit();
        }
    }

    public void update(Commande c) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.merge(c);
            tx.commit();
        }
    }

    public List<Commande> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT c FROM Commande c " +
                    "LEFT JOIN FETCH c.lignes l " +
                    "LEFT JOIN FETCH l.plat " +
                    "LEFT JOIN FETCH c.tableResto " +
                    "ORDER BY c.date DESC";
            return session.createQuery(hql, Commande.class).list();
        }
    }

    public List<Commande> findByTable(TableResto table) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Commande c WHERE c.tableResto = :tab";
            var q = session.createQuery(hql, Commande.class);
            q.setParameter("tab", table);
            return q.list();
        }
    }

    // FIXED: Changed parameter from String to StatutCommande
    public List<Commande> findByStatut(StatutCommande statut) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT DISTINCT c FROM Commande c " +
                    "LEFT JOIN FETCH c.lignes l " +
                    "LEFT JOIN FETCH l.plat " +
                    "LEFT JOIN FETCH c.tableResto " +
                    "WHERE c.statut = :st " +
                    "ORDER BY c.date";
            var q = session.createQuery(hql, Commande.class);
            q.setParameter("st", statut);
            return q.list();
        }
    }

    public Commande findByIdWithLignes(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT c FROM Commande c " +
                    "LEFT JOIN FETCH c.lignes l " +
                    "LEFT JOIN FETCH l.plat " +
                    "LEFT JOIN FETCH c.tableResto " +
                    "WHERE c.id = :id";
            return session.createQuery(hql, Commande.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    public Commande findActiveByTableWithLignes(TableResto table) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = """
        SELECT c FROM Commande c
        LEFT JOIN FETCH c.lignes l
        LEFT JOIN FETCH l.plat
        LEFT JOIN FETCH c.tableResto
        WHERE c.tableResto = :table
        AND c.statut <> :statutPaye
        ORDER BY c.date DESC
        """;
            return session.createQuery(hql, Commande.class)
                    .setParameter("table", table)
                    .setParameter("statutPaye", StatutCommande.PAYE) // CHANGEMENT ICI
                    .setMaxResults(1)
                    .uniqueResult();
        }
    }

}