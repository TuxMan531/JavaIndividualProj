package edu.matc.controller;

import edu.matc.omdb.MovieDetails;
import edu.matc.persistence.OmdbDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** the rows of movies on discover, looked up once a day and shared by everyone who visits */
public class MovieCatalog {
    static final int ROW_SIZE = 8;
    static final int HOT_MONTHS = 3; // the page says this under the hot row's name
    static final String HOT = "Hot movies";
    static final long RETRY_WAIT = 5 * 60 * 1000; // five minutes in milliseconds

    // change the ids below to refresh a row, a movie only goes in the first row that lists it

    // interstellar, the matrix, the dark knight, the shawshank redemption, dune (2021),
    // inception, pulp fiction and the godfather
    private static final List<String> FEATURED_IMDB_IDS = List.of("tt0816692", "tt0133093", "tt0468569",
            "tt0111161", "tt1160419", "tt1375666", "tt0110912", "tt0068646");

    // omdb has no trending list, so this is a pool of new and upcoming movies to pick the hot ones from
    private static final List<String> HOT_IMDB_IDS = List.of("tt34890576", "tt32558705", "tt2056785",
            "tt27419420", "tt2321555", "tt31450459", "tt37510326", "tt35538033", "tt32261958", "tt38077943",
            "tt27988879", "tt34384661", "tt34966140", "tt21357150", "tt26735127", "tt32557122");

    // toy story, spirited away, into the spider-verse, wall-e, the lion king (1994), coco,
    // finding nemo and the incredibles
    private static final List<String> ANIMATION_IMDB_IDS = List.of("tt0114709", "tt0245429", "tt4633694",
            "tt0910970", "tt0110357", "tt2380307", "tt0266543", "tt0317705");

    // mad max fury road, die hard, john wick, gladiator, terminator 2, top gun maverick,
    // raiders of the lost ark and mission impossible fallout
    private static final List<String> ACTION_IMDB_IDS = List.of("tt1392190", "tt0095016", "tt2911666",
            "tt0172495", "tt0103064", "tt1745960", "tt0082971", "tt4912910");

    // blade runner, blade runner 2049, arrival, alien, back to the future, 2001 a space odyssey,
    // jurassic park and ex machina
    private static final List<String> SCI_FI_IMDB_IDS = List.of("tt0083658", "tt1856101", "tt2543164",
            "tt0078748", "tt0088763", "tt0062622", "tt0107290", "tt0470752");

    // omdb sends the release date like 14 Dec 1984
    private static final DateTimeFormatter RELEASED_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final Logger logger = LogManager.getLogger(this.getClass());
    private final OmdbDao omdbDao;
    private final Map<String, List<String>> rowImdbIds = new LinkedHashMap<>();

    private Map<String, List<MovieDetails>> rows = new LinkedHashMap<>();
    private LocalDate loadedOn;
    private long nextLookup;

    /**
     * lists the rows in the order discover shows them
     * @param omdbDao looks the movies up
     */
    public MovieCatalog(OmdbDao omdbDao) {
        this.omdbDao = omdbDao;
        rowImdbIds.put("Featured movies", FEATURED_IMDB_IDS);
        rowImdbIds.put(HOT, HOT_IMDB_IDS);
        rowImdbIds.put("Animation", ANIMATION_IMDB_IDS);
        rowImdbIds.put("Action", ACTION_IMDB_IDS);
        rowImdbIds.put("Sci-fi", SCI_FI_IMDB_IDS);
    }

    /**
     * @return the movies for each row by the row's name, in page order, a row without movies is left out
     */
    public Map<String, List<MovieDetails>> getRows() {
        return getRows(LocalDate.now(), System.currentTimeMillis());
    }

