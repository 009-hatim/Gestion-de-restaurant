package dao;

import model.Paiement;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

public class PaiementDAO {

    public void save(Paiement p) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(p);
            tx.commit();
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
