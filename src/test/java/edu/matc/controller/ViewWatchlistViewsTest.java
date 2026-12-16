package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** tests which of the signed in user's movies show in the saved and watched views of the watchlist */
class ViewWatchlistViewsTest {

    ViewWatchlist viewWatchlist;
    EditWatchlist editWatchlist;
    User moviefan1;
    User moviefan2;

    /** puts the test database back to the sample data */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");

        viewWatchlist = new ViewWatchlist();
        editWatchlist = new EditWatchlist();
        moviefan1 = new User("moviefan1");
        moviefan1.setId(1);
        moviefan2 = new User("moviefan2");
        moviefan2.setId(2);
    }

    /** verifies saved only has the movies that aren't watched yet, entry 1 is moviefan1's dune (2021) */
    @Test
    void savedShowsUnwatchedEntries() {
        List<WatchlistEntry> saved = getViewEntries(moviefan1, "saved");
        assertEquals(1, saved.size());
        assertEquals(1, saved.get(0).getId());
        assertEquals("Dune", saved.get(0).getMovie().getTitle());
        assertFalse(saved.get(0).isWatched());
    }

    /** verifies watched only has the watched movies, entry 2 is moviefan1's watched matrix */
    @Test
    void watchedShowsWatchedEntries() {
        List<WatchlistEntry> watched = getViewEntries(moviefan1, "watched");
        assertEquals(1, watched.size());
        assertEquals(2, watched.get(0).getId());
        assertEquals("The Matrix", watched.get(0).getMovie().getTitle());
        assertTrue(watched.get(0).isWatched());
    }

    /** verifies a view that isn't saved or watched shows the saved movies */
    @Test
    void unknownViewShowsSavedEntries() {
        List<WatchlistEntry> entries = getViewEntries(moviefan1, "all");
        assertEquals(1, entries.size());
        assertEquals(1, entries.get(0).getId());
    }

    /** verifies each view only has the user's own movies, the watched matrix is on moviefan1's list */
    @Test
    void leavesOutOtherUsersEntries() {
        List<WatchlistEntry> saved = getViewEntries(moviefan2, "saved");
        assertEquals(1, saved.size());
        assertEquals(3, saved.get(0).getId()); // their own dune, not moviefan1's
        assertTrue(getViewEntries(moviefan2, "watched").isEmpty());
    }

    /** verifies posters are only looked up for the movies in the view that is showing */
    @Test
    void listsImdbIdsForViewOnly() {
        assertEquals(List.of("tt1160419"), viewWatchlist.getImdbIds(getViewEntries(moviefan1, "saved")));
        assertEquals(List.of("tt0133093"), viewWatchlist.getImdbIds(getViewEntries(moviefan1, "watched")));
    }

    /** verifies checking watched moves a saved movie to the watched view */
    @Test
    void checkingMovesEntryToWatched() {
        editWatchlist.changeEntry(moviefan1, "1", "setWatched", true);

        assertTrue(getViewEntries(moviefan1, "saved").isEmpty());
        assertEquals(2, getViewEntries(moviefan1, "watched").size()); // dune and the matrix
    }

    /** verifies unchecking watched moves the movie back to saved */
    @Test
    void uncheckingMovesEntryBackToSaved() {
        editWatchlist.changeEntry(moviefan1, "2", "setWatched", false);

        assertEquals(2, getViewEntries(moviefan1, "saved").size()); // dune and the matrix
        assertTrue(getViewEntries(moviefan1, "watched").isEmpty());
    }

    /** verifies removing a watched movie empties that view and leaves saved alone */
    @Test
    void removingFromWatchedKeepsSaved() {
        editWatchlist.changeEntry(moviefan1, "2", "remove", false);

        assertTrue(getViewEntries(moviefan1, "watched").isEmpty());
        assertEquals(1, getViewEntries(moviefan1, "saved").size());
    }

    /**
     * splits a user's list the way the watchlist page does
     * @param user the user
     * @param view the view from the url
     * @return that user's entries for the view
     */
    private List<WatchlistEntry> getViewEntries(User user, String view) {
        return viewWatchlist.getViewEntries(viewWatchlist.getEntries(user), ViewWatchlist.cleanView(view));
    }
}
