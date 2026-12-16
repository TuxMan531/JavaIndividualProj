package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** tests which movie cards show as saved for the user who is signed in */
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
        Set<String> savedImdbIds = discover.getSavedImdbIds(moviefan1);
        assertEquals(2, savedImdbIds.size()); // moviefan1 has dune (2021) and the matrix
        assertTrue(savedImdbIds.contains("tt1160419"));
        assertTrue(savedImdbIds.contains("tt0133093"));
    }

    /** verifies saving dune (2021) doesn't make dune (1984) look saved too */
    @Test
    void savedDuneIsOnlyThatRelease() {
        Set<String> savedImdbIds = discover.getSavedImdbIds(moviefan1);
        assertFalse(savedImdbIds.contains("tt0087182"));
    }

    /** verifies one user's saved movies don't show as saved for another user */
    @Test
    void leavesOutOtherUsersMovies() {
        Set<String> savedImdbIds = discover.getSavedImdbIds(moviefan2);
        assertEquals(1, savedImdbIds.size()); // moviefan2 only has dune (2021)
        assertFalse(savedImdbIds.contains("tt0133093")); // the matrix is on moviefan1's list
    }

    /** verifies nothing shows as saved when nobody is signed in */
    @Test
    void findsNothingWhenSignedOut() {
        assertTrue(discover.getSavedImdbIds(null).isEmpty());
    }
}
