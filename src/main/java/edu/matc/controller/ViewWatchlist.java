package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.omdb.MovieDetails;
import edu.matc.persistence.GenericDao;
import edu.matc.persistence.OmdbDao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** gets the signed in user's watchlist entries out of the database and sends the saved or the watched ones to the watchlist page */
@WebServlet(
        urlPatterns = {"/watchlist"}
)

public class ViewWatchlist extends HttpServlet {
    static final String SAVED = "saved";
    static final String WATCHED = "watched";

    private final GenericDao<WatchlistEntry> entryDao = new GenericDao<>(WatchlistEntry.class);

    private OmdbDao omdbDao;

    @Override
    public void init() {
        omdbDao = (OmdbDao) getServletContext().getAttribute("omdbDao");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // use the user id from the session so changing the url can't switch accounts
        User user = SessionUser.getUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/logIn");
            return;
        }

        String view = cleanView(req.getParameter("view"));
        List<WatchlistEntry> allEntries = getEntries(user);
        List<WatchlistEntry> entries = getViewEntries(allEntries, view);

        // a movie is in one list or the other
        int savedCount = entries.size();
        if (WATCHED.equals(view)) {
            savedCount = allEntries.size() - entries.size();
        }
        req.setAttribute("view", view);
        req.setAttribute("entries", entries);
        req.setAttribute("savedCount", savedCount);
        req.setAttribute("watchedCount", allEntries.size() - savedCount);
        loadPosters(entries, req.getSession());
        resp.setHeader("Cache-Control", "no-store");

        RequestDispatcher dispatcher = req.getRequestDispatcher("/watchlist.jsp");
        dispatcher.forward(req, resp);
    }

    /**
     * @param view the view parameter from the url or a form
     * @return watched for the watched view, saved for anything else
     */
    static String cleanView(String view) {
        if (WATCHED.equals(view)) {
            return WATCHED;
        }
        return SAVED;
    }

    /**
     * the url is always one of these two, nothing from the request gets put in it
     * @param view the view to open, anything that isn't watched opens saved
     * @return the watchlist url for that view
     */
    static String watchlistUrl(String view) {
        if (WATCHED.equals(view)) {
            return "/watchlist?view=watched";
        }
        return "/watchlist";
    }

    /**
     * @param user the signed in user
     * @return every entry on that user's watchlist, saved and watched
     */
    List<WatchlistEntry> getEntries(User user) {
        return entryDao.getByPropertyEqual("user", user);
    }

    /**
     * @param entries the user's whole watchlist
     * @param view saved or watched
     * @return the watched entries for the watched view, the ones not watched yet for saved
     */
    List<WatchlistEntry> getViewEntries(List<WatchlistEntry> entries, String view) {
        boolean watched = WATCHED.equals(view);
        List<WatchlistEntry> viewEntries = new ArrayList<>();
        for (WatchlistEntry entry : entries) {
            if (entry.isWatched() == watched) {
                viewEntries.add(entry);
            }
        }
        return viewEntries;
    }

    /**
     * only look up posters we haven't seen since signing in
     * @param entries the entries in the view that is showing
     * @param session the current login
     */
    private void loadPosters(List<WatchlistEntry> entries, HttpSession session) {
        List<String> missing = new ArrayList<>();
        for (String id : getImdbIds(entries)) {
            if (session.getAttribute("poster." + id) == null) {
                missing.add(id);
            }
        }

        Map<String, MovieDetails> details = omdbDao.getByImdbIds(missing);
        Map<String, String> posters = getPosters(details);
        for (String id : details.keySet()) {
            session.setAttribute("poster." + id, posters.getOrDefault(id, ""));
        }
    }

    /**
     * @param entries the user's watchlist entries
     * @return the imdb ids of the movies on the watchlist
     */
    List<String> getImdbIds(List<WatchlistEntry> entries) {
        List<String> imdbIds = new ArrayList<>();
        for (WatchlistEntry entry : entries) {
            imdbIds.add(entry.getMovie().getImdbId());
        }
        return imdbIds;
    }

    /**
     * picks the poster links out of the details, a movie omdb couldn't look up just goes without one
     * @param details the details by imdb id
     * @return the poster urls by imdb id, only for the movies that have one
     */
    Map<String, String> getPosters(Map<String, MovieDetails> details) {
        Map<String, String> posters = new HashMap<>();
        for (String imdbId : details.keySet()) {
            String poster = details.get(imdbId).getPoster();
            // omdb sends N/A when it has no poster
            if (poster != null && poster.startsWith("https://")) {
                posters.put(imdbId, poster);
            }
        }
        return posters;
    }
}
