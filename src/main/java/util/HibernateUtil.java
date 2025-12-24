package util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    // SessionFactory = cœur d'Hibernate, créé une seule fois
    private static final SessionFactory sessionFactory = buildSessionFactory();
    // Construit la SessionFactory à partir de hibernate.cfg.xml
    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration().configure().buildSessionFactory();
        } catch (Exception ex) {
            // Erreur de config  on stoppe l'application →
            throw new RuntimeException("Erreur de création de la SessionFactory",
                    ex);
        }
    }
    // Point d'accès global à la SessionFactory
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}