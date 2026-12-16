package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.omdb.MovieDetails;
import edu.matc.persistence.GenericDao;
import edu.matc.persistence.OmdbDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

/** the page for one movie, with its details from omdb and the signed in user's watchlist status */
@WebServlet(
        urlPatterns = {"/movie"}
)

public class ViewMovie extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<WatchlistEntry> entryDao = new GenericDao<>(WatchlistEntry.class);

    private OmdbDao omdbDao;
    private MovieCache movieCache;

    @Override
    public void init() {
        omdbDao = (OmdbDao) getServletContext().getAttribute("omdbDao");
        movieCache = (MovieCache) getServletContext().getAttribute("movieCache");
    }

    /**
     * shows the movie with the imdb id in the url, or a message when there is no movie to show
     * @param req servlet request
     * @param resp servlet response
     * @throws ServletException if the page can't be shown
     * @throws IOException if the response can't be sent
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUser.getUser(req);
        String imdbId = req.getParameter("id");

        if (!SaveMovie.isImdbId(imdbId)) {
            imdbId = null; // a made up id doesn't go to omdb or into the back link
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } else {
            MovieDetails movie = getMovie(imdbId, user, req, resp);
            if (movie != null) {
                req.setAttribute("movie", movie);
                req.setAttribute("entry", findEntry(user, imdbId));
            }
        }

        // the back link only ever goes to the watchlist or discover, never to a url from the request
        if ("watchlist".equals(req.getParameter("from"))) {
            // back to the saved or watched view the movie was opened from
            String view = ViewWatchlist.cleanView(req.getParameter("view"));
            req.setAttribute("from", "watchlist");
            req.setAttribute("view", view);
            req.setAttribute("backUrl", req.getContextPath() + ViewWatchlist.watchlistUrl(view));
        } else {
            req.setAttribute("backUrl", req.getContextPath() + Discover.moviePage(req, imdbId));
        }
        req.setAttribute("query", cleanQuery(req.getParameter("q")));

        if (user != null) {
            // the watchlist status is personal, keep it off the back button after a log out
            resp.setHeader("Cache-Control", "no-store");
        }
        req.getRequestDispatcher("/WEB-INF/movie.jsp").forward(req, resp);
    }

    /**
     * builds the url of a movie's page, with the search or watchlist it was opened from still in it
     * @param imdbId the imdb id, already checked with isImdbId
     * @param query the search the movie was found with, null when there wasn't one
     * @param from watchlist when the movie was opened from the watchlist
     * @param view watched when it was opened from the watched view, only used with from
     * @return the url to link or redirect to
     */
    static String movieUrl(String imdbId, String query, String from, String view) {
        String url = "/movie?id=" + imdbId;
        String search = cleanQuery(query);
        if (!search.isEmpty()) {
            url += "&q=" + URLEncoder.encode(search, StandardCharsets.UTF_8);
        }
        if ("watchlist".equals(from)) {
            url += "&from=watchlist";
            if (ViewWatchlist.WATCHED.equals(view)) {
                url += "&view=watched";
            }
        }
        return url;
    }

    /**
     * the forms and the sign in link on the movie page say which movie to come back to
     * @param req servlet request
     * @return the url of that movie's page, or null when the request didn't come from a movie page
     */
    static String returnUrl(HttpServletRequest req) {
        String imdbId = req.getParameter("imdbId");
        if (!"movie".equals(req.getParameter("page")) || !SaveMovie.isImdbId(imdbId)) {
            return null;
        }
        return movieUrl(imdbId, req.getParameter("q"), req.getParameter("from"), req.getParameter("view"));
    }

    /**
     * @param query the q parameter the movie page was opened with
     * @return the search to go back to, empty when the movie wasn't opened from a search
     */
    static String cleanQuery(String query) {
        if (query == null || query.length() > Discover.MAX_QUERY_LENGTH) {
            return "";
        }
        return query.trim();
    }

    /**
     * gets the movie for the page and sets the status when there isn't one to show
     * @param imdbId the imdb id from the url
     * @param user the signed in user, null when nobody is signed in
     * @param req servlet request
     * @param resp servlet response
     * @return the movie with its missing details cleared out, or null when it can't be shown
     */
    private MovieDetails getMovie(String imdbId, User user, HttpServletRequest req, HttpServletResponse resp) {
        // a movie someone already opened today comes from the cache and doesn't go back to omdb
        String viewer = viewerKey(user, req);
        LocalDate today = LocalDate.now();
        MovieDetails movie = movieCache.get(imdbId, viewer, today);
        if (movie != null) {
            return movie;
        }

        try {
            movie = omdbDao.getByImdbId(imdbId);
            if (movie == null || !imdbId.equals(movie.getImdbID()) || !"movie".equals(movie.getType())
                    || movie.getTitle() == null || movie.getTitle().isBlank()) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return null;
            }
            // cleaned before it goes in the cache, it is shared after that and can't be changed
            cleanDetails(movie);
            movieCache.put(movie, viewer, today);
            return movie;
        } catch (ProcessingException | WebApplicationException e) {
            logger.error("Cannot look up {} for its movie page", imdbId);
            req.setAttribute("movieUnavailable", true);
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return null;
        }
    }

    /**
     * the cache counts each person once for a movie. a signed in user counts by their user id, anyone
     * else by a random id kept in their session, the session id itself is never used
     * @param user the signed in user, null when nobody is signed in
     * @param req servlet request
     * @return the name the cache counts this viewer under
     */
    private String viewerKey(User user, HttpServletRequest req) {
        if (user != null) {
            return "user" + user.getId();
        }
        HttpSession session = req.getSession();
        String viewerId = (String) session.getAttribute("viewerId");
        if (viewerId == null) {
            viewerId = "anon" + UUID.randomUUID();
            session.setAttribute("viewerId", viewerId);
        }
        return viewerId;
    }

    /**
     * clears out everything omdb didn't have so the page can skip it
     * @param movie the movie omdb sent back
     */
    void cleanDetails(MovieDetails movie) {
        if (movie.getPoster() == null || !movie.getPoster().startsWith("https://")) {
            movie.setPoster(null);
        }
        movie.setYear(cleanText(movie.getYear()));
        movie.setReleased(cleanText(movie.getReleased()));
        movie.setRuntime(cleanText(movie.getRuntime()));
        movie.setImdbRating(cleanText(movie.getImdbRating()));
        movie.setGenre(cleanText(movie.getGenre()));
        movie.setPlot(cleanText(movie.getPlot()));
        movie.setDirector(cleanText(movie.getDirector()));
        movie.setActors(cleanText(movie.getActors()));
    }

    /**
     * @param text one of the details omdb sent
     * @return the text, or null when omdb sent nothing or N/A
     */
    String cleanText(String text) {
        if (text == null || text.isBlank() || text.equals("N/A")) {
            return null;
        }
        return text;
    }

    /**
     * looks for the movie on the user's own watchlist so the page can show its status
     * @param user the signed in user, null when nobody is signed in
     * @param imdbId the imdb id of the movie on the page
     * @return the user's entry for that movie, or null when they haven't saved it
     */
    WatchlistEntry findEntry(User user, String imdbId) {
        if (user == null) {
            return null;
        }
        for (WatchlistEntry entry : entryDao.getByPropertyEqual("user", user)) {
            if (imdbId.equals(entry.getMovie().getImdbId())) {
                return entry;
            }
        }
        return null;
    }
}
