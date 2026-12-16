package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** tests which watchlist entry the movie page shows for the user who is signed in */
class ViewMovieSavedTest {

    ViewMovie viewMovie;
    User moviefan1;
    User moviefan2;

    /** puts the test database back to the sample data */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");

        viewMovie = new ViewMovie();
        moviefan1 = new User("moviefan1");
        moviefan1.setId(1);
        moviefan2 = new User("moviefan2");
        moviefan2.setId(2);
    }

    /** verifies a saved movie is found with its watched status, entry 2 is moviefan1's watched matrix */
    @Test
    void findsWatchedEntryForUser() {
        WatchlistEntry entry = viewMovie.findEntry(moviefan1, "tt0133093");
        assertNotNull(entry);
        assertEquals(2, entry.getId());
        assertEquals("The Matrix", entry.getMovie().getTitle());
        assertTrue(entry.isWatched());
    }

    /** verifies a saved movie that hasn't been watched is found too, entry 1 is moviefan1's dune (2021) */
    @Test
    void findsUnwatchedEntryForUser() {
        WatchlistEntry entry = viewMovie.findEntry(moviefan1, "tt1160419");
        assertNotNull(entry);
        assertEquals(1, entry.getId());
        assertFalse(entry.isWatched());
    }

    /** verifies saving dune (2021) doesn't make the page for dune (1984) look saved too */
    @Test
    void savedDuneIsOnlyThatRelease() {
        assertNull(viewMovie.findEntry(moviefan1, "tt0087182"));
    }

    /** verifies each user gets their own entry for a movie they both saved */
    @Test
    void findsEachUsersOwnEntry() {
        assertEquals(1, viewMovie.findEntry(moviefan1, "tt1160419").getId());
        assertEquals(3, viewMovie.findEntry(moviefan2, "tt1160419").getId());
    }

    /** verifies a movie on someone else's watchlist doesn't show as saved, the matrix is on moviefan1's list */
    @Test
    void leavesOutOtherUsersEntry() {
        assertNull(viewMovie.findEntry(moviefan2, "tt0133093"));
    }

    /** verifies there is no entry to show when nobody is signed in */
    @Test
    void findsNothingWhenSignedOut() {
        assertNull(viewMovie.findEntry(null, "tt1160419"));
    }
}
