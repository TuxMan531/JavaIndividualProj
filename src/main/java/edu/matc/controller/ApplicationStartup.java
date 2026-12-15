package edu.matc.controller;

import edu.matc.util.PropertiesLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import java.io.IOException;
import java.util.Properties;

/** loads the cognito settings at startup like we did in week 7 */
@WebServlet(
        name = "applicationStartup",
        urlPatterns = {"/applicationStartup"},
        loadOnStartup = 1 // runs init when tomcat deploys the app, not on the first request
)

public class ApplicationStartup extends HttpServlet implements PropertiesLoader {
    private static final String[] SETTINGS = {"client.id", "client.secret", "loginURL", "oauthURL",
            "redirectURL", "logoutURL", "logoutRedirectURL", "region", "poolId"};

    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * shares the cognito settings between the login and logout servlets
     * @throws ServletException if the servlet can't start
     */
    @Override
    public void init() throws ServletException {
        super.init();
        Properties properties = new Properties();
        try {
            properties = loadProperties("/cognito.properties");
        } catch (IOException | NullPointerException e) {
            logger.error("Cannot load cognito.properties, only the environment variables will be used");
        }

        // use the beanstalk settings on aws and cognito.properties locally
        for (String setting : SETTINGS) {
            String value = System.getenv("COGNITO_" + setting.toUpperCase().replace('.', '_'));
            if (value != null) {
                properties.setProperty(setting, value);
            }
        }
        getServletContext().setAttribute("cognitoProperties", properties);
    }
}
