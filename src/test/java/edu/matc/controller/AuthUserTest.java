package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.persistence.GenericDao;
import edu.matc.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** tests how cognito accounts match up w users in the database */
class AuthUserTest {

    static final String SUB = "11111111-2222-3333-4444-555555555555";

    Auth auth;
    GenericDao<User> userDao;

    /** puts the test database back to the sample data, FOR EACH test */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleandb.sql");

        auth = new Auth();
        userDao = new GenericDao<>(User.class);
    }

    /** verifies the first log in adds a user w the sub as its username */
    @Test
    void addsUserOnFirstLogIn() {
        int id = auth.findOrCreateUserId(SUB);
        assertEquals(SUB, userDao.getById(id).getUsername());
        assertEquals(3, userDao.getAll().size()); // the 2 in cleandb.sql and the new one
    }

    /** verifies logging in again finds the same user and doesn't add another one */
    @Test
    void reusesUserOnLaterLogIn() {
        int firstId = auth.findOrCreateUserId(SUB);
        int secondId = auth.findOrCreateUserId(SUB);
        assertEquals(firstId, secondId);
        assertEquals(3, userDao.getAll().size());
    }

    /** verifies a new user starts w an empty watchlist and not somebody else's entries */
    @Test
    void givesNewUserEmptyWatchlist() {
        User user = userDao.getById(auth.findOrCreateUserId(SUB));
        GenericDao<WatchlistEntry> dao = new GenericDao<>(WatchlistEntry.class);
        assertTrue(dao.getByPropertyEqual("user", user).isEmpty());
    }
}
