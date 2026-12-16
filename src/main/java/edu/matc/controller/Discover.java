package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.omdb.MovieDetails;
import edu.matc.omdb.SearchItem;
import edu.matc.omdb.SearchResults;
import edu.matc.persistence.GenericDao;
import edu.matc.persistence.OmdbDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** the home page, shows the rows of movies or the results of a title search */
@WebServlet(
        urlPatterns = {"/index.html"},
        loadOnStartup = 2 // after application startup, it makes the omdb client this one needs
)

public class Discover extends HttpServlet {
    static final int MAX_QUERY_LENGTH = 100;
    static final int REFRESH_MINUTES = 5;

    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<WatchlistEntry> entryDao = new GenericDao<>(WatchlistEntry.class);

    private OmdbDao omdbDao;
    private MovieCatalog catalog;
    private ScheduledExecutorService refresher;

    // the last rows the catalog had movies in, visitors read this instead of waiting on the catalog
    private volatile Map<String, List<MovieDetails>> movieRows;

    /** looks the rows up in the background right away, then checks every few minutes if they need a new lookup */
    @Override
    public void init() {
        omdbDao = (OmdbDao) getServletContext().getAttribute("omdbDao");
        catalog = new MovieCatalog(omdbDao);

        refresher = Executors.newSingleThreadScheduledExecutor();
        refresher.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                refreshRows();
            }
        }, 0, REFRESH_MINUTES, TimeUnit.MINUTES);
    }

    /** stop the background lookups when tomcat stops the app */
    @Override
    public void destroy() {
        if (refresher != null) {
            refresher.shutdownNow();
        }
        super.destroy();
    }

    /**
     * asks the catalog for the rows and keeps them for the visitors, the catalog only goes to omdb
     * when the day changed or a failed lookup can be tried again
     */
    void refreshRows() {
        try {
            Map<String, List<MovieDetails>> rows = catalog.getRows();
            if (!rows.isEmpty()) {
                movieRows = rows;
            }
        } catch (RuntimeException e) {
            // an exception that gets out would stop every later run
            logger.error("Cannot refresh the discover rows", e);
        }
    }

    /**
     * @return the rows kept by the last refresh, or the catalog's own when the first refresh isn't done yet
     */
    Map<String, List<MovieDetails>> getMovieRows() {
        Map<String, List<MovieDetails>> rows = movieRows;
        if (rows == null) {
            // the catalog is synchronized, so this waits on a lookup that is already running
            rows = catalog.getRows();
        }
        return rows;
    }

    /**
     * shows the rows of movies, or the search results when there is a title in q
     * @param req servlet request
     * @param resp servlet response
     * @throws ServletException if the page can't be shown
     * @throws IOException if the response can't be sent
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = SessionUser.getUser(req);
        String query = cleanQuery(req.getParameter("q"));

        if (query.isEmpty()) {
            req.setAttribute("movieRows", getMovieRows());
            req.setAttribute("hotRow", MovieCatalog.HOT);
            req.setAttribute("hotMonths", MovieCatalog.HOT_MONTHS);
        } else {
            req.setAttribute("searched", true);
            req.setAttribute("query", query);
            // keep the last set of results so saving one movie doesn't run the whole search again
            if (user != null && query.equals(req.getSession().getAttribute("lastQuery"))) {
                req.setAttribute("movies", req.getSession().getAttribute("lastResults"));
            } else {
                search(query, req);
                if (user != null && req.getAttribute("movies") != null) {
                    req.getSession().setAttribute("lastQuery", query);
                    req.getSession().setAttribute("lastResults", req.getAttribute("movies"));
                }
            }
        }

        req.setAttribute("savedEntries", getSavedEntries(user));
        if (user != null) {
            // the saved and watched icons are personal, keep them off the back button after a log out
            resp.setHeader("Cache-Control", "no-store");
        }
        req.getRequestDispatcher("/WEB-INF/index.jsp").forward(req, resp);
    }

    /**
     * builds the discover url to go back to, with the search still in it
     * @param req servlet request
     * @param imdbId the movie card to land on, null for the top of the page
     * @return the url to redirect to
     */
    static String moviePage(HttpServletRequest req, String imdbId) {
        String url = "/index.html";
        String query = req.getParameter("q");
        if (query != null && !query.isBlank() && query.length() <= MAX_QUERY_LENGTH) {
            url += "?q=" + URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        }
        if (imdbId != null) {
            url += "#" + imdbId;
        }
        return url;
    }

    /**
     * runs the search and puts the movies, a message or the failed flag in the request
     * @param query the title to search for
     * @param req servlet request
     */
    private void search(String query, HttpServletRequest req) {
        if (query.length() > MAX_QUERY_LENGTH) {
            req.setAttribute("searchMessage", "That title is too long. Try a shorter one.");
            return;
        }

        try {
            SearchResults results = omdbDao.searchByTitle(query);
            if (results == null) {
                req.setAttribute("searchFailed", true);
            } else if (results.getSearch() == null || results.getSearch().isEmpty()) {
                String message = getNoMoviesMessage(results);
                if (message == null) {
                    logger.error("Omdb could not run the search");
                    req.setAttribute("searchFailed", true);
                } else {
                    req.setAttribute("searchMessage", message);
                }
            } else {
                List<MovieDetails> movies = buildMovies(results.getSearch(), query);
                if (movies.isEmpty()) {
                    req.setAttribute("searchFailed", true);
                    return;
                }
                addPlots(movies, omdbDao.getByImdbIds(getImdbIds(movies)));
                req.setAttribute("movies", movies);
            }
        } catch (ProcessingException | WebApplicationException e) {
            logger.error("The omdb search failed");
            req.setAttribute("searchFailed", true);
        }
    }

    /**
     * @param query the q parameter, null when the page was opened without a search
     * @return the title without the spaces around it, empty when there is nothing to search for
     */
    String cleanQuery(String query) {
        if (query == null) {
            return "";
        }
        return query.trim();
    }

    /**
     * @param results a search omdb answered without any movies
     * @return what to tell the user, or null when the search itself went wrong
     */
    String getNoMoviesMessage(SearchResults results) {
        if ("Movie not found!".equals(results.getError())) {
            return "No matches. Try another title.";
        }
        if ("Too many results.".equals(results.getError())) {
            return "Too many matches. Try a longer title.";
        }
        return null;
    }

    /**
     * makes one movie for each release in the search results, the plots get added after
     * @param items the movies omdb found
     * @param query the title entered
     * @return exact matches first so remakes are next to each other
     */
    List<MovieDetails> buildMovies(List<SearchItem> items, String query) {
        List<MovieDetails> movies = new ArrayList<>();
        List<MovieDetails> otherMatches = new ArrayList<>();
        Set<String> addedImdbIds = new HashSet<>();
        for (SearchItem item : items) {
            if (item == null || item.getImdbID() == null || item.getTitle() == null) {
                continue;
            }
            if (addedImdbIds.contains(item.getImdbID())) {
                continue; // omdb lists some movies twice
            }
            addedImdbIds.add(item.getImdbID());

            MovieDetails movie = new MovieDetails();
            movie.setImdbID(item.getImdbID());
            movie.setTitle(item.getTitle());
            movie.setYear(item.getYear());
            movie.setPoster(cleanPoster(item.getPoster()));
            if (query.equalsIgnoreCase(movie.getTitle())) {
                movies.add(movie);
            } else {
                otherMatches.add(movie);
            }
        }
        movies.addAll(otherMatches);
        return movies;
    }

    /**
     * @param movies the movies to look up
     * @return their imdb ids
     */
    List<String> getImdbIds(List<MovieDetails> movies) {
        List<String> imdbIds = new ArrayList<>();
        for (MovieDetails movie : movies) {
            imdbIds.add(movie.getImdbID());
        }
        return imdbIds;
    }

    /**
     * gives each movie the short plot from its details, a movie omdb couldn't look up just goes without one
     * @param movies the movies from the search
     * @param details the details by imdb id
     */
    void addPlots(List<MovieDetails> movies, Map<String, MovieDetails> details) {
        for (MovieDetails movie : movies) {
            MovieDetails movieDetails = details.get(movie.getImdbID());
            if (movieDetails != null) {
                movie.setPlot(cleanPlot(movieDetails.getPlot()));
            }
        }
    }

    /**
     * @param poster the poster omdb sent
     * @return the poster url, or null when omdb sent N/A or something that isn't an https link
     */
    static String cleanPoster(String poster) {
        if (poster == null || !poster.startsWith("https://")) {
            return null;
        }
        return poster;
    }

    /**
     * @param plot the plot omdb sent
     * @return the plot, or null when omdb doesn't have one
     */
    static String cleanPlot(String plot) {
        if (plot == null || plot.isBlank() || plot.equals("N/A")) {
            return null;
        }
        return plot;
    }

    /**
     * gets the user's watchlist one time for the whole page so every card can show if it is saved or watched
     * @param user the signed in user, null when nobody is signed in
     * @return that user's watchlist entries by imdb id
     */
    Map<String, WatchlistEntry> getSavedEntries(User user) {
        Map<String, WatchlistEntry> savedEntries = new HashMap<>();
        if (user != null) {
            for (WatchlistEntry entry : entryDao.getByPropertyEqual("user", user)) {
                savedEntries.put(entry.getMovie().getImdbId(), entry);
            }
        }
        return savedEntries;
    }
}
