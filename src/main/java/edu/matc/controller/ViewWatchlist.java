package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import edu.matc.persistence.GenericDao;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** gets the signed in user's watchlist entries out of the database and sends them to the watchlist page */
@WebServlet(
        urlPatterns = {"/watchlist"}
)

public class ViewWatchlist extends HttpServlet {
    private final GenericDao<User> userDao = new GenericDao<>(User.class);
    private final GenericDao<WatchlistEntry> entryDao = new GenericDao<>(WatchlistEntry.class);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // use the user id from the session so changing the url can't switch accounts
        HttpSession session = req.getSession(false);
        User user = null;
        if (session != null && session.getAttribute("userId") != null) {
            user = userDao.getById((int) session.getAttribute("userId"));
        }
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/logIn");
            return;
        }

        req.setAttribute("user", user);
        req.setAttribute("entries", entryDao.getByPropertyEqual("user", user));
        resp.setHeader("Cache-Control", "no-store");

        RequestDispatcher dispatcher = req.getRequestDispatcher("/watchlist.jsp");
        dispatcher.forward(req, resp);
    }
}
