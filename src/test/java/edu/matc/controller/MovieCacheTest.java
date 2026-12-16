package edu.matc.controller;

import edu.matc.omdb.MovieDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** tests the cache of opened movies w made up details and dates so nothing depends on omdb or the clock */
class MovieCacheTest {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 16);
    static final LocalDate TOMORROW = LocalDate.of(2026, 12, 17);

    MovieCache movieCache;

    @BeforeEach
    void setUp() {
        movieCache = new MovieCache();
    }

    /** verifies a movie that was put in comes back for its imdb id, the same one and not a copy */
    @Test
    void findsCachedMovie() {
        MovieDetails dune = makeDetails("tt0087182");
        movieCache.put(dune, "user1", TODAY);

        assertSame(dune, movieCache.get("tt0087182", "user2", TODAY));
        assertEquals(1, movieCache.size());
    }

    /** verifies only the exact imdb id is a hit, dune (2021) isn't found from dune (1984) */
    @Test
    void missesMovieThatIsNotCached() {
        movieCache.put(makeDetails("tt0087182"), "user1", TODAY);

        assertNull(movieCache.get("tt1160419", "user1", TODAY));
        assertNull(movieCache.get("TT0087182", "user1", TODAY));
        assertEquals(0, movieCache.viewerCount("tt1160419"));
    }

    /** verifies the first copy stays when the same movie is put in twice */
    @Test
    void keepsFirstCopyOfMovie() {
        MovieDetails first = makeDetails("tt0087182");
        movieCache.put(first, "user1", TODAY);
        movieCache.put(makeDetails("tt0087182"), "user2", TODAY);

        assertSame(first, movieCache.get("tt0087182", null, TODAY));
        assertEquals(1, movieCache.size());
        assertEquals(2, movieCache.viewerCount("tt0087182"));
    }

    /** verifies reloading the page doesn't count the same viewer again */
    @Test
    void countsRepeatedViewerOnce() {
        movieCache.put(makeDetails("tt0087182"), "user1", TODAY);
        movieCache.get("tt0087182", "user1", TODAY);
        movieCache.get("tt0087182", "user1", TODAY);
        assertEquals(1, movieCache.viewerCount("tt0087182"));

        movieCache.get("tt0087182", "anon-a", TODAY);
        movieCache.get("tt0087182", "anon-a", TODAY);
        assertEquals(2, movieCache.viewerCount("tt0087182"));
    }

    /** verifies each movie counts its own viewers */
    @Test
    void countsViewersForEachMovie() {
        movieCache.put(makeDetails("tt0087182"), "user1", TODAY);
        movieCache.put(makeDetails("tt1160419"), "user1", TODAY);
        movieCache.get("tt1160419", "user2", TODAY);

        assertEquals(1, movieCache.viewerCount("tt0087182"));
        assertEquals(2, movieCache.viewerCount("tt1160419"));
    }

    /** verifies reading a movie to save it doesn't count as a viewer */
    @Test
    void readingWithoutViewerAddsNoCount() {
        movieCache.put(makeDetails("tt0087182"), "user1", TODAY);

        assertNotNull(movieCache.get("tt0087182", null, TODAY));
        assertEquals(1, movieCache.viewerCount("tt0087182"));
    }

    /** verifies the cache starts over on a new day */
    @Test
    void emptiesOnNewDay() {
        movieCache.put(makeDetails("tt0087182"), "user1", TODAY);
        assertNotNull(movieCache.get("tt0087182", "user1", TODAY));

        assertNull(movieCache.get("tt0087182", "user1", TOMORROW));
        assertEquals(0, movieCache.size());
    }

    /** verifies yesterday's viewers are gone too, the same viewer counts again on the new day */
    @Test
    void countsViewersAgainOnNewDay() {
        movieCache.put(makeDetails("tt0087182"), "user1", TODAY);
        movieCache.get("tt0087182", "user2", TODAY);

        movieCache.put(makeDetails("tt0087182"), "user1", TOMORROW);
        assertEquals(1, movieCache.viewerCount("tt0087182"));
    }

    /** verifies a full cache gives up the movie with the fewest viewers and the new movie gets in */
    @Test
    void removesMovieWithFewestViewersWhenFull() {
        fillCache();
        // everybody gets a second viewer except movie 7
        for (int i = 0; i < MovieCache.MAX_MOVIES; i++) {
            if (i != 7) {
                movieCache.get(makeId(i), "user2", TODAY);
            }
        }

        movieCache.put(makeDetails("tt0087182"), "user3", TODAY);
        assertEquals(MovieCache.MAX_MOVIES, movieCache.size());
        assertNull(movieCache.get(makeId(7), null, TODAY));
        assertNotNull(movieCache.get(makeId(0), null, TODAY));
        assertNotNull(movieCache.get("tt0087182", null, TODAY));
    }

    /** verifies when the viewers are tied the movie that was used longest ago goes */
    @Test
    void removesLeastRecentlyUsedOnTie() {
        fillCache();
        // movie 0 went in first, opening it again makes movie 1 the oldest. user1 doesn't count twice
        movieCache.get(makeId(0), "user1", TODAY);

        movieCache.put(makeDetails("tt0087182"), "user1", TODAY);
        assertEquals(MovieCache.MAX_MOVIES, movieCache.size());
        assertNull(movieCache.get(makeId(1), null, TODAY));
        assertNotNull(movieCache.get(makeId(0), null, TODAY));
        assertNotNull(movieCache.get("tt0087182", null, TODAY));
    }

    /** verifies a new movie always gets in, even when every cached movie has more viewers than it */
    @Test
    void alwaysLetsNewMovieIn() {
        fillCache();
        for (int i = 0; i < MovieCache.MAX_MOVIES; i++) {
            movieCache.get(makeId(i), "user2", TODAY);
        }

        movieCache.put(makeDetails("tt0087182"), "user3", TODAY);
        assertNotNull(movieCache.get("tt0087182", null, TODAY));
        assertEquals(MovieCache.MAX_MOVIES, movieCache.size());
        assertNull(movieCache.get(makeId(0), null, TODAY)); // tied at 2 viewers, movie 0 was the oldest
    }

    /** verifies nothing goes in without a real imdb id to find it by */
    @Test
    void leavesOutMovieWithoutImdbId() {
        movieCache.put(null, "user1", TODAY);
        movieCache.put(makeDetails(null), "user1", TODAY);
        movieCache.put(makeDetails("not an id"), "user1", TODAY);

        assertEquals(0, movieCache.size());
    }

    /** fills the cache with movies 0 to 49 in order, each opened by user1 */
    private void fillCache() {
        for (int i = 0; i < MovieCache.MAX_MOVIES; i++) {
            movieCache.put(makeDetails(makeId(i)), "user1", TODAY);
        }
    }

    /**
     * @param number which made up movie
     * @return an imdb id for it, like tt1000007
     */
    private String makeId(int number) {
        return "tt" + (1000000 + number);
    }

    /**
     * makes a movie the way it looks after the movie page cleaned it up
     * @param imdbId the imdb id
     * @return the details
     */
    private MovieDetails makeDetails(String imdbId) {
        MovieDetails details = new MovieDetails();
        details.setTitle("Movie " + imdbId);
        details.setYear("1984");
        details.setImdbID(imdbId);
        details.setType("movie");
        return details;
    }
}
