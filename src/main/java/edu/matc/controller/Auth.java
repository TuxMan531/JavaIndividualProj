package edu.matc.controller;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.matc.auth.Keys;
import edu.matc.auth.KeysItem;
import edu.matc.auth.TokenResponse;
import edu.matc.entity.User;
import edu.matc.persistence.GenericDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/** handles the callback from cognito after login */
@WebServlet(
        urlPatterns = {"/auth"}
)

public class Auth extends HttpServlet {
    private static final String ISSUER_URL = "https://cognito-idp.%s.amazonaws.com/%s";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final GenericDao<User> userDao = new GenericDao<>(User.class);

    String clientId;
    String clientSecret;
    String oauthUrl;
    String redirectUrl;
    String region;
    String poolId;
    Keys jwks;

    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * gets the cognito settings from ApplicationStartup
     * @throws ServletException if the servlet can't start
     */
    @Override
    public void init() throws ServletException {
        super.init();
        Properties properties = (Properties) getServletContext().getAttribute("cognitoProperties");
        clientId = properties.getProperty("client.id");
        clientSecret = properties.getProperty("client.secret");
        oauthUrl = properties.getProperty("oauthURL");
        redirectUrl = properties.getProperty("redirectURL");
        region = properties.getProperty("region");
        poolId = properties.getProperty("poolId");
    }

