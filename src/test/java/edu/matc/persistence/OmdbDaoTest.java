package edu.matc.persistence;

import edu.matc.omdb.SearchItem;
import edu.matc.omdb.SearchResults;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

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
