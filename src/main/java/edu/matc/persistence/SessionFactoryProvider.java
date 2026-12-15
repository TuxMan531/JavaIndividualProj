package edu.matc.persistence;

import edu.matc.util.PropertiesLoader;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.util.Properties;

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

        // use the beanstalk settings on aws and my local mysql login otherwise
        String host = System.getProperty("RDS_HOSTNAME", System.getenv("RDS_HOSTNAME"));
        if (host != null) {
            String port = System.getProperty("RDS_PORT", System.getenv("RDS_PORT"));
            builder.applySetting("hibernate.connection.url", "jdbc:mysql://" + host + ":" + port
                    + "/movie_hunter?serverTimezone=UTC");
            builder.applySetting("hibernate.connection.username", System.getProperty("RDS_USERNAME", System.getenv("RDS_USERNAME")));
            builder.applySetting("hibernate.connection.password", System.getProperty("RDS_PASSWORD", System.getenv("RDS_PASSWORD")));
        } else {
            Properties credentials = PropertiesLoader.loadDatabaseCredentials();
            builder.applySetting("hibernate.connection.username", credentials.getProperty("username"));
            builder.applySetting("hibernate.connection.password", credentials.getProperty("password"));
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
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            createSessionFactory();
        }
        return sessionFactory;

    }
}