    /**
     * trades the auth code for an id token and starts a session for that user
     * @param req servlet request
     * @param resp servlet response
     * @throws ServletException if the error page can't be shown
     * @throws IOException if the redirect can't be sent
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String authCode = req.getParameter("code");
        String destination = "/watchlist";
        String errorMessage = null;

        if (clientId == null || clientSecret == null || oauthUrl == null || redirectUrl == null
                || region == null || poolId == null) {
            logger.error("Cannot check a log in, check the cognito settings");
            errorMessage = "Log in is not set up yet.";
        } else if (!stateMatches(req)) {
            logger.error("The state in the request does not match the one in the session");
            errorMessage = "This log in did not start here, or it was already used.";
        } else if (authCode == null) {
            logger.error("No auth code in the request");
            errorMessage = "Cognito did not send back an auth code.";
        } else {
            try {
                String sub = validate(getIdToken(buildAuthRequest(authCode)));
                User user = findOrCreateUser(sub);
                String moviePage = (String) req.getSession().getAttribute("moviePage");
                if (moviePage != null) {
                    destination = moviePage;
                }
                // start fresh so the old session id no longer works
                req.getSession().invalidate();
                // the user stays in the new session, so the other servlets don't look it up again
                req.getSession().setAttribute("user", user);
                req.getSession().setAttribute("formToken", UUID.randomUUID().toString());
            } catch (JWTVerificationException e) {
                logger.error("The id token did not pass verification: " + e.getMessage());
                errorMessage = "The token from Cognito is not valid.";
            } catch (Exception e) {
                logger.error("Error in the log in process", e);
                errorMessage = "Something went wrong logging in.";
            }
        }

        if (errorMessage != null) {
            req.setAttribute("errorMessage", errorMessage);
            req.getRequestDispatcher("/WEB-INF/loginError.jsp").forward(req, resp);
        } else {
            // redirect instead of forward so the code isn't left in the address bar
            resp.sendRedirect(req.getContextPath() + destination);
        }
    }

    /**
     * checks the state cognito sent back against the one LogIn put in the session
     * @param req servlet request
     * @return true if this browser session started the log in and the state wasn't used yet
     */
    private boolean stateMatches(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return false;
        }
        String expectedState = (String) session.getAttribute("loginState");
        session.removeAttribute("loginState"); // a state only works one time
        return expectedState != null && expectedState.equals(req.getParameter("state"));
    }

    /**
     * creates the request to the oauth2/token url in cognito
     * @param authCode auth code received from cognito as part of the login process
     * @return the constructed oauth request
     */
    private HttpRequest buildAuthRequest(String authCode) {
        String form = "grant_type=authorization_code"
                + "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
                + "&code=" + URLEncoder.encode(authCode, StandardCharsets.UTF_8)
                + "&redirect_uri=" + URLEncoder.encode(redirectUrl, StandardCharsets.UTF_8);

        String keys = clientId + ":" + clientSecret;
        String encoding = Base64.getEncoder().encodeToString(keys.getBytes(StandardCharsets.UTF_8));

        return HttpRequest.newBuilder().uri(URI.create(oauthUrl))
                .headers("Content-Type", "application/x-www-form-urlencoded", "Authorization", "Basic " + encoding)
                .POST(HttpRequest.BodyPublishers.ofString(form)).build();
    }

    /**
     * sends the request for a token to cognito and gets the id token out of the response
     * @param authRequest the request to the oauth2/token url in cognito
     * @return the id token, null if the response doesn't have one
     * @throws IOException if cognito turns the request down or the response can't be read
     * @throws InterruptedException if the request gets interrupted
     */
    private String getIdToken(HttpRequest authRequest) throws IOException, InterruptedException {
        HttpResponse<String> response = client.send(authRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Cognito answered the token request with status " + response.statusCode());
        }

        try {
            return mapper.readValue(response.body(), TokenResponse.class).getIdToken();
        } catch (JsonProcessingException e) {
            // jackson errors can include the token, keep it out of the log
            throw new IOException("Cannot read the token response from Cognito");
        }
    }

    /**
     * checks the id token and returns the user's cognito id
     * @param idToken the id token from the oauth2/token endpoint
     * @return the sub from the verified token
     * @throws IOException if there is no id token or no key to check it with
     */
    String validate(String idToken) throws IOException {
        if (idToken == null) {
            throw new IOException("The response from Cognito has no id token");
        }
        RSAPublicKey publicKey = getPublicKey(JWT.decode(idToken).getKeyId());

        // the iss of a token from my pool, https://docs.aws.amazon.com/cognito/latest/developerguide/amazon-cognito-user-pools-using-the-id-token.html
        String issuer = String.format(ISSUER_URL, region, poolId);

        JWTVerifier verifier = JWT.require(Algorithm.RSA256(publicKey, null))
                .withIssuer(issuer)
                .withAudience(clientId)
                .withClaim("token_use", "id")
                .build();

        DecodedJWT jwt = verifier.verify(idToken);

        // verify checks the date only if the token has one
        if (jwt.getExpiresAt() == null) {
            throw new JWTVerificationException("The token has no expiry");
        }
        if (jwt.getSubject() == null || jwt.getSubject().isEmpty()) {
            throw new JWTVerificationException("The token has no sub");
        }
        return jwt.getSubject();
    }

    /**
     * finds the signing key that matches the kid in the token header
     * @param keyId the kid from the token header
     * @return the public key with that kid
     * @throws IOException if the keys can't be loaded or none of them match
     */
    private RSAPublicKey getPublicKey(String keyId) throws IOException {
        if (jwks == null) {
            loadKeys();
        }
        for (KeysItem key : jwks.getKeys()) {
            if (key.getKid().equals(keyId)) {
                BigInteger modulus = new BigInteger(1, Base64.getUrlDecoder().decode(key.getN()));
                BigInteger exponent = new BigInteger(1, Base64.getUrlDecoder().decode(key.getE()));
                try {
                    return (RSAPublicKey) KeyFactory.getInstance("RSA")
                            .generatePublic(new RSAPublicKeySpec(modulus, exponent));
                } catch (GeneralSecurityException e) {
                    throw new IOException("Cannot build the public key", e);
                }
            }
        }
        throw new IOException("None of the user pool's keys match the token's kid");
    }

    /**
     * gets the JSON Web Key Set (JWKS) for the user pool from cognito
     * location: https://cognito-idp.{region}.amazonaws.com/{userPoolId}/.well-known/jwks.json
     * @throws IOException if the keys can't be downloaded or read
     */
    private void loadKeys() throws IOException {
        URL jwksUrl = new URL(String.format(ISSUER_URL, region, poolId) + "/.well-known/jwks.json");
        jwks = mapper.readValue(jwksUrl, Keys.class);
    }

    /**
     * uses the cognito sub as the username so each account only gets one row
     * @param sub the sub from a verified id token
     * @return that user from my database, added first if this is their first log in
     */
    User findOrCreateUser(String sub) {
        List<User> users = userDao.getByPropertyEqual("username", sub);
        if (!users.isEmpty()) {
            return users.get(0);
        }
        User user = new User(sub);
        userDao.insert(user); // the insert puts the new id in the user
        return user;
    }
}
