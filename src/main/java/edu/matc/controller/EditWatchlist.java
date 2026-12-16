package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.persistence.GenericDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** marks an entry on the signed in user's watchlist as watched or not, or removes it */
@WebServlet(
        urlPatterns = {"/editWatchlist"}
)

public class EditWatchlist extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<WatchlistEntry> entryDao = new GenericDao<>(WatchlistEntry.class);

    /**
     * changes the entry in the form and goes back to the watchlist view, movie page or movie card the change came from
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

        // an unchecked box isn't sent at all, so no watched parameter means not watched
        boolean watched = req.getParameter("watched") != null;
        boolean changed = changeEntry(user, req.getParameter("entryId"), req.getParameter("action"), watched);
        if (!changed) {
            req.getSession().setAttribute("notice", "That movie isn't on your watchlist anymore.");
        }

        String movieUrl = ViewMovie.returnUrl(req);
        if (movieUrl != null) {
            // changed from the movie's own page, stay on it
            resp.sendRedirect(req.getContextPath() + movieUrl);
            return;
        }
        if ("discover".equals(req.getParameter("page"))) {
            // changed from a card on discover or in the results, land back on that card
            String imdbId = cardImdbId(req.getParameter("imdbId"), changed);
            resp.sendRedirect(req.getContextPath() + Discover.moviePage(req, imdbId));
            return;
        }
        // changed on the watchlist, stay on the saved or watched view the form was in
        resp.sendRedirect(req.getContextPath() + ViewWatchlist.watchlistUrl(req.getParameter("view")));
    }

    /**
     * @param imdbId the imdb id the card sent with the form
     * @param changed true if the entry was changed
     * @return the card to go back to, or null for the top of the page when the id is made up or there is a message to read
     */
    String cardImdbId(String imdbId, boolean changed) {
        if (!changed || !SaveMovie.isImdbId(imdbId)) {
            return null;
        }
        return imdbId;
    }

    /**
     * makes one change to an entry on the user's own watchlist
     * @param user the signed in user
     * @param entryId the entry id from the form
     * @param action setWatched or remove
     * @param watched the new watched status, only used by setWatched
     * @return true if the entry was changed, false if it isn't theirs or the form doesn't make sense
     */
    boolean changeEntry(User user, String entryId, String action, boolean watched) {
        WatchlistEntry entry = findOwnEntry(user, entryId);
        if (entry == null) {
            return false;
        }

        if ("remove".equals(action)) {
            entryDao.delete(entry);
            return true;
        }
        if ("setWatched".equals(action)) {
            entry.setWatched(watched);
            entryDao.update(entry);
            return true;
        }
        return false;
    }

    /**
     * finds an entry only if it belongs to the user, so nobody can change a list by guessing ids
     * @param user the signed in user
     * @param entryId the entry id from the form
     * @return the user's entry, or null if the id is bad, the entry is gone or it is someone else's
     */
    WatchlistEntry findOwnEntry(User user, String entryId) {
        int id;
        try {
            id = Integer.parseInt(entryId);
        } catch (NumberFormatException e) {
            return null;
        }

        WatchlistEntry entry = entryDao.getById(id);
        if (entry == null) {
            return null;
        }
        if (entry.getUser().getId() != user.getId()) {
            logger.warn("User {} tried to change entry {} on another watchlist", user.getId(), id);
            return null;
        }
        return entry;
    }
}
