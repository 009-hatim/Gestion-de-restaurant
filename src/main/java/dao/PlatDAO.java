package dao;

import model.Categorie;
import model.Plat;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

import java.util.List;

public class PlatDAO {

    public void save(Plat p) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(p);   // nouvel objet
            tx.commit();
        }
    }

    public List<Plat> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Plat", Plat.class).list();
        }
    }

    // Tous les plats d'une catégorie donnée
    public List<Plat> findByCategorie(Categorie categorie) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Plat p WHERE p.categorie = :cat";
            var query = session.createQuery(hql, Plat.class);
            query.setParameter("cat", categorie);
            return query.list();
        }
    }
    public void update(Object entity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.merge(entity);  // Important : merge() pour mise à jour
            tx.commit();
        }
    }

    public void delete(Plat plat) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.remove(plat);
            tx.commit();
        }
    }
}
