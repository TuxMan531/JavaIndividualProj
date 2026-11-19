package edu.matc.omdb;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** the results of an omdb title search */
public class SearchResults {

    @JsonProperty("Search")
    private List<SearchItem> search;

    @JsonProperty("totalResults")
    private String totalResults;

    @JsonProperty("Response")
    private String response; // "True" or "False", as text not a boolean

    @JsonProperty("Error")
    private String error; // only there when the response is False

    /** @return the movies that matched, null when nothing did */
    public List<SearchItem> getSearch() {
        return search;
    }

    /** @param search the movies that matched */
    public void setSearch(List<SearchItem> search) {
        this.search = search;
    }

    /** @return total matches across all pages */
    public String getTotalResults() {
        return totalResults;
    }

    /** @param totalResults how many matches there are in total */
    public void setTotalResults(String totalResults) {
        this.totalResults = totalResults;
    }

    /** @return True if the search found anything */
    public String getResponse() {
        return response;
    }

    /** @param response True or False */
    public void setResponse(String response) {
        this.response = response;
    }

    /** @return what went wrong, like Movie not found! */
    public String getError() {
        return error;
    }

    /** @param error what went wrong */
    public void setError(String error) {
        this.error = error;
    }
}
