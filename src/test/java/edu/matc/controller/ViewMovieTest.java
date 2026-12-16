package edu.matc.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.matc.omdb.MovieDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/** tests how a movie gets ready for its own page w made up omdb data so the tests can run offline */
class ViewMovieTest {

    static final String POSTER = "https://m.media-amazon.com/images/M/poster.jpg";

    ViewMovie viewMovie;

    @BeforeEach
    void setUp() {
        viewMovie = new ViewMovie();
    }

    /** verifies jackson reads everything the movie page shows out of the json omdb sends for one movie */
    @Test
    void readsDetailsFromOmdbJson() throws IOException {
        String json = "{\"Title\":\"Dune\",\"Year\":\"1984\",\"Rated\":\"PG-13\",\"Released\":\"14 Dec 1984\""
                + ",\"Runtime\":\"137 min\",\"Genre\":\"Action, Adventure, Sci-Fi\",\"Director\":\"David Lynch\""
                + ",\"Actors\":\"Kyle MacLachlan, Virginia Madsen, Francesca Annis\",\"Plot\":\"the 1984 plot\""
                + ",\"Poster\":\"" + POSTER + "\",\"imdbRating\":\"6.3\",\"imdbID\":\"tt0087182\""
                + ",\"Type\":\"movie\",\"Response\":\"True\"}";

        MovieDetails movie = new ObjectMapper().readValue(json, MovieDetails.class);
        assertEquals("Dune", movie.getTitle());
        assertEquals("1984", movie.getYear());
        assertEquals("14 Dec 1984", movie.getReleased());
        assertEquals("137 min", movie.getRuntime());
        assertEquals("6.3", movie.getImdbRating());
        assertEquals("Action, Adventure, Sci-Fi", movie.getGenre());
        assertEquals("the 1984 plot", movie.getPlot());
        assertEquals("David Lynch", movie.getDirector());
        assertEquals("Kyle MacLachlan, Virginia Madsen, Francesca Annis", movie.getActors());
        assertEquals(POSTER, movie.getPoster());
        assertEquals("tt0087182", movie.getImdbID());
    }

    /** verifies the details omdb has are left the way it sent them */
    @Test
    void keepsDetailsOmdbHas() {
        MovieDetails movie = makeDetails("14 Dec 1984", "137 min", "6.3");
        movie.setPoster(POSTER);
        movie.setGenre("Action, Adventure, Sci-Fi");
        movie.setPlot("the 1984 plot");
        movie.setDirector("David Lynch");
        movie.setActors("Kyle MacLachlan, Virginia Madsen");

        viewMovie.cleanDetails(movie);
        assertEquals("Dune", movie.getTitle());
        assertEquals("1984", movie.getYear());
        assertEquals("14 Dec 1984", movie.getReleased());
        assertEquals("137 min", movie.getRuntime());
        assertEquals("6.3", movie.getImdbRating());
        assertEquals("Action, Adventure, Sci-Fi", movie.getGenre());
        assertEquals("the 1984 plot", movie.getPlot());
        assertEquals("David Lynch", movie.getDirector());
        assertEquals("Kyle MacLachlan, Virginia Madsen", movie.getActors());
        assertEquals(POSTER, movie.getPoster());
    }

    /** verifies N/A and missing details are cleared so the page skips them, the title stays */
    @Test
    void clearsDetailsOmdbDoesNotHave() {
        MovieDetails movie = makeDetails("N/A", "N/A", "N/A");
        movie.setPoster("N/A");
        movie.setGenre("N/A");
        movie.setPlot("N/A");
        movie.setDirector(" ");
        // nothing at all for the actors

        viewMovie.cleanDetails(movie);
        assertEquals("Dune", movie.getTitle());
        assertNull(movie.getReleased());
        assertNull(movie.getRuntime());
        assertNull(movie.getImdbRating());
        assertNull(movie.getGenre());
        assertNull(movie.getPlot());
        assertNull(movie.getDirector());
        assertNull(movie.getActors());
        assertNull(movie.getPoster());
    }

