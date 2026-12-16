package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.persistence.GenericDao;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** finds who is signed in so every servlet gets the owner from the session the same way */
public class SessionUser {
    private static final GenericDao<User> USER_DAO = new GenericDao<>(User.class);

    /**
     * uses the user id Auth put in the session, never anything from the url or a form
     * @param req servlet request
     * @return the signed in user, or null if nobody is signed in
     */
    public static User getUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            return null;
        }
        return USER_DAO.getById((int) session.getAttribute("userId"));
    }

    /**
     * @param req the submitted form
     * @return true if the form came from this login
     */
    public static boolean validForm(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String token = req.getParameter("formToken");
        return session != null && token != null && token.equals(session.getAttribute("formToken"));
    }
}
