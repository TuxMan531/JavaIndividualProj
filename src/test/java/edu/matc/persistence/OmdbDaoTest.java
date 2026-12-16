package edu.matc.persistence;

import edu.matc.omdb.MovieDetails;
import edu.matc.omdb.SearchItem;
import edu.matc.omdb.SearchResults;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** calls omdb so these tests need a key in omdb.properties */
class OmdbDaoTest {

    private static OmdbDao dao;

    @BeforeAll
    static void setUp() {
        dao = new OmdbDao();
    }

    @AfterAll
    static void tearDown() {
        dao.close();
    }

    /** verifies the search finds both the 1984 and 2021 versions of dune */
    @Test
    void findsBothDunes() {
        SearchResults results = dao.searchByTitle("Dune");
        assertEquals("True", results.getResponse());

        SearchItem newDune = findByImdbId(results, "tt1160419");
        assertEquals("Dune", newDune.getTitle());
        assertEquals("2021", newDune.getYear());

        SearchItem oldDune = findByImdbId(results, "tt0087182");
        assertEquals("Dune", oldDune.getTitle());
        assertEquals("1984", oldDune.getYear());
    }

    /** verifies every result has what a movie card needs */
    @Test
    void resultsHaveTitleYearAndId() {
        SearchResults results = dao.searchByTitle("The Matrix");
        assertFalse(results.getSearch().isEmpty());
        for (SearchItem movie : results.getSearch()) {
            assertNotNull(movie.getTitle());
            assertNotNull(movie.getYear());
            assertTrue(movie.getImdbID().startsWith("tt"));
            assertEquals("movie", movie.getType());
        }
    }

    /** verifies omdb returns an error when nothing matches */
    @Test
    void findsNothingForMadeUpTitle() {
        SearchResults results = dao.searchByTitle("zzqqxx not a real movie zzqqxx");
        assertEquals("False", results.getResponse());
        assertNull(results.getSearch());
        assertNotNull(results.getError());
    }

    /** verifies a title with characters that mean something in a url is searched as plain text */
    @Test
    void searchesTitleWithSpecialCharacters() {
        SearchResults results = dao.searchByTitle("zzqqxx {title} 100% & more zzqqxx");
        assertEquals("False", results.getResponse());
        assertNull(results.getSearch());
    }

    /** verifies a movie looked up by its imdb id has what gets saved and shown */
    @Test
    void findsDuneByImdbId() {
        MovieDetails movie = dao.getByImdbId("tt0087182");
        assertEquals("Dune", movie.getTitle());
        assertEquals("1984", movie.getYear());
        assertEquals("tt0087182", movie.getImdbID());
        assertEquals("movie", movie.getType());
        assertNotNull(movie.getPlot());
        assertNotNull(movie.getPoster());
        // the movie page shows these too
        assertEquals("David Lynch", movie.getDirector());
        assertNotNull(movie.getReleased());
        assertNotNull(movie.getRuntime());
        assertNotNull(movie.getGenre());
        assertNotNull(movie.getActors());
        assertNotNull(movie.getImdbRating());
    }

    /** verifies an imdb id omdb doesn't have gives back null and not an empty movie */
    @Test
    void findsNothingForMadeUpImdbId() {
        assertNull(dao.getByImdbId("tt0000000"));
    }

    /** verifies looking up both dunes at once keeps each one under its own id */
    @Test
    void findsBothDunesByImdbIds() {
        Map<String, MovieDetails> movies = dao.getByImdbIds(List.of("tt1160419", "tt0087182"));
        assertEquals(2, movies.size());
        assertEquals("2021", movies.get("tt1160419").getYear());
        assertEquals("1984", movies.get("tt0087182").getYear());
    }

    /** verifies a made up id in the list is left out and the real movie still comes back */
    @Test
    void leavesOutMadeUpImdbId() {
        Map<String, MovieDetails> movies = dao.getByImdbIds(List.of("tt0087182", "tt0000000"));
        assertEquals(1, movies.size());
        assertEquals("Dune", movies.get("tt0087182").getTitle());
    }

    /**
     * finds a movie by its imdb id or fails the test
     * @param results the search results
     * @param imdbId the imdb id to look for
     * @return the movie with that id
     */
    private SearchItem findByImdbId(SearchResults results, String imdbId) {
        for (SearchItem movie : results.getSearch()) {
            if (movie.getImdbID().equals(imdbId)) {
                return movie;
            }
        }
        fail("no movie with imdb id " + imdbId + " in the results");
        return null;
    }
}
