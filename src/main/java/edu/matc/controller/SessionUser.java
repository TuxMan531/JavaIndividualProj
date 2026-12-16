package edu.matc.controller;

import edu.matc.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** finds who is signed in so every servlet gets the owner from the session the same way */
public class SessionUser {

    /**
     * get the user from the session, never from the form
     * @param req servlet request
     * @return the signed in user, or null if nobody is signed in
     */
    public static User getUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("user");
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
