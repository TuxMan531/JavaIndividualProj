package edu.matc.persistence;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

/**
 * This file provides a SessionFactory for use with DAOs using Hibernate
 *
 * @author paulawaite
 * @version 3.0
 */
public class SessionFactoryProvider {

    private static SessionFactory sessionFactory;
    private static StandardServiceRegistry registry;

    /**
     * Create session factory.
     */
    public static void createSessionFactory() {

        // Create registry
        StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder().configure();

        // beanstalk supplies the database settings on aws, locally use hibernate.cfg.xml
        String host = System.getProperty("RDS_HOSTNAME", System.getenv("RDS_HOSTNAME"));
        if (host != null) {
            String port = System.getProperty("RDS_PORT", System.getenv("RDS_PORT"));
            builder.applySetting("hibernate.connection.url", "jdbc:mysql://" + host + ":" + port
                    + "/movie_hunter?serverTimezone=UTC");
            builder.applySetting("hibernate.connection.username", System.getProperty("RDS_USERNAME", System.getenv("RDS_USERNAME")));
            builder.applySetting("hibernate.connection.password", System.getProperty("RDS_PASSWORD", System.getenv("RDS_PASSWORD")));
        }
        registry = builder.build();

        // Create MetadataSources
        MetadataSources sources = new MetadataSources(registry);

        // Create Metadata
        Metadata metadata = sources.getMetadataBuilder().build();

        // Create SessionFactory
        sessionFactory = metadata.getSessionFactoryBuilder().build();
    }

    /**
     * Gets session factory.
     *
     * @return the session factory
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            createSessionFactory();
        }
        return sessionFactory;

    }
}
