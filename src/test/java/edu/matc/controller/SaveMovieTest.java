package edu.matc.controller;

import edu.matc.entity.Movie;
import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.omdb.MovieDetails;
import edu.matc.persistence.GenericDao;
import edu.matc.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** tests saving a movie from the search results, the details are made up here so omdb isn't needed */
class SaveMovieTest {

    SaveMovie saveMovie;
    User moviefan1;
    User moviefan2;
    GenericDao<Movie> movieDao;
    GenericDao<WatchlistEntry> entryDao;

    /** puts the test database back to the sample data */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");

        saveMovie = new SaveMovie();
        moviefan1 = new User("moviefan1");
        moviefan1.setId(1);
        moviefan2 = new User("moviefan2");
        moviefan2.setId(2);
        movieDao = new GenericDao<>(Movie.class);
        entryDao = new GenericDao<>(WatchlistEntry.class);
    }

    /** verifies a movie nobody saved before gets added and put on the user's watchlist unwatched */
    @Test
    void savesNewMovie() {
        User user = moviefan2;
        saveMovie.saveToWatchlist(user, makeDetails("The Dark Knight", "2008", "tt0468569"), false);

        List<Movie> movies = movieDao.getByPropertyEqual("imdbId", "tt0468569");
        assertEquals(1, movies.size());
        assertEquals("The Dark Knight", movies.get(0).getTitle());
        assertEquals(2008, movies.get(0).getReleaseYear());

        WatchlistEntry entry = findEntry(user, "tt0468569");
        assertNotNull(entry);
        assertFalse(entry.isWatched());
    }

    /** verifies saving a movie that is already in the movie table uses that row */
    @Test
    void reusesExistingMovie() {
        User user = moviefan2;
        saveMovie.saveToWatchlist(user, makeDetails("Interstellar", "2014", "tt0816692"), false);

        assertEquals(4, movieDao.getAll().size()); // still the 4 in cleandb.sql
        assertEquals(3, findEntry(user, "tt0816692").getMovie().getId());
    }

    /** verifies saving the same movie twice only adds it once */
    @Test
    void savingTwiceKeepsOneEntry() {
        User user = moviefan2;
        MovieDetails details = makeDetails("The Dark Knight", "2008", "tt0468569");
        saveMovie.saveToWatchlist(user, details, false);
        saveMovie.saveToWatchlist(user, details, false);

        assertEquals(2, entryDao.getByPropertyEqual("user", user).size()); // dune from cleandb.sql and this one
        assertEquals(1, movieDao.getByPropertyEqual("imdbId", "tt0468569").size());
    }

    /** verifies saving a movie that was already on the watchlist leaves the list alone */
    @Test
    void savingSeededMovieAgainChangesNothing() {
        User user = moviefan1;
        saveMovie.saveToWatchlist(user, makeDetails("The Matrix", "1999", "tt0133093"), false);

        assertEquals(2, entryDao.getByPropertyEqual("user", user).size());
        assertTrue(entryDao.getById(2).isWatched()); // still watched like in cleandb.sql
    }

    /** verifies two users saving the same new movie share one movie row and each get an entry */
    @Test
    void twoUsersShareOneMovie() {
        MovieDetails details = makeDetails("The Dark Knight", "2008", "tt0468569");
        saveMovie.saveToWatchlist(moviefan1, details, false);
        saveMovie.saveToWatchlist(moviefan2, details, false);

        assertEquals(1, movieDao.getByPropertyEqual("imdbId", "tt0468569").size());
        assertNotNull(findEntry(moviefan1, "tt0468569"));
        assertNotNull(findEntry(moviefan2, "tt0468569"));
    }

    /** verifies saving dune (1984) saves that release and not the 2021 one */
    @Test
    void savesOnlyThatRelease() {
        User user = moviefan1;
        saveMovie.saveToWatchlist(user, makeDetails("Dune", "1984", "tt0087182"), false);

        WatchlistEntry entry = findEntry(user, "tt0087182");
        assertEquals(2, entry.getMovie().getId());
        assertEquals(1984, entry.getMovie().getReleaseYear());
        assertEquals(3, entryDao.getByPropertyEqual("user", user).size()); // both dunes and the matrix
    }

    /** verifies a save only changes that user's watchlist */
    @Test
    void savingLeavesOtherUsersWatchlistAlone() {
        saveMovie.saveToWatchlist(moviefan2, makeDetails("Interstellar", "2014", "tt0816692"), false);
        assertEquals(2, entryDao.getByPropertyEqual("user", moviefan1).size());
    }

    /** verifies mark as watched on a movie that isn't saved yet saves it already watched */
    @Test
    void savesNewMovieAsWatched() {
        User user = moviefan2;
        saveMovie.saveToWatchlist(user, makeDetails("Interstellar", "2014", "tt0816692"), true);

        assertTrue(findEntry(user, "tt0816692").isWatched());
        assertEquals(2, entryDao.getByPropertyEqual("user", user).size()); // dune from cleandb.sql and this one
    }

    /** verifies mark as watched on a movie that was already saved marks that entry, entry 1 starts out unwatched */
    @Test
    void marksSeededMovieWatchedWithoutSavingAgain() {
        User user = moviefan1;
        saveMovie.saveToWatchlist(user, makeDetails("Dune", "2021", "tt1160419"), true);

        assertEquals(2, entryDao.getByPropertyEqual("user", user).size());
        assertTrue(entryDao.getById(1).isWatched());
        assertFalse(entryDao.getById(3).isWatched()); // entry 3 is moviefan2's dune
    }

    /** verifies the seeded movie is found by its imdb id and not added again */
    @Test
    void findsSeededMovieByImdbId() {
        Movie movie = saveMovie.findOrCreateMovie(makeDetails("Dune", "2021", "tt1160419"));
        assertEquals(1, movie.getId());
        assertEquals(4, movieDao.getAll().size());
    }

    /** verifies only ids shaped like an imdb id are looked up */
    @Test
    void checksImdbIdShape() {
        assertTrue(SaveMovie.isImdbId("tt0087182"));
        assertTrue(SaveMovie.isImdbId("tt10872600"));
        assertFalse(SaveMovie.isImdbId(null));
        assertFalse(SaveMovie.isImdbId(""));
        assertFalse(SaveMovie.isImdbId("0087182"));
        assertFalse(SaveMovie.isImdbId("tt0087182&apikey=x"));
        assertFalse(SaveMovie.isImdbId("tt12"));
    }

    /** verifies the year text from omdb turns into a number, and 0 when it isn't a year */
    @Test
    void parsesYear() {
        assertEquals(1984, saveMovie.parseYear("1984"));
        assertEquals(2011, saveMovie.parseYear("2011–2019"));
        assertEquals(0, saveMovie.parseYear("N/A"));
        assertEquals(0, saveMovie.parseYear(""));
        assertEquals(0, saveMovie.parseYear(null));
    }

    /**
     * makes a movie the way omdb sends it back for an imdb id
     * @param title the title
     * @param year the year as text
     * @param imdbId the imdb id
     * @return the details
     */
    private MovieDetails makeDetails(String title, String year, String imdbId) {
        MovieDetails details = new MovieDetails();
        details.setTitle(title);
        details.setYear(year);
        details.setImdbID(imdbId);
        details.setType("movie");
        return details;
    }

    /**
     * looks through a user's watchlist for a movie
     * @param user the user
     * @param imdbId the imdb id to look for
     * @return the user's entry for that movie, or null if it isn't on their watchlist
     */
    private WatchlistEntry findEntry(User user, String imdbId) {
        for (WatchlistEntry entry : entryDao.getByPropertyEqual("user", user)) {
            if (entry.getMovie().getImdbId().equals(imdbId)) {
                return entry;
            }
        }
        return null;
    }
}
