package edu.matc.controller;

import edu.matc.persistence.OmdbDao;
import edu.matc.util.PropertiesLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import java.io.IOException;
import java.util.Properties;

/** loads the cognito settings, opens the omdb client and makes the movie cache once when the app starts */
@WebServlet(
        name = "applicationStartup",
        urlPatterns = {"/applicationStartup"},
        loadOnStartup = 1 // runs init when tomcat deploys the app, not on the first request
)

public class ApplicationStartup extends HttpServlet implements PropertiesLoader {
    private OmdbDao omdbDao;
    private static final String[] SETTINGS = {"client.id", "client.secret", "loginURL", "oauthURL",
            "redirectURL", "logoutURL", "logoutRedirectURL", "region", "poolId"};

    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * shares the settings, omdb client and movie cache between servlets
     * @throws ServletException if the servlet can't start
     */
    @Override
    public void init() throws ServletException {
        super.init();
        Properties properties = new Properties();
        if (getClass().getResource("/cognito.properties") != null) {
            try {
                properties = loadProperties("/cognito.properties");
            } catch (IOException e) {
                logger.error("Cannot read cognito.properties", e);
            }
        }

        // use the beanstalk settings on aws and cognito.properties locally
        for (String setting : SETTINGS) {
            String name = "COGNITO_" + setting.toUpperCase().replace('.', '_');
            String value = System.getProperty(name, System.getenv(name));
            if (value != null) {
                properties.setProperty(setting, value);
            }
        }
        getServletContext().setAttribute("cognitoProperties", properties);

        omdbDao = new OmdbDao();
        getServletContext().setAttribute("omdbDao", omdbDao);

        // one cache of the movies people open, shared by every servlet and gone when the app stops
        getServletContext().setAttribute("movieCache", new MovieCache());
    }

    /** close the client when tomcat stops the app */
    @Override
    public void destroy() {
        if (omdbDao != null) {
            omdbDao.close();
        }
        super.destroy();
    }
}