    /**
     * looks every row up the first time it is needed each day and keeps the answer for later visits
     * @param today the date the hot movies are picked for
     * @param now the time in milliseconds, for waiting between tries when omdb is down
     * @return the movies for each row by the row's name
     */
    synchronized Map<String, List<MovieDetails>> getRows(LocalDate today, long now) {
        if (today.equals(loadedOn) || now < nextLookup) {
            return rows;
        }

        Map<String, List<MovieDetails>> newRows = new LinkedHashMap<>();
        Set<String> shownImdbIds = new HashSet<>();
        boolean omdbDown = false;
        for (String name : rowImdbIds.keySet()) {
            List<String> imdbIds = rowImdbIds.get(name);
            Map<String, MovieDetails> details = lookUp(imdbIds);
            if (details.isEmpty()) {
                // nothing at all came back, don't make the visitor wait on the rest of the rows too
                logger.error("Cannot look up the {} row for discover", name);
                omdbDown = true;
                break;
            }

            List<MovieDetails> found = new ArrayList<>();
            for (String imdbId : imdbIds) {
                if (details.get(imdbId) != null) {
                    found.add(details.get(imdbId));
                }
            }
            if (name.equals(HOT)) {
                found = rankHotMovies(found, today);
            }
            newRows.put(name, pickMovies(found, shownImdbIds));
        }

        // a new map every time, a page that is still being drawn keeps reading the old one
        Map<String, List<MovieDetails>> allRows = new LinkedHashMap<>();
        for (String name : rowImdbIds.keySet()) {
            List<MovieDetails> movies = newRows.get(name);
            if (movies == null) {
                movies = rows.get(name); // this row wasn't looked up, keep what it had
            }
            if (movies != null && !movies.isEmpty()) {
                allRows.put(name, movies);
            }
        }
        rows = allRows;

        if (omdbDown) {
            nextLookup = now + RETRY_WAIT;
        } else {
            loadedOn = today;
        }
        return rows;
    }

    /**
     * one request to omdb for each id, all sent at the same time
     * @param imdbIds the imdb ids in a row
     * @return the movies omdb answered with by imdb id
     */
    Map<String, MovieDetails> lookUp(List<String> imdbIds) {
        return omdbDao.getByImdbIds(imdbIds);
    }

    /**
     * takes the first movies for a row and skips any that an earlier row already shows
     * @param found the movies omdb answered with, in the order to show them
     * @param shownImdbIds the imdb ids in the rows so far, the picked ones get added
     * @return up to 8 movies with the poster and plot cleaned up
     */
    private List<MovieDetails> pickMovies(List<MovieDetails> found, Set<String> shownImdbIds) {
        List<MovieDetails> movies = new ArrayList<>();
        for (MovieDetails movie : found) {
            if (movies.size() == ROW_SIZE) {
                break;
            }
            if (shownImdbIds.contains(movie.getImdbID())) {
                continue;
            }
            shownImdbIds.add(movie.getImdbID());
            movie.setPoster(Discover.cleanPoster(movie.getPoster()));
            movie.setPlot(Discover.cleanPlot(movie.getPlot()));
            movies.add(movie);
        }
        return movies;
    }

    /**
     * keeps the movies that came out in the past 3 calendar months up to and including today, most voted on first
     * @param pool the new and upcoming movies omdb answered with
     * @param today the last day a movie can be released on to count
     * @return the released movies by imdb votes, the ones without votes last
     */
    List<MovieDetails> rankHotMovies(List<MovieDetails> pool, LocalDate today) {
        LocalDate firstDay = today.minusMonths(HOT_MONTHS);
        List<MovieDetails> hotMovies = new ArrayList<>();
        for (MovieDetails movie : pool) {
            LocalDate released = parseReleased(movie.getReleased());
            if (released == null || released.isBefore(firstDay) || released.isAfter(today)) {
                continue; // too old, not out yet or no date to go by
            }

            // find the first movie this one ranks ahead of
            int position = 0;
            while (position < hotMovies.size() && !ranksBefore(movie, hotMovies.get(position))) {
                position++;
            }
            hotMovies.add(position, movie);
        }
        return hotMovies;
    }

    /**
     * @param movie a released movie
     * @param other the movie to compare it to
     * @return true if movie has more votes, or the same votes and a newer release date
     */
    boolean ranksBefore(MovieDetails movie, MovieDetails other) {
        long votes = parseVotes(movie.getImdbVotes());
        long otherVotes = parseVotes(other.getImdbVotes());
        if (votes != otherVotes) {
            return votes > otherVotes;
        }
        return parseReleased(movie.getReleased()).isAfter(parseReleased(other.getReleased()));
    }

    /**
     * @param votes the vote count omdb sent, like 1,234,567
     * @return the count as a number, or -1 when omdb sent nothing or N/A so it sorts last
     */
    long parseVotes(String votes) {
        if (votes == null) {
            return -1;
        }
        try {
            return Long.parseLong(votes.replace(",", "").trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * @param released the release date omdb sent, like 14 Dec 1984
     * @return the date, or null when omdb sent nothing or N/A
     */
    LocalDate parseReleased(String released) {
        if (released == null) {
            return null;
        }
        try {
            return LocalDate.parse(released.trim(), RELEASED_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
