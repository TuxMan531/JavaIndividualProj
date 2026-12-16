package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.persistence.GenericDao;
import edu.matc.persistence.WatchlistEntryDao;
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

    /** verifies the first log in adds a user w the sub as its username and gives it back with its new id */
    @Test
    void addsUserOnFirstLogIn() {
        User user = auth.findOrCreateUser(SUB);
        assertNotEquals(0, user.getId());
        assertEquals(SUB, user.getUsername());
        assertEquals(user, userDao.getById(user.getId()));
        assertEquals(3, userDao.getAll().size()); // the 2 in cleandb.sql and the new one
    }

    /** verifies logging in again finds the same user and doesn't add another one */
    @Test
    void reusesUserOnLaterLogIn() {
        User firstUser = auth.findOrCreateUser(SUB);
        User secondUser = auth.findOrCreateUser(SUB);
        assertEquals(firstUser, secondUser);
        assertEquals(3, userDao.getAll().size());
    }

    /** verifies a user who is already in the table comes back as that row, moviefan1 is user 1 in cleandb.sql */
    @Test
    void findsSeededUser() {
        User user = auth.findOrCreateUser("moviefan1");
        assertEquals(1, user.getId());
        assertEquals("moviefan1", user.getUsername());
        assertEquals(2, userDao.getAll().size());
    }

    /** verifies a new user starts w an empty watchlist and not somebody else's entries */
    @Test
    void givesNewUserEmptyWatchlist() {
        User user = auth.findOrCreateUser(SUB);
        assertTrue(new WatchlistEntryDao().getByOwner(user).isEmpty());
    }
}
