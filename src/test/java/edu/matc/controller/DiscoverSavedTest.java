package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** tests which movie cards show as saved or watched for the user who is signed in */
class DiscoverSavedTest {

    Discover discover;
    User moviefan1;
    User moviefan2;

    /** puts the test database back to the sample data */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");

        discover = new Discover();
        moviefan1 = new User("moviefan1");
        moviefan1.setId(1);
        moviefan2 = new User("moviefan2");
        moviefan2.setId(2);
    }

    /** verifies a user's saved movies are found by their imdb ids */
    @Test
    void findsSavedMoviesForUser() {
        Map<String, WatchlistEntry> savedEntries = discover.getSavedEntries(moviefan1);
        assertEquals(2, savedEntries.size()); // moviefan1 has dune (2021) and the matrix
        assertTrue(savedEntries.containsKey("tt1160419"));
        assertTrue(savedEntries.containsKey("tt0133093"));
    }

    /** verifies each card gets the entry its watched button changes, entry 2 is the matrix and starts out watched */
    @Test
    void findsWatchedStatusForSavedMovies() {
        Map<String, WatchlistEntry> savedEntries = discover.getSavedEntries(moviefan1);
        assertEquals(1, savedEntries.get("tt1160419").getId());
        assertFalse(savedEntries.get("tt1160419").isWatched());
        assertEquals(2, savedEntries.get("tt0133093").getId());
        assertTrue(savedEntries.get("tt0133093").isWatched());
    }

    /** verifies saving dune (2021) doesn't make dune (1984) look saved too */
    @Test
    void savedDuneIsOnlyThatRelease() {
        Map<String, WatchlistEntry> savedEntries = discover.getSavedEntries(moviefan1);
        assertFalse(savedEntries.containsKey("tt0087182"));
    }

    /** verifies one user's saved movies don't show as saved for another user */
    @Test
    void leavesOutOtherUsersMovies() {
        Map<String, WatchlistEntry> savedEntries = discover.getSavedEntries(moviefan2);
        assertEquals(1, savedEntries.size()); // moviefan2 only has dune (2021)
        assertFalse(savedEntries.containsKey("tt0133093")); // the matrix is on moviefan1's list
        assertEquals(3, savedEntries.get("tt1160419").getId()); // their own entry, not moviefan1's
    }

    /** verifies nothing shows as saved when nobody is signed in */
    @Test
    void findsNothingWhenSignedOut() {
        assertTrue(discover.getSavedEntries(null).isEmpty());
    }
}