    /** verifies only a real https link is used as the poster */
    @Test
    void clearsPosterThatIsNotHttps() {
        MovieDetails movie = makeDetails("14 Dec 1984", "137 min", "6.3");
        movie.setPoster("javascript:alert(1)");

        viewMovie.cleanDetails(movie);
        assertNull(movie.getPoster());
    }

    /** verifies a movie opened from discover only has its id in the url */
    @Test
    void buildsMovieUrl() {
        assertEquals("/movie?id=tt0087182", ViewMovie.movieUrl("tt0087182", null, null, null));
        assertEquals("/movie?id=tt0087182", ViewMovie.movieUrl("tt0087182", "   ", "", ""));
    }

    /** verifies the search stays in the url so the back link can return to the results */
    @Test
    void keepsSearchInMovieUrl() {
        assertEquals("/movie?id=tt0087182&q=Dune", ViewMovie.movieUrl("tt0087182", " Dune ", null, null));
        assertEquals("/movie?id=tt15239678&q=Dune%3A+Part+Two%26x%3D1",
                ViewMovie.movieUrl("tt15239678", "Dune: Part Two&x=1", null, null));
    }

    /** verifies a movie opened from the watchlist goes back to the watchlist */
    @Test
    void keepsWatchlistInMovieUrl() {
        assertEquals("/movie?id=tt0133093&from=watchlist", ViewMovie.movieUrl("tt0133093", null, "watchlist", null));
    }

    /** verifies a movie opened from the watched view goes back to that view, and saved doesn't need to be in the url */
    @Test
    void keepsWatchedViewInMovieUrl() {
        assertEquals("/movie?id=tt0133093&from=watchlist&view=watched",
                ViewMovie.movieUrl("tt0133093", null, "watchlist", "watched"));
        assertEquals("/movie?id=tt1160419&from=watchlist", ViewMovie.movieUrl("tt1160419", null, "watchlist", "saved"));
    }

    /** verifies a view that isn't watched is left out, and so is a view on a movie that wasn't opened from the watchlist */
    @Test
    void leavesOutUnknownView() {
        assertEquals("/movie?id=tt0133093&from=watchlist",
                ViewMovie.movieUrl("tt0133093", null, "watchlist", "https://example.com"));
        assertEquals("/movie?id=tt0133093&from=watchlist",
                ViewMovie.movieUrl("tt0133093", null, "watchlist", "watched&from=x"));
        assertEquals("/movie?id=tt0133093", ViewMovie.movieUrl("tt0133093", null, null, "watched"));
    }

    /** verifies from can't be used to send someone to another page or site */
    @Test
    void leavesOutUnknownFrom() {
        assertEquals("/movie?id=tt0133093", ViewMovie.movieUrl("tt0133093", null, "https://example.com", null));
        assertEquals("/movie?id=tt0133093", ViewMovie.movieUrl("tt0133093", null, "/logOut", null));
    }

    /** verifies a search that is too long to run isn't carried along */
    @Test
    void leavesOutSearchThatIsTooLong() {
        String longQuery = "a".repeat(Discover.MAX_QUERY_LENGTH + 1);
        assertEquals("", ViewMovie.cleanQuery(longQuery));
        assertEquals("", ViewMovie.cleanQuery(null));
        assertEquals("Dune", ViewMovie.cleanQuery(" Dune "));
        assertEquals("/movie?id=tt0087182", ViewMovie.movieUrl("tt0087182", longQuery, null, null));
    }

    /**
     * makes dune (1984) the way omdb sends it back for its imdb id
     * @param released the release date
     * @param runtime the runtime
     * @param imdbRating the imdb rating
     * @return the details
     */
    private MovieDetails makeDetails(String released, String runtime, String imdbRating) {
        MovieDetails details = new MovieDetails();
        details.setTitle("Dune");
        details.setYear("1984");
        details.setImdbID("tt0087182");
        details.setType("movie");
        details.setReleased(released);
        details.setRuntime(runtime);
        details.setImdbRating(imdbRating);
        return details;
    }
}
