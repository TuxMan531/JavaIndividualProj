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
public class OmdbDao implements PropertiesLoader, AutoCloseable {
    private static final String OMDB_URL = "https://www.omdbapi.com/";

    private final Logger logger = LogManager.getLogger(this.getClass());

    private final Client client = ClientBuilder.newClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final WebTarget movies;

    /** the title is the only thing that changes between searches */
    public OmdbDao() {
        movies = client.target(OMDB_URL)
                .queryParam("apikey", getApiKey())
                .queryParam("type", "movie");
    }

    /**
     * searches omdb for movies by title
     * @param title the title to search for
     * @return the search results, or null if the response couldn't be read
     */
    public SearchResults searchByTitle(String title) {
        WebTarget target = movies.queryParam("s", title);
        String response = target.request(MediaType.APPLICATION_JSON).get(String.class);

        SearchResults results = null;
        try {
            results = mapper.readValue(response, SearchResults.class);
            logger.debug("Searched omdb for {} and got response {}", title, results.getResponse());
        } catch (JsonProcessingException e) {
            logger.error("Cannot read the omdb response", e);
        }
        return results;
    }

    @Override
    public void close() {
        client.close();
    }

    /**
     * reads the api key from omdb.properties
     * @return the api key, or null if the file isn't there
     */
    private String getApiKey() {
        try {
            Properties properties = loadProperties("/omdb.properties");
            return properties.getProperty("omdb.api.key");
        } catch (IOException e) {
            logger.error("Cannot load omdb.properties", e);
            return null;
        }
    }
}
