package edu.matc.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.matc.omdb.MovieDetails;
import edu.matc.omdb.SearchResults;
import edu.matc.util.PropertiesLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.glassfish.jersey.client.ClientProperties;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/** searches for movies w the omdb api, https://www.omdbapi.com */
public class OmdbDao implements PropertiesLoader, AutoCloseable {
    private static final String OMDB_URL = "https://www.omdbapi.com/";
    private static final int CONNECT_TIMEOUT = 5000; // milliseconds
    private static final int READ_TIMEOUT = 8000;

    private final Logger logger = LogManager.getLogger(this.getClass());

    private final Client client = ClientBuilder.newClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final WebTarget movies;

    /** the title or imdb id is the only thing that changes between requests */
    public OmdbDao() {
        // give up on a slow request so a page doesn't hang when omdb is down
        client.property(ClientProperties.CONNECT_TIMEOUT, CONNECT_TIMEOUT);
        client.property(ClientProperties.READ_TIMEOUT, READ_TIMEOUT);
        client.property(ClientProperties.ASYNC_THREADPOOL_SIZE, 10); // one page of results

        movies = client.target(OMDB_URL)
                .queryParam("apikey", getApiKey())
                .queryParam("type", "movie");
    }

    /**
     * searches omdb for movies by title
     * throws a jax-rs ProcessingException or WebApplicationException if omdb can't be reached or turns the request down
     * @param title the title to search for
     * @return the search results, or null if the response couldn't be read
     */
    public SearchResults searchByTitle(String title) {
        // a title can have { } or % in it, sending it as a template value gets all of it encoded
        WebTarget target = movies.queryParam("s", "{title}").resolveTemplate("title", title);
        String response = target.request(MediaType.APPLICATION_JSON).get(String.class);

        SearchResults results = null;
        try {
            results = mapper.readValue(response, SearchResults.class);
            if (results != null) {
                logger.debug("Searched omdb for {} and got response {}", title, results.getResponse());
            }
        } catch (JsonProcessingException e) {
            logger.error("Cannot read the omdb response", e);
        }
        return results;
    }

    /**
     * looks up one movie by its imdb id
     * throws a jax-rs ProcessingException or WebApplicationException if omdb can't be reached or turns the request down
     * @param imdbId the imdb id, like tt0087182
     * @return the movie, or null if omdb doesn't have it or the response couldn't be read
     */
    public MovieDetails getByImdbId(String imdbId) {
        String response = getDetailsTarget(imdbId).request(MediaType.APPLICATION_JSON).get(String.class);
        return readDetails(response);
    }

    /**
     * looks up several movies at the same time so a page of results doesn't wait on them one by one
     * @param imdbIds the imdb ids to look up
     * @return the movies omdb answered with by imdb id, the ones that failed are left out
     */
    public Map<String, MovieDetails> getByImdbIds(List<String> imdbIds) {
        // start every request before waiting on any of them
        Map<String, Future<String>> requests = new LinkedHashMap<>();
        for (String imdbId : imdbIds) {
            requests.put(imdbId, getDetailsTarget(imdbId).request(MediaType.APPLICATION_JSON).async().get(String.class));
        }

        Map<String, MovieDetails> moviesById = new HashMap<>();
        for (String imdbId : requests.keySet()) {
            try {
                MovieDetails details = readDetails(requests.get(imdbId).get());
                if (details != null && imdbId.equals(details.getImdbID())) {
                    moviesById.put(imdbId, details);
                }
            } catch (ExecutionException e) {
                logger.error("Cannot get the omdb details for {}", imdbId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Interrupted while waiting on the omdb details for {}", imdbId);
                break;
            }
        }
        return moviesById;
    }

    @Override
    public void close() {
        client.close();
    }

    /**
     * builds the request for one movie with its short plot
     * @param imdbId the imdb id
     * @return the target for that movie
     */
    private WebTarget getDetailsTarget(String imdbId) {
        return movies.queryParam("i", imdbId).queryParam("plot", "short");
    }

    /**
     * turns the json for one movie into an object
     * @param response the json omdb sent back
     * @return the movie, or null if omdb didn't find one or the response couldn't be read
     */
    private MovieDetails readDetails(String response) {
        try {
            MovieDetails details = mapper.readValue(response, MovieDetails.class);
            if (details != null && "True".equals(details.getResponse())) {
                return details;
            }
            logger.debug("Omdb did not send back a movie");
        } catch (JsonProcessingException e) {
            logger.error("Cannot read the omdb response", e);
        }
        return null;
    }

    /**
     * @return the key from the environment or my local omdb.properties file
     */
    private String getApiKey() {
        String apiKey = System.getenv("OMDB_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            return apiKey;
        }
        try {
            Properties properties = loadProperties("/omdb.properties");
            return properties.getProperty("omdb.api.key", "");
        } catch (IOException e) {
            logger.error("Cannot load omdb.properties");
            return "";
        }
    }
}
