package edu.matc.controller;

import edu.matc.entity.Movie;
import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.omdb.MovieDetails;
import edu.matc.persistence.GenericDao;
import edu.matc.persistence.OmdbDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.exception.ConstraintViolationException;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** saves a movie from the search results to the signed in user's watchlist */
@WebServlet(
        urlPatterns = {"/saveMovie"}
)

public class SaveMovie extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<Movie> movieDao = new GenericDao<>(Movie.class);
    private final GenericDao<WatchlistEntry> entryDao = new GenericDao<>(WatchlistEntry.class);

    private OmdbDao omdbDao;
    private MovieCache movieCache;

    @Override
    public void init() {
        omdbDao = (OmdbDao) getServletContext().getAttribute("omdbDao");
        movieCache = (MovieCache) getServletContext().getAttribute("movieCache");
    }

    /**
     * saves the movie with the imdb id in the form, then goes back to the page the save came from
     * @param req servlet request
     * @param resp servlet response
     * @throws IOException if the redirect can't be sent
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        User user = SessionUser.getUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/logIn");
            return;
        }
        if (!SessionUser.validForm(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String imdbId = req.getParameter("imdbId");
        if (!isImdbId(imdbId)) {
            req.getSession().setAttribute("notice", "That movie could not be saved. Search for it and try again.");
            resp.sendRedirect(req.getContextPath() + Discover.moviePage(req, null));
            return;
        }

        try {
            // the form only sends the id, the title and year come from omdb so they can't be made up
            // a movie that was opened today is already in the cache, saving it doesn't count as a viewer
            MovieDetails details = movieCache.get(imdbId, null, LocalDate.now());
            if (details == null) {
                details = omdbDao.getByImdbId(imdbId);
            }
            if (details == null || !imdbId.equals(details.getImdbID()) || !"movie".equals(details.getType())
                    || details.getTitle() == null || details.getTitle().isBlank()
                    || details.getTitle().length() > 255 || parseYear(details.getYear()) <= 0) {
                req.getSession().setAttribute("notice", "That movie could not be found, so it was not saved.");
            } else {
                // mark as watched on the movie page sends watched, the save buttons don't
                saveToWatchlist(user, details, req.getParameter("watched") != null);
                if (details.getPoster() != null && details.getPoster().startsWith("https://")) {
                    req.getSession().setAttribute("poster." + imdbId, details.getPoster());
                }
            }
        } catch (ProcessingException | WebApplicationException e) {
            logger.error("Cannot look up {} to save it", imdbId);
            req.getSession().setAttribute("notice", "The movie could not be checked right now. Try saving it again.");
        }

        String movieUrl = ViewMovie.returnUrl(req);
        if (movieUrl != null) {
            // saved from the movie's own page, stay on it
            resp.sendRedirect(req.getContextPath() + movieUrl);
            return;
        }
        if (req.getSession().getAttribute("notice") != null) {
            imdbId = null; // the message is at the top of the page
        }
        resp.sendRedirect(req.getContextPath() + Discover.moviePage(req, imdbId));
    }

    /**
     * @param imdbId the id from the form
     * @return true if it looks like an imdb id, tt and then 7 to 10 digits
     */
    static boolean isImdbId(String imdbId) {
        return imdbId != null && imdbId.matches("tt\\d{7,10}");
    }

    /**
     * @param year the year text from omdb, like 1984
     * @return the year as a number, or 0 if it doesn't start with one
     */
    int parseYear(String year) {
        if (year == null || year.length() < 4) {
            return 0;
        }
        try {
            return Integer.parseInt(year.substring(0, 4));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * adds the movie to the user's watchlist unless it is already on it
     * @param user the signed in user
     * @param details the movie omdb sent back for the imdb id
     * @param watched true to save it as already watched
     */
    void saveToWatchlist(User user, MovieDetails details, boolean watched) {
        Movie movie = findOrCreateMovie(details);

        for (WatchlistEntry entry : entryDao.getByPropertyEqual("user", user)) {
            if (entry.getMovie().getId() == movie.getId()) {
                // already saved, a plain save leaves the entry the way it is
                if (watched && !entry.isWatched()) {
                    entry.setWatched(true);
                    entryDao.update(entry);
                }
                return;
            }
        }

        try {
            entryDao.insert(new WatchlistEntry(user, movie, watched));
        } catch (ConstraintViolationException e) {
            // a second click got in first, the unique key on the table kept it to one entry
            logger.debug("User {} already saved movie {}", user.getId(), movie.getId());
        }
    }

    /**
     * every user who saves a movie shares the one row for its imdb id
     * @param details the movie omdb sent back
     * @return the movie from the database, added first if nobody saved it before
     */
    Movie findOrCreateMovie(MovieDetails details) {
        List<Movie> movies = movieDao.getByPropertyEqual("imdbId", details.getImdbID());
        if (!movies.isEmpty()) {
            return movies.get(0);
        }

        Movie movie = new Movie(details.getTitle(), parseYear(details.getYear()), details.getImdbID());
        try {
            movieDao.insert(movie);
            return movie;
        } catch (ConstraintViolationException e) {
            // someone else saved the same movie at the same moment, use their row
            return movieDao.getByPropertyEqual("imdbId", details.getImdbID()).get(0);
        }
    }
}
