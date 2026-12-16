package edu.matc.controller;

import edu.matc.entity.Movie;
import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.persistence.GenericDao;
import edu.matc.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** tests that a user can only change entries on their own watchlist */
class EditWatchlistTest {

    EditWatchlist editWatchlist;
    User moviefan1;
    User moviefan2;
    GenericDao<WatchlistEntry> entryDao;

    /** puts the test database back to the sample data */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");

        editWatchlist = new EditWatchlist();
        moviefan1 = new User("moviefan1");
        moviefan1.setId(1);
        moviefan2 = new User("moviefan2");
        moviefan2.setId(2);
        entryDao = new GenericDao<>(WatchlistEntry.class);
    }

    /** verifies a user's own entry is found with its movie */
    @Test
    void findsOwnEntry() {
        WatchlistEntry entry = editWatchlist.findOwnEntry(moviefan1, "2");
        assertNotNull(entry);
        assertEquals(2, entry.getId());
        assertEquals("The Matrix", entry.getMovie().getTitle());
    }

    /** verifies an entry on someone else's watchlist isn't found, entry 3 is moviefan2's */
    @Test
    void doesNotFindAnotherUsersEntry() {
        assertNull(editWatchlist.findOwnEntry(moviefan1, "3"));
    }

    /** verifies an id that isn't in the table isn't found */
    @Test
    void doesNotFindMissingEntry() {
        assertNull(editWatchlist.findOwnEntry(moviefan1, "999"));
    }

    /** verifies a missing id or one that isn't a number is handled without an error */
    @Test
    void doesNotFindBadEntryId() {
        assertNull(editWatchlist.findOwnEntry(moviefan1, null));
        assertNull(editWatchlist.findOwnEntry(moviefan1, ""));
        assertNull(editWatchlist.findOwnEntry(moviefan1, "1 or 1=1"));
    }

    /** verifies marking an entry watched persists */
    @Test
    void marksEntryWatched() {
        assertTrue(editWatchlist.changeEntry(moviefan1, "1", "setWatched", true));
        assertTrue(entryDao.getById(1).isWatched());
    }

    /** verifies a watched entry can go back to not watched, entry 2 starts out watched */
    @Test
    void marksEntryUnwatched() {
        assertTrue(editWatchlist.changeEntry(moviefan1, "2", "setWatched", false));
        assertFalse(entryDao.getById(2).isWatched());
    }

    /** verifies sending the same watched status twice leaves it set */
    @Test
    void markingWatchedTwiceStaysWatched() {
        editWatchlist.changeEntry(moviefan1, "1", "setWatched", true);
        editWatchlist.changeEntry(moviefan1, "1", "setWatched", true);
        assertTrue(entryDao.getById(1).isWatched());
    }

    /** verifies a user can't mark someone else's entry watched */
    @Test
    void doesNotMarkAnotherUsersEntry() {
        assertFalse(editWatchlist.changeEntry(moviefan2, "1", "setWatched", true));
        assertFalse(entryDao.getById(1).isWatched());
    }

    /** verifies removing an entry takes it off the watchlist and keeps the movie */
    @Test
    void removesOwnEntry() {
        assertTrue(editWatchlist.changeEntry(moviefan1, "1", "remove", false));
        assertNull(entryDao.getById(1));
        assertEquals(1, entryDao.getByPropertyEqual("user", moviefan1).size()); // only the matrix is left
        assertNotNull(new GenericDao<>(Movie.class).getById(1));
    }

    /** verifies a user can't remove someone else's entry */
    @Test
    void doesNotRemoveAnotherUsersEntry() {
        assertFalse(editWatchlist.changeEntry(moviefan2, "1", "remove", false));
        assertNotNull(entryDao.getById(1));
    }

    /** verifies removing an entry leaves the other user's entry for the same movie alone */
    @Test
    void removingKeepsOtherUsersEntry() {
        editWatchlist.changeEntry(moviefan1, "1", "remove", false);
        assertNotNull(entryDao.getById(3)); // entry 3 is moviefan2's dune
    }

    /** verifies removing the same entry a second time is turned down and nothing else is removed */
    @Test
    void removingTwiceOnlyRemovesOnce() {
        assertTrue(editWatchlist.changeEntry(moviefan1, "1", "remove", false));
        assertFalse(editWatchlist.changeEntry(moviefan1, "1", "remove", false));
        assertEquals(2, entryDao.getAll().size()); // 3 in cleandb.sql minus the one removed
    }

    /** verifies removing the last movie leaves an empty watchlist */
    @Test
    void removingLastEntryEmptiesWatchlist() {
        editWatchlist.changeEntry(moviefan2, "3", "remove", false);
        assertTrue(entryDao.getByPropertyEqual("user", moviefan2).isEmpty());
    }

    /** verifies a change from a movie card goes back to that card */
    @Test
    void goesBackToCardAfterChange() {
        assertEquals("tt1160419", editWatchlist.cardImdbId("tt1160419", true));
    }

    /** verifies a change that didn't work or a made up id goes to the top of the page */
    @Test
    void goesToTopOfPageWithoutCard() {
        assertNull(editWatchlist.cardImdbId("tt1160419", false));
        assertNull(editWatchlist.cardImdbId("//evil.example", true));
        assertNull(editWatchlist.cardImdbId(null, true));
    }

    /** verifies an action that isn't setWatched or remove changes nothing */
    @Test
    void ignoresUnknownAction() {
        assertFalse(editWatchlist.changeEntry(moviefan1, "1", "delete everything", true));
        assertFalse(editWatchlist.changeEntry(moviefan1, "1", null, true));
        assertNotNull(entryDao.getById(1));
        assertFalse(entryDao.getById(1).isWatched());
    }
}
