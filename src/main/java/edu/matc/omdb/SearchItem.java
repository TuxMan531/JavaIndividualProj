package edu.matc.omdb;

import com.fasterxml.jackson.annotation.JsonProperty;

/** one movie in the search results from omdb */
public class SearchItem {

    @JsonProperty("Title")
    private String title;

    @JsonProperty("Year")
    private String year; // omdb sends the year as text

    @JsonProperty("imdbID")
    private String imdbID; // matches imdb_id in the movie table

    @JsonProperty("Type")
    private String type;

    @JsonProperty("Poster")
    private String poster; // a url to the poster, or N/A when there isn't one

    /** @return the title */
    public String getTitle() {
        return title;
    }

    /** @param title the title */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return the year the movie came out */
    public String getYear() {
        return year;
    }

    /** @param year the year the movie came out */
    public void setYear(String year) {
        this.year = year;
    }

    /** @return the imdb id */
    public String getImdbID() {
        return imdbID;
    }

    /** @param imdbID the imdb id */
    public void setImdbID(String imdbID) {
        this.imdbID = imdbID;
    }

    /** @return movie, series, etc */
    public String getType() {
        return type;
    }

    /** @param type movie, series, etc */
    public void setType(String type) {
        this.type = type;
    }

    /** @return the poster url */
    public String getPoster() {
        return poster;
    }

    /** @param poster the poster url */
    public void setPoster(String poster) {
        this.poster = poster;
    }
}
