package edu.matc.omdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** the lookup by imdb id includes the short plot too */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MovieDetails extends SearchItem {

    @JsonProperty("Plot")
    private String plot;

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

    /** @return True if omdb found the movie */
    public String getResponse() {
        return response;
    }

    /** @param response True or False */
    public void setResponse(String response) {
        this.response = response;
    }
}
