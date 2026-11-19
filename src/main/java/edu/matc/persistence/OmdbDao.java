package edu.matc.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.matc.omdb.SearchResults;
import edu.matc.util.PropertiesLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.Properties;

/** searches for movies w the omdb api, https://www.omdbapi.com */
public class OmdbDao implements PropertiesLoader {

    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * searches omdb for movies by title
     * @param title the title to search for
     * @return the search results, or null if the response couldn't be read
     */
    public SearchResults searchByTitle(String title) {
        Client client = ClientBuilder.newClient();
        WebTarget target = client.target("https://www.omdbapi.com/")
                .queryParam("apikey", getApiKey())
                .queryParam("type", "movie") // just movies, no series or games
                .queryParam("s", title);
        String response = target.request(MediaType.APPLICATION_JSON).get(String.class);

        ObjectMapper mapper = new ObjectMapper();
        SearchResults results = null;
        try {
            results = mapper.readValue(response, SearchResults.class);
            logger.debug("Searched omdb for {} and got response {}", title, results.getResponse());
        } catch (JsonProcessingException e) {
            logger.error("Cannot read the omdb response", e);
        }
        return results;
    }

    /**
     * reads the api key from omdb.properties
     * @return the api key, or null if the file isn't there
     */
    private String getApiKey() {
        try {
            Properties properties = loadProperties("/omdb.properties");
            return properties.getProperty("omdb.api.key");
        } catch (IOException | NullPointerException e) {
            logger.error("Cannot load omdb.properties", e);
            return null;
        }
    }
}
