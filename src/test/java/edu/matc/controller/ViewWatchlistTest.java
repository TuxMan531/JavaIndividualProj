package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.omdb.MovieDetails;
import edu.matc.entity.Movie;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** tests how the watchlist page matches posters to the user's movies and picks its view, w made up omdb details */
class ViewWatchlistTest {

    static final String POSTER = "https://m.media-amazon.com/images/M/poster.jpg";

    ViewWatchlist viewWatchlist = new ViewWatchlist();

    /** verifies each entry has the right imdb id for the poster */
    @Test
    void listsImdbIdsForUsersMovies() {
        User user = new User("moviefan1");
        Movie dune = new Movie("Dune", 2021, "tt1160419");
        Movie matrix = new Movie("The Matrix", 1999, "tt0133093");
        List<WatchlistEntry> entries = List.of(new WatchlistEntry(user, dune, false),
                new WatchlistEntry(user, matrix, true));

        assertEquals(List.of("tt1160419", "tt0133093"), viewWatchlist.getImdbIds(entries));
    }

    /** verifies an empty watchlist has nothing to look up */
    @Test
    void listsNoImdbIdsForEmptyWatchlist() {
        assertTrue(viewWatchlist.getImdbIds(List.of()).isEmpty());
    }

    /** verifies each poster stays with the release it belongs to */
    @Test
    void keepsPosterWithItsMovie() {
        Map<String, MovieDetails> details = new HashMap<>();
        details.put("tt1160419", makeDetails(POSTER + "?2021"));
        details.put("tt0087182", makeDetails(POSTER + "?1984"));

        Map<String, String> posters = viewWatchlist.getPosters(details);
        assertEquals(POSTER + "?2021", posters.get("tt1160419"));
        assertEquals(POSTER + "?1984", posters.get("tt0087182"));
    }

    /** verifies a movie without a real poster link is left out so the page shows no poster */
    @Test
    void leavesOutMissingPosters() {
        Map<String, MovieDetails> details = new HashMap<>();
        details.put("tt1160419", makeDetails("N/A"));
        details.put("tt0087182", makeDetails(null));
        details.put("tt0133093", makeDetails("javascript:alert(1)"));

        assertTrue(viewWatchlist.getPosters(details).isEmpty());
    }

    /** verifies only watched opens the watched view, a missing or made up view opens saved */
    @Test
    void opensSavedForUnknownView() {
        assertEquals("watched", ViewWatchlist.cleanView("watched"));
        assertEquals("saved", ViewWatchlist.cleanView("saved"));
        assertEquals("saved", ViewWatchlist.cleanView(null));
        assertEquals("saved", ViewWatchlist.cleanView(""));
        assertEquals("saved", ViewWatchlist.cleanView("WATCHED"));
        assertEquals("saved", ViewWatchlist.cleanView("all"));
    }

    /** verifies a change goes back to the view it was made in */
    @Test
    void buildsWatchlistUrlForView() {
        assertEquals("/watchlist", ViewWatchlist.watchlistUrl("saved"));
        assertEquals("/watchlist?view=watched", ViewWatchlist.watchlistUrl("watched"));
    }

    /** verifies view can't be used to send someone to another page or site */
    @Test
    void leavesUnknownViewOutOfWatchlistUrl() {
        assertEquals("/watchlist", ViewWatchlist.watchlistUrl(null));
        assertEquals("/watchlist", ViewWatchlist.watchlistUrl("//evil.example"));
        assertEquals("/watchlist", ViewWatchlist.watchlistUrl("watched&next=/logOut"));
    }

    /**
     * @param poster the poster omdb sent
     * @return details with only that poster
     */
    private MovieDetails makeDetails(String poster) {
        MovieDetails details = new MovieDetails();
        details.setPoster(poster);
        return details;
    }
}
