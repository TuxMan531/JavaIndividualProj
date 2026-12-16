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

/** gets the signed in user's watchlist entries out of the database and sends them to the watchlist page */
@WebServlet(
        urlPatterns = {"/watchlist"}
)

public class ViewWatchlist extends HttpServlet {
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

        List<WatchlistEntry> entries = entryDao.getByPropertyEqual("user", user);
        req.setAttribute("entries", entries);
        loadPosters(entries, req.getSession());
        resp.setHeader("Cache-Control", "no-store");

        RequestDispatcher dispatcher = req.getRequestDispatcher("/watchlist.jsp");
        dispatcher.forward(req, resp);
    }

    /**
     * only look up posters we haven't seen since signing in
     * @param entries the user's list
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
