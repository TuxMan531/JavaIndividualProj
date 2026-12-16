package edu.matc.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.UUID;

/** sends the user to cognito to log in or sign up */
@WebServlet(
        urlPatterns = {"/logIn"}
)

public class LogIn extends HttpServlet {
    private final Logger logger = LogManager.getLogger(this.getClass());
    private String clientId;
    private String loginUrl;
    private String redirectUrl;

    /**
     * gets the login settings from ApplicationStartup
     * @throws ServletException if the servlet can't start
     */
    @Override
    public void init() throws ServletException {
        super.init();
        Properties properties = (Properties) getServletContext().getAttribute("cognitoProperties");
        clientId = properties.getProperty("client.id");
        loginUrl = properties.getProperty("loginURL");
        redirectUrl = properties.getProperty("redirectURL");
    }

    /**
     * routes to the aws hosted cognito login page
     * @param req servlet request
     * @param resp servlet response
     * @throws ServletException if the error page can't be shown
     * @throws IOException if the redirect can't be sent
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (clientId == null || loginUrl == null || redirectUrl == null) {
            logger.error("Cannot build the login url, check the cognito settings");
            req.setAttribute("errorMessage", "Log in is not set up yet.");
            req.getRequestDispatcher("/WEB-INF/loginError.jsp").forward(req, resp);
            return;
        }

        // sign in to save goes back to that movie, a normal sign in opens the watchlist
        String imdbId = req.getParameter("imdbId");
        String movieUrl = ViewMovie.returnUrl(req);
        if (movieUrl != null) {
            req.getSession().setAttribute("moviePage", movieUrl);
        } else if (SaveMovie.isImdbId(imdbId)) {
            req.getSession().setAttribute("moviePage", Discover.moviePage(req, imdbId));
        } else {
            req.getSession().removeAttribute("moviePage");
        }

        // match the callback to the browser that started the login
        String state = UUID.randomUUID().toString();
        req.getSession().setAttribute("loginState", state);

        String url = loginUrl + "?response_type=code&client_id=" + clientId
                + "&redirect_uri=" + URLEncoder.encode(redirectUrl, StandardCharsets.UTF_8)
                + "&state=" + state;
        resp.sendRedirect(url);
    }
}
