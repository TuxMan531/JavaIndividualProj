package edu.matc.controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** ends the session here and then the one on the cognito hosted page */
@WebServlet(
        urlPatterns = {"/logOut"}
)

public class LogOut extends HttpServlet {
    private String clientId;
    private String logoutUrl;
    private String logoutRedirectUrl;

    /**
     * gets the logout settings from ApplicationStartup
     * @throws ServletException if the servlet can't start
     */
    @Override
    public void init() throws ServletException {
        super.init();
        Properties properties = (Properties) getServletContext().getAttribute("cognitoProperties");
        clientId = properties.getProperty("client.id");
        logoutUrl = properties.getProperty("logoutURL");
        logoutRedirectUrl = properties.getProperty("logoutRedirectURL");
    }

    /**
     * logs out when the user submits the form
     * @param req servlet request
     * @param resp servlet response
     * @throws IOException if the redirect can't be sent
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!SessionUser.validForm(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        req.getSession().invalidate();

        if (clientId == null || logoutUrl == null || logoutRedirectUrl == null) {
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }
        // cognito has its own session too
        String url = logoutUrl + "?client_id=" + clientId
                + "&logout_uri=" + URLEncoder.encode(logoutRedirectUrl, StandardCharsets.UTF_8);
        resp.sendRedirect(url);
    }
}
