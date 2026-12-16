package edu.matc.omdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** the lookup by imdb id includes the short plot and the details for the movie page too */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MovieDetails extends SearchItem {

    @JsonProperty("Plot")
    private String plot;

    @JsonProperty("Released")
    private String released; // the full date, like 14 Dec 1984

    @JsonProperty("Runtime")
    private String runtime; // like 137 min

    @JsonProperty("Genre")
    private String genre; // all the genres in one string with commas between them

    @JsonProperty("Director")
    private String director;

    @JsonProperty("Actors")
    private String actors; // the main actors with commas between them

    @JsonProperty("imdbRating")
    private String imdbRating; // out of 10, omdb sends N/A for anything it doesn't have

    @JsonProperty("imdbVotes")
    private String imdbVotes; // the count has commas in it, like 1,234,567

    @JsonProperty("Response")
    private String response;

    /** @return the short plot */
    public String getPlot() {
        return plot;
    }

    /** @param plot the short plot */
    public void setPlot(String plot) {
        this.plot = plot;
    }

    /** @return the release date */
    public String getReleased() {
        return released;
    }

    /** @param released the release date */
    public void setReleased(String released) {
        this.released = released;
    }

    /** @return the runtime in minutes, as text */
    public String getRuntime() {
        return runtime;
    }

    /** @param runtime the runtime in minutes, as text */
    public void setRuntime(String runtime) {
        this.runtime = runtime;
    }

    /** @return the genres */
    public String getGenre() {
        return genre;
    }

    /** @param genre the genres */
    public void setGenre(String genre) {
        this.genre = genre;
    }

    /** @return the director */
    public String getDirector() {
        return director;
    }

    /** @param director the director */
    public void setDirector(String director) {
        this.director = director;
    }

    /** @return the main actors */
    public String getActors() {
        return actors;
    }

    /** @param actors the main actors */
    public void setActors(String actors) {
        this.actors = actors;
    }

    /** @return the imdb rating out of 10 */
    public String getImdbRating() {
        return imdbRating;
    }

    /** @param imdbRating the imdb rating out of 10 */
    public void setImdbRating(String imdbRating) {
        this.imdbRating = imdbRating;
    }

    /** @return how many imdb users voted on the rating, as text */
    public String getImdbVotes() {
        return imdbVotes;
    }

    /** @param imdbVotes how many imdb users voted on the rating, as text */
    public void setImdbVotes(String imdbVotes) {
        this.imdbVotes = imdbVotes;
    }

    /** @return True if omdb found the movie */
    public String getResponse() {
        return response;
    }

    /** @param response True or False */
    public void setResponse(String response) {
        this.response = response;
    }
}
