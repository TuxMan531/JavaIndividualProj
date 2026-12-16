package edu.matc.controller;

import edu.matc.omdb.MovieDetails;
import edu.matc.omdb.SearchItem;
import edu.matc.omdb.SearchResults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** tests how search results get ready for the page w made up omdb data so the tests can run offline */
class DiscoverTest {

    static final String POSTER = "https://m.media-amazon.com/images/M/poster.jpg";

    Discover discover;

    @BeforeEach
    void setUp() {
        discover = new Discover();
    }

    /** verifies the spaces around a title are dropped before searching */
    @Test
    void trimsQuery() {
        assertEquals("Dune", discover.cleanQuery("  Dune "));
    }

    /** verifies no title and a title of only spaces both count as no search */
    @Test
    void treatsMissingOrBlankQueryAsNoSearch() {
        assertEquals("", discover.cleanQuery(null));
        assertEquals("", discover.cleanQuery("   "));
    }

    /** verifies two releases with the same title stay separate movies with their own year and id */
    @Test
    void keepsBothDunes() {
        List<SearchItem> items = new ArrayList<>();
        items.add(makeItem("Dune", "2021", "tt1160419", POSTER));
        items.add(makeItem("Dune", "1984", "tt0087182", POSTER));

        List<MovieDetails> movies = discover.buildMovies(items, "Dune");
        assertEquals(2, movies.size());
        assertEquals("Dune", movies.get(0).getTitle());
        assertEquals("2021", movies.get(0).getYear());
        assertEquals("tt1160419", movies.get(0).getImdbID());
        assertEquals("Dune", movies.get(1).getTitle());
        assertEquals("1984", movies.get(1).getYear());
        assertEquals("tt0087182", movies.get(1).getImdbID());
    }

    /** both dunes should show up before dune part two */
    @Test
    void listsExactMatchesFirst() {
        List<SearchItem> items = new ArrayList<>();
        items.add(makeItem("Dune", "2021", "tt1160419", POSTER));
        items.add(makeItem("Dune: Part Two", "2024", "tt15239678", POSTER));
        items.add(makeItem("Dune", "1984", "tt0087182", POSTER));

        List<MovieDetails> movies = discover.buildMovies(items, "dune");
        assertEquals("2021", movies.get(0).getYear());
        assertEquals("1984", movies.get(1).getYear());
        assertEquals("2024", movies.get(2).getYear());
    }

    /** verifies a movie without a poster still has its title and year */
    @Test
    void keepsMovieWithoutPoster() {
        List<SearchItem> items = new ArrayList<>();
        items.add(makeItem("Dune", "1984", "tt0087182", "N/A"));

        MovieDetails movie = discover.buildMovies(items, "Dune").get(0);
        assertNull(movie.getPoster());
        assertEquals("Dune", movie.getTitle());
        assertEquals("1984", movie.getYear());
    }

    /** verifies a movie omdb lists twice only gets one card */
    @Test
    void skipsRepeatedMovie() {
        List<SearchItem> items = new ArrayList<>();
        items.add(makeItem("Dune", "2021", "tt1160419", POSTER));
        items.add(makeItem("Dune", "2021", "tt1160419", POSTER));

        assertEquals(1, discover.buildMovies(items, "Dune").size());
    }

    /** verifies the ids sent to omdb for the plots match the movies */
    @Test
    void listsImdbIdsInOrder() {
        List<SearchItem> items = new ArrayList<>();
        items.add(makeItem("Dune", "2021", "tt1160419", POSTER));
        items.add(makeItem("Dune", "1984", "tt0087182", POSTER));

        List<String> imdbIds = discover.getImdbIds(discover.buildMovies(items, "Dune"));
        assertEquals(List.of("tt1160419", "tt0087182"), imdbIds);
    }

    /** verifies each plot goes on the release it belongs to */
    @Test
    void addsPlotToMatchingRelease() {
        List<SearchItem> items = new ArrayList<>();
        items.add(makeItem("Dune", "2021", "tt1160419", POSTER));
        items.add(makeItem("Dune", "1984", "tt0087182", POSTER));
        List<MovieDetails> movies = discover.buildMovies(items, "Dune");

        Map<String, MovieDetails> details = new HashMap<>();
        details.put("tt0087182", makeDetails("the 1984 plot"));
        details.put("tt1160419", makeDetails("the 2021 plot"));

        discover.addPlots(movies, details);
        assertEquals("the 2021 plot", movies.get(0).getPlot());
        assertEquals("the 1984 plot", movies.get(1).getPlot());
    }

    /** verifies a movie is still listed when its details couldn't be looked up or have no plot */
    @Test
    void keepsMovieWithoutPlot() {
        List<SearchItem> items = new ArrayList<>();
        items.add(makeItem("Dune", "2021", "tt1160419", POSTER));
        items.add(makeItem("Dune", "1984", "tt0087182", POSTER));
        List<MovieDetails> movies = discover.buildMovies(items, "Dune");

        Map<String, MovieDetails> details = new HashMap<>();
        details.put("tt0087182", makeDetails("N/A")); // nothing for the 2021 one at all

        discover.addPlots(movies, details);
        assertEquals(2, movies.size());
        assertNull(movies.get(0).getPlot());
        assertNull(movies.get(1).getPlot());
    }

    /** verifies only a real https link is used as a poster */
    @Test
    void cleansPoster() {
        assertEquals(POSTER, discover.cleanPoster(POSTER));
        assertNull(discover.cleanPoster("N/A"));
        assertNull(discover.cleanPoster(null));
        assertNull(discover.cleanPoster("javascript:alert(1)"));
    }

    /** verifies the two answers omdb gives for a search without movies get their own message */
    @Test
    void explainsSearchWithoutMovies() {
        assertEquals("No matches. Try another title.", discover.getNoMoviesMessage(makeError("Movie not found!")));
        assertEquals("Too many matches. Try a longer title.", discover.getNoMoviesMessage(makeError("Too many results.")));
    }

    /** verifies any other error from omdb counts as a failed search and not as no matches */
    @Test
    void hasNoMessageForOtherErrors() {
        assertNull(discover.getNoMoviesMessage(makeError("Invalid API key!")));
        assertNull(discover.getNoMoviesMessage(makeError(null)));
    }

    /**
     * makes a movie the way omdb lists it in a search
     * @param title the title
     * @param year the year as text
     * @param imdbId the imdb id
     * @param poster the poster url or N/A
     * @return the search item
     */
    private SearchItem makeItem(String title, String year, String imdbId, String poster) {
        SearchItem item = new SearchItem();
        item.setTitle(title);
        item.setYear(year);
        item.setImdbID(imdbId);
        item.setPoster(poster);
        return item;
    }

    /**
     * @param plot the plot omdb sent
     * @return details with only that plot
     */
    private MovieDetails makeDetails(String plot) {
        MovieDetails details = new MovieDetails();
        details.setPlot(plot);
        return details;
    }

    /**
     * @param error the error omdb sent
     * @return search results without any movies
     */
    private SearchResults makeError(String error) {
        SearchResults results = new SearchResults();
        results.setResponse("False");
        results.setError(error);
        return results;
    }
}
