package edu.matc.persistence;

import edu.matc.entity.Movie;
import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.util.Database;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** tests watchlist entries going through the watchlist entry dao */
class WatchlistEntryDaoTest {

    WatchlistEntryDao dao;
    GenericDao<User> userDao;
    GenericDao<Movie> movieDao;
    User moviefan1;
    User moviefan2;

    /** puts the test database back to the sample data and makes the daos, FOR EACH test */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");

        dao = new WatchlistEntryDao();
        userDao = new GenericDao<>(User.class);
        movieDao = new GenericDao<>(Movie.class);
        // the owners for the find tests are made here like the ones in cleandb.sql, not read with a dao
        moviefan1 = new User("moviefan1");
        moviefan1.setId(1);
        moviefan2 = new User("moviefan2");
        moviefan2.setId(2);
    }

    /** verifies a sample entry comes back with its user and movie */
    @Test
    void findsEntryById() {
        WatchlistEntry entry = dao.getById(2);
        assertNotNull(entry);
        assertEquals(2, entry.getId());
        assertEquals(1, entry.getUser().getId());
        assertEquals("moviefan1", entry.getUser().getUsername());
        assertEquals(4, entry.getMovie().getId());
        assertEquals("The Matrix", entry.getMovie().getTitle());
        assertTrue(entry.isWatched());
    }

    /** verifies all the sample entries are returned */
    @Test
    void listsAllEntries() {
        List<WatchlistEntry> entries = dao.getAll();
        assertEquals(3, entries.size()); // 3 in cleandb.sql
    }

    /** verifies one user's entries can be found by the user */
    @Test
    void findsEntriesForUser() {
        List<WatchlistEntry> entries = dao.getByOwner(moviefan1);
        assertEquals(2, entries.size()); // moviefan1 has dune and the matrix
    }

    /** verifies each of the owner's entries comes back with its movie and its user already loaded */
    @Test
    void findsOwnersEntriesWithMovieAndUser() {
        List<WatchlistEntry> entries = dao.getByOwner(moviefan1);
        assertEquals(2, entries.size());
        for (WatchlistEntry entry : entries) {
            assertEquals(moviefan1, entry.getUser());
            if (entry.getId() == 1) {
                assertEquals("tt1160419", entry.getMovie().getImdbId());
                assertFalse(entry.isWatched());
            } else {
                assertEquals(2, entry.getId());
                assertEquals("The Matrix", entry.getMovie().getTitle());
                assertTrue(entry.isWatched());
            }
        }
    }

    /** verifies a user without any entries gets an empty list, user 3 isn't in cleandb.sql */
    @Test
    void findsNoEntriesForUnknownOwner() {
        User user = new User("nobody");
        user.setId(3);
        assertTrue(dao.getByOwner(user).isEmpty());
    }

    /** verifies the id and the username both have to match, so a wrong name on user 1 finds nothing */
    @Test
    void findsNothingWhenUsernameDoesNotMatchId() {
        User user = new User("moviefan2");
        user.setId(1);
        assertTrue(dao.getByOwner(user).isEmpty());
        assertNull(dao.getByOwnerAndImdbId(user, "tt1160419"));
        assertNull(dao.getByOwnerAndId(user, 1));
    }

    /** verifies one movie is found on the owner's watchlist by its imdb id, entry 2 is moviefan1's watched matrix */
    @Test
    void findsOwnersEntryByImdbId() {
        WatchlistEntry entry = dao.getByOwnerAndImdbId(moviefan1, "tt0133093");
        assertNotNull(entry);
        assertEquals(2, entry.getId());
        assertEquals("The Matrix", entry.getMovie().getTitle());
        assertEquals(moviefan1, entry.getUser());
        assertTrue(entry.isWatched());
    }

    /** verifies each owner gets their own entry for a movie they both saved */
    @Test
    void findsEachOwnersEntryByImdbId() {
        assertEquals(1, dao.getByOwnerAndImdbId(moviefan1, "tt1160419").getId());
        assertEquals(3, dao.getByOwnerAndImdbId(moviefan2, "tt1160419").getId());
    }

    /** verifies a movie that isn't on the owner's watchlist isn't found, even when someone else saved it */
    @Test
    void doesNotFindUnsavedMovieByImdbId() {
        assertNull(dao.getByOwnerAndImdbId(moviefan2, "tt0133093")); // the matrix is on moviefan1's list
        assertNull(dao.getByOwnerAndImdbId(moviefan1, "tt0087182")); // dune (1984), they saved the 2021 one
        assertNull(dao.getByOwnerAndImdbId(moviefan1, "tt9999999"));
    }

    /** verifies an entry is found by its id for the user who owns it */
    @Test
    void findsOwnersEntryById() {
        WatchlistEntry entry = dao.getByOwnerAndId(moviefan1, 2);
        assertNotNull(entry);
        assertEquals(2, entry.getId());
        assertEquals("The Matrix", entry.getMovie().getTitle());
        assertEquals(moviefan1, entry.getUser());
    }

    /** verifies an entry id on someone else's watchlist or one that isn't in the table isn't found */
    @Test
    void doesNotFindEntryByIdForAnotherOwner() {
        assertNull(dao.getByOwnerAndId(moviefan1, 3)); // entry 3 is moviefan2's
        assertNull(dao.getByOwnerAndId(moviefan2, 1));
        assertNull(dao.getByOwnerAndId(moviefan1, 999));
    }

    /** verifies a new entry saves and can be read back */
    @Test
    void savesNewEntry() {
        User user = userDao.getById(2);
        Movie movie = movieDao.getById(3); // interstellar
        WatchlistEntry newEntry = new WatchlistEntry(user, movie, false);
        int id = dao.insert(newEntry);
        assertNotEquals(0, id);
        WatchlistEntry insertedEntry = dao.getById(id);
        assertEquals(newEntry, insertedEntry);
        assertEquals(user, insertedEntry.getUser());
        assertEquals(movie, insertedEntry.getMovie());
    }

    /** verifies a user can't save the same movie twice, the unique key on the table stops it */
    @Test
    void rejectsSavingSameMovieTwice() {
        WatchlistEntry duplicateEntry = new WatchlistEntry(userDao.getById(1), movieDao.getById(1), false);
        assertThrows(ConstraintViolationException.class, () -> dao.insert(duplicateEntry));
    }

    /** verifies the rejected duplicate doesn't mess with the user's watchlist */
    @Test
    void keepsOneEntryAfterDuplicateSave() {
        User user = userDao.getById(1);
        WatchlistEntry duplicateEntry = new WatchlistEntry(user, movieDao.getById(1), false);
        assertThrows(ConstraintViolationException.class, () -> dao.insert(duplicateEntry));
        assertEquals(2, dao.getByOwner(user).size()); // still 2
    }

    /** verifies an entry can be marked as watched and it persists */
    @Test
    void marksEntryWatched() {
        WatchlistEntry entryToUpdate = dao.getById(1);
        entryToUpdate.setWatched(true);
        dao.update(entryToUpdate);
        WatchlistEntry entryAfterUpdate = dao.getById(1);
        assertEquals(entryToUpdate, entryAfterUpdate);
    }

    /** verifies an entry can be removed from a watchlist */
    @Test
    void removesEntry() {
        dao.delete(dao.getById(1));
        assertNull(dao.getById(1));
    }

    /** verifies a second user can save a movie someone else already saved */
    @Test
    void letsTwoUsersSaveSameMovie() {
        User user = userDao.getById(2);
        Movie movie = movieDao.getById(4); // moviefan1 already has this one
        WatchlistEntry newEntry = new WatchlistEntry(user, movie, false);
        int id = dao.insert(newEntry);
        WatchlistEntry insertedEntry = dao.getById(id);
        assertEquals(newEntry, insertedEntry);
        assertEquals(user, insertedEntry.getUser());
        assertEquals(movie, insertedEntry.getMovie());
    }

    /** verifies searching by user only gives back that user's entries */
    @Test
    void showsOnlyThatUsersEntries() {
        List<WatchlistEntry> entries = dao.getByOwner(moviefan2);
        assertEquals(1, entries.size());
        assertEquals(3, entries.get(0).getId());
        assertEquals(moviefan2, entries.get(0).getUser());
    }

    /** verifies marking one user's entry watched leaves the other user's entry for the same movie unwatched */
    @Test
    void watchingKeepsOtherUsersEntryUnwatched() {
        WatchlistEntry entryToUpdate = dao.getById(1);
        entryToUpdate.setWatched(true);
        dao.update(entryToUpdate);
        assertFalse(dao.getById(3).isWatched()); // entry 3 is moviefan2's dune
    }

    /** verifies removing one user's entry leaves the other user's entry for the same movie alone */
    @Test
    void removingKeepsOtherUsersEntry() {
        dao.delete(dao.getById(1));
        assertNotNull(dao.getById(3));
    }

    /** verifies removing an entry doesn't delete the user or the movie too */
    @Test
    void removingKeepsUserAndMovie() {
        dao.delete(dao.getById(1));
        assertNotNull(userDao.getById(1));
        assertNotNull(movieDao.getById(1));
    }
}
