package edu.matc.util;

import java.io.IOException;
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
        properties.load(this.getClass().getResourceAsStream(propertiesFilePath));
        return properties;
    }
}