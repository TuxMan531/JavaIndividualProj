package edu.matc.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Interface for loading properties files. Based on interface from Madison College's Adv Java
 *
 * @author Eric Knapp
 * @author Paula Waite
 */
public interface PropertiesLoader {

    /**
     * loads a properties file from the classpath
     * @param propertiesFilePath path to the file
     * @return the properties from the file
     * @throws IOException if the file can't be read
     */
    default Properties loadProperties(String propertiesFilePath) throws IOException {
        Properties properties = new Properties();
        try (InputStream file = getClass().getResourceAsStream(propertiesFilePath)) {
            if (file == null) {
                throw new IOException("Cannot find " + propertiesFilePath);
            }
            properties.load(file);
        }
        return properties;
    }

    /** local mysql login for the app and tests, kept outside the project */
    static Properties loadDatabaseCredentials() {
        Path path = Path.of(System.getProperty("user.home"), ".movie-hunter", "database.properties");
        Properties properties = new Properties();
        try (InputStream file = Files.newInputStream(path)) {
            properties.load(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
        return properties;
    }
}