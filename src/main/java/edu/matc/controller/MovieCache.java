package edu.matc.controller;

import edu.matc.omdb.MovieDetails;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * keeps the movies people opened today in memory so their pages don't go back to omdb every time.
 * the whole app shares one cache, it only holds the public details from omdb and never anything from
 * a watchlist. the movies in it are shared between requests, so they are cleaned up before they go in
 * and nothing changes them after that
 */
public class MovieCache {
    static final int MAX_MOVIES = 50;
    static final int MAX_VIEWERS = 1000; // for one movie, more than that doesn't change which movies stay

    private final Map<String, CachedMovie> movies = new HashMap<>();
    private LocalDate day; // the day the movies in the cache are from
    private long uses; // goes up every time a movie is used, the lowest one was used the longest ago

    /**
     * looks for a movie that was already opened today
     * @param imdbId the exact imdb id of the movie
     * @param viewer who opened its page, or null when the movie is only being read and nobody opened it
     * @param today the date right now, the cache starts over when it changes
     * @return the movie, or null when it isn't in the cache
     */
    synchronized MovieDetails get(String imdbId, String viewer, LocalDate today) {
        startNewDay(today);
        CachedMovie cached = movies.get(imdbId);
        if (cached == null) {
            return null;
        }
        use(cached, viewer);
        return cached.details;
    }

    /**
     * adds a movie omdb just sent back, the one with the fewest viewers goes when the cache is full
     * @param details the checked and cleaned up movie, it can't be changed after this
     * @param viewer who opened its page
     * @param today the date right now
     */
    synchronized void put(MovieDetails details, String viewer, LocalDate today) {
        if (details == null || !SaveMovie.isImdbId(details.getImdbID())) {
            return;
        }
        startNewDay(today);
        CachedMovie cached = movies.get(details.getImdbID());
        if (cached == null) {
            if (movies.size() >= MAX_MOVIES) {
                removeLeastPopular();
            }
            cached = new CachedMovie(details);
            movies.put(details.getImdbID(), cached);
        }
        // when two people looked it up at the same moment the first copy stays and both of them count
        use(cached, viewer);
    }

    /** @return how many movies are in the cache */
    synchronized int size() {
        return movies.size();
    }

    /**
     * @param imdbId the imdb id of a movie
     * @return how many different people opened it today, 0 when it isn't in the cache
     */
    synchronized int viewerCount(String imdbId) {
        CachedMovie cached = movies.get(imdbId);
        if (cached == null) {
            return 0;
        }
        return cached.viewers.size();
    }

    /**
     * empties the cache the first time it is used on a new day
     * @param today the date right now
     */
    private void startNewDay(LocalDate today) {
        if (!today.equals(day)) {
            movies.clear();
            day = today;
        }
    }

    /**
     * marks the movie as just used and counts the viewer, the set only counts each viewer once
     * @param cached the movie from the cache
     * @param viewer who opened its page, or null
     */
    private void use(CachedMovie cached, String viewer) {
        uses++;
        cached.lastUsed = uses;
        if (viewer != null && cached.viewers.size() < MAX_VIEWERS) {
            cached.viewers.add(viewer);
        }
    }

    /** makes room by taking out the movie with the fewest viewers, the one used longest ago when it's a tie */
    private void removeLeastPopular() {
        CachedMovie leastPopular = null;
        for (CachedMovie cached : movies.values()) {
            if (leastPopular == null || cached.viewers.size() < leastPopular.viewers.size()) {
                leastPopular = cached;
            } else if (cached.viewers.size() == leastPopular.viewers.size()
                    && cached.lastUsed < leastPopular.lastUsed) {
                leastPopular = cached;
            }
        }
        if (leastPopular != null) {
            movies.remove(leastPopular.details.getImdbID());
        }
    }

    /** one movie in the cache with the people who opened it today */
    private static class CachedMovie {
        private final MovieDetails details;
        private final Set<String> viewers = new HashSet<>();
        private long lastUsed;

        CachedMovie(MovieDetails details) {
            this.details = details;
        }
    }
}
