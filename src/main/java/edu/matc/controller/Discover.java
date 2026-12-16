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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** the home page, shows the featured movies or the results of a title search */
@WebServlet(
        urlPatterns = {"/index.html"}
)

public class Discover extends HttpServlet {
    static final int MAX_QUERY_LENGTH = 100;
    private static final long FEATURED_RETRY_WAIT = 5 * 60 * 1000; // five minutes in milliseconds

    // interstellar, the matrix, the dark knight, the shawshank redemption and dune (2021)
    private static final List<String> FEATURED_IMDB_IDS =
            List.of("tt0816692", "tt0133093", "tt0468569", "tt0111161", "tt1160419");

    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<WatchlistEntry> entryDao = new GenericDao<>(WatchlistEntry.class);

    private OmdbDao omdbDao;
    private List<MovieDetails> featuredMovies = new ArrayList<>();
    private long nextFeaturedLookup;

    @Override
    public void init() {
        omdbDao = (OmdbDao) getServletContext().getAttribute("omdbDao");
    }

    /**
     * shows the featured movies, or the search results when there is a title in q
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
            req.setAttribute("featuredMovies", getFeaturedMovies());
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

        req.setAttribute("savedImdbIds", getSavedImdbIds(user));
        if (user != null) {
            // the saved labels are personal, keep them off the back button after a log out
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
     * looks the featured movies up the first time they are needed and keeps them for later visits
     * @return the featured movies omdb answered with, in the order they are listed above
     */
    private synchronized List<MovieDetails> getFeaturedMovies() {
        boolean haveAllMovies = featuredMovies.size() == FEATURED_IMDB_IDS.size();
        if (haveAllMovies || System.currentTimeMillis() < nextFeaturedLookup) {
            return featuredMovies;
        }

        Map<String, MovieDetails> details = omdbDao.getByImdbIds(FEATURED_IMDB_IDS);
        List<MovieDetails> movies = new ArrayList<>();
        for (String imdbId : FEATURED_IMDB_IDS) {
            MovieDetails movie = details.get(imdbId);
            if (movie != null) {
                movie.setPoster(cleanPoster(movie.getPoster()));
                movie.setPlot(cleanPlot(movie.getPlot()));
                movies.add(movie);
            }
        }
        featuredMovies = movies;

        if (movies.size() < FEATURED_IMDB_IDS.size()) {
            // omdb is having trouble, wait a while so every visit isn't slowed down by another try
            nextFeaturedLookup = System.currentTimeMillis() + FEATURED_RETRY_WAIT;
        }
        return featuredMovies;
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
    String cleanPoster(String poster) {
        if (poster == null || !poster.startsWith("https://")) {
            return null;
        }
        return poster;
    }

    /**
     * @param plot the plot omdb sent
     * @return the plot, or null when omdb doesn't have one
     */
    String cleanPlot(String plot) {
        if (plot == null || plot.isBlank() || plot.equals("N/A")) {
            return null;
        }
        return plot;
    }

    /**
     * finds the movies the user already saved so their cards can say so
     * @param user the signed in user, null when nobody is signed in
     * @return the imdb ids on that user's watchlist
     */
    Set<String> getSavedImdbIds(User user) {
        Set<String> savedImdbIds = new HashSet<>();
        if (user != null) {
            for (WatchlistEntry entry : entryDao.getByPropertyEqual("user", user)) {
                savedImdbIds.add(entry.getMovie().getImdbId());
            }
        }
        return savedImdbIds;
    }
}
