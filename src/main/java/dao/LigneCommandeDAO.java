package dao;

import model.Commande;
import model.LigneCommande;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

import java.util.List;

public class LigneCommandeDAO {

    public void save(LigneCommande l) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(l);
            tx.commit();
        }
    }

    public List<LigneCommande> findByCommande(Commande commande) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM LigneCommande l WHERE l.commande = :cmd";
            var q = session.createQuery(hql, LigneCommande.class);
            q.setParameter("cmd", commande);
            return q.list();
        }
    }

    public void update(Object entity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.merge(entity);  // Important : merge() pour mise à jour
            tx.commit();
        }
    }

    public void delete(Object entity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.remove(entity);
            tx.commit();
        }
    }
}
