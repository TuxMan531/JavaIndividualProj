package edu.matc.controller;

import edu.matc.omdb.MovieDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** tests the hot movie ranking and the daily lookup w made up omdb data so the tests can run offline */
class MovieCatalogTest {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 16);
    static final long NOW = 1000000;

    MovieCatalog catalog;
    int lookups;
    boolean omdbDown;
    String releaseDate;

    /** makes a catalog that counts its lookups and answers them without going to omdb */
    @BeforeEach
    void setUp() {
        lookups = 0;
        omdbDown = false;
        releaseDate = "1 Dec 2026";
        catalog = new MovieCatalog(null) {
            @Override
            Map<String, MovieDetails> lookUp(List<String> imdbIds) {
                lookups++;
                Map<String, MovieDetails> details = new HashMap<>();
                if (!omdbDown) {
                    for (String imdbId : imdbIds) {
                        details.put(imdbId, makeMovie(imdbId, releaseDate, "100"));
                    }
                }
                return details;
            }
        };
    }

    /** verifies the movie with the most votes is first and the commas in the count don't get in the way */
    @Test
    void ranksHotMoviesByVotes() {
        List<MovieDetails> pool = new ArrayList<>();
        pool.add(makeMovie("tt0000001", "20 Nov 2026", "9,500"));
        pool.add(makeMovie("tt0000002", "06 Nov 2026", "1,234,567"));
        pool.add(makeMovie("tt0000003", "27 Nov 2026", "12,000"));

        List<MovieDetails> hotMovies = catalog.rankHotMovies(pool, TODAY);
        assertEquals(3, hotMovies.size());
        assertEquals("tt0000002", hotMovies.get(0).getImdbID());
        assertEquals("tt0000003", hotMovies.get(1).getImdbID());
        assertEquals("tt0000001", hotMovies.get(2).getImdbID());
    }

    /** verifies a movie omdb has no vote count for goes after the ones that have votes */
    @Test
    void ranksMoviesWithoutVotesLast() {
        List<MovieDetails> pool = new ArrayList<>();
        pool.add(makeMovie("tt0000001", "11 Dec 2026", "N/A"));
        pool.add(makeMovie("tt0000002", "04 Dec 2026", null));
        pool.add(makeMovie("tt0000003", "02 Oct 2026", "5"));

        List<MovieDetails> hotMovies = catalog.rankHotMovies(pool, TODAY);
        assertEquals("tt0000003", hotMovies.get(0).getImdbID());
        assertEquals("tt0000001", hotMovies.get(1).getImdbID()); // no votes for either, the newer one is first
        assertEquals("tt0000002", hotMovies.get(2).getImdbID());
    }

    /** verifies two movies with the same votes are listed newest first */
    @Test
    void ranksNewerMovieFirstOnTie() {
        List<MovieDetails> pool = new ArrayList<>();
        pool.add(makeMovie("tt0000001", "02 Oct 2026", "2,000"));
        pool.add(makeMovie("tt0000002", "13 Nov 2026", "2,000"));

        List<MovieDetails> hotMovies = catalog.rankHotMovies(pool, TODAY);
        assertEquals("tt0000002", hotMovies.get(0).getImdbID());
        assertEquals("tt0000001", hotMovies.get(1).getImdbID());
    }

    /** verifies the first and last day of the 3 months count and the days around them don't */
    @Test
    void keepsOnlyMoviesFromPastThreeMonths() {
        List<MovieDetails> pool = new ArrayList<>();
        pool.add(makeMovie("tt0000001", "15 Sep 2026", "900")); // a day too old
        pool.add(makeMovie("tt0000002", "16 Sep 2026", "800"));
        pool.add(makeMovie("tt0000003", "16 Dec 2026", "700")); // out today
        pool.add(makeMovie("tt0000004", "17 Dec 2026", "600")); // out tomorrow

        List<MovieDetails> hotMovies = catalog.rankHotMovies(pool, TODAY);
        assertEquals(2, hotMovies.size());
        assertEquals("tt0000002", hotMovies.get(0).getImdbID());
        assertEquals("tt0000003", hotMovies.get(1).getImdbID());
    }

    /** verifies an upcoming movie shows up by itself once its release date comes */
    @Test
    void addsUpcomingMovieOnReleaseDay() {
        List<MovieDetails> pool = new ArrayList<>();
        pool.add(makeMovie("tt0000001", "18 Dec 2026", "N/A"));

        assertTrue(catalog.rankHotMovies(pool, TODAY).isEmpty());
        assertEquals(1, catalog.rankHotMovies(pool, LocalDate.of(2026, 12, 18)).size());
    }

    /** verifies a movie without a release date omdb can read is left out */
    @Test
    void leavesOutMovieWithoutReleaseDate() {
        List<MovieDetails> pool = new ArrayList<>();
        pool.add(makeMovie("tt0000001", "N/A", "900"));
        pool.add(makeMovie("tt0000002", null, "800"));

        assertTrue(catalog.rankHotMovies(pool, TODAY).isEmpty());
    }

    /** verifies the vote count turns into a number and anything else sorts last */
    @Test
    void parsesVotes() {
        assertEquals(1234567, catalog.parseVotes("1,234,567"));
        assertEquals(42, catalog.parseVotes("42"));
        assertEquals(-1, catalog.parseVotes("N/A"));
        assertEquals(-1, catalog.parseVotes(null));
    }

    /** verifies the five rows come back in page order with 8 movies each and no movie twice */
    @Test
    void buildsRowsInOrderWithoutRepeats() {
        Map<String, List<MovieDetails>> rows = catalog.getRows(TODAY, NOW);
        assertEquals(List.of("Featured movies", "Hot movies", "Animation", "Action", "Sci-fi"),
                new ArrayList<>(rows.keySet()));

        List<String> imdbIds = new ArrayList<>();
        for (List<MovieDetails> movies : rows.values()) {
            assertEquals(8, movies.size());
            for (MovieDetails movie : movies) {
                assertFalse(imdbIds.contains(movie.getImdbID()));
                imdbIds.add(movie.getImdbID());
            }
        }
        // the first five featured movies are the ones discover always had
        assertEquals(List.of("tt0816692", "tt0133093", "tt0468569", "tt0111161", "tt1160419"), imdbIds.subList(0, 5));
    }

    /** verifies a second visit on the same day uses the rows from the first one */
    @Test
    void looksRowsUpOnceADay() {
        Map<String, List<MovieDetails>> rows = catalog.getRows(TODAY, NOW);
        assertEquals(5, lookups); // one for each row

        assertSame(rows, catalog.getRows(TODAY, NOW + 60 * 60 * 1000));
        assertEquals(5, lookups);
    }

    /** verifies the rows are looked up again the next day */
    @Test
    void looksRowsUpAgainNextDay() {
        catalog.getRows(TODAY, NOW);
        catalog.getRows(TODAY.plusDays(1), NOW);
        assertEquals(10, lookups);
    }

    /** verifies the hot row drops out when nothing in the pool was released in the past 3 months */
    @Test
    void leavesOutHotRowWithoutNewMovies() {
        releaseDate = "14 Dec 1984";
        Map<String, List<MovieDetails>> rows = catalog.getRows(TODAY, NOW);
        assertEquals(4, rows.size());
        assertFalse(rows.containsKey(MovieCatalog.HOT));
    }

    /** verifies there are no rows and only one lookup is waited on when omdb doesn't answer */
    @Test
    void stopsLookingWhenOmdbIsDown() {
        omdbDown = true;
        assertTrue(catalog.getRows(TODAY, NOW).isEmpty());
        assertEquals(1, lookups);
    }

    /** verifies a failed lookup isn't tried again until five minutes have gone by */
    @Test
    void waitsBeforeTryingOmdbAgain() {
        omdbDown = true;
        catalog.getRows(TODAY, NOW);

        omdbDown = false;
        assertTrue(catalog.getRows(TODAY, NOW + MovieCatalog.RETRY_WAIT - 1).isEmpty());
        assertEquals(1, lookups);

        assertEquals(5, catalog.getRows(TODAY, NOW + MovieCatalog.RETRY_WAIT).size());
        assertEquals(6, lookups);
    }

    /** verifies yesterday's rows stay on the page when omdb is down for today's lookup */
    @Test
    void keepsOldRowsWhenOmdbGoesDown() {
        catalog.getRows(TODAY, NOW);

        omdbDown = true;
        Map<String, List<MovieDetails>> rows = catalog.getRows(TODAY.plusDays(1), NOW);
        assertEquals(5, rows.size());
        assertEquals(8, rows.get("Featured movies").size());
    }

    /**
     * makes a movie the way omdb sends its details
     * @param imdbId the imdb id
     * @param released the release date as text, like 14 Dec 1984
     * @param imdbVotes the vote count as text
     * @return the movie
     */
    private MovieDetails makeMovie(String imdbId, String released, String imdbVotes) {
        MovieDetails movie = new MovieDetails();
        movie.setImdbID(imdbId);
        movie.setReleased(released);
        movie.setImdbVotes(imdbVotes);
        return movie;
    }
}
