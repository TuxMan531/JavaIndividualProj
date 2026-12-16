package edu.matc.persistence;

import edu.matc.entity.User;
import edu.matc.entity.WatchlistEntry;
import org.hibernate.Session;
import org.hibernate.query.SelectionQuery;

import java.util.List;

/**
 * finds watchlist entries for the user who owns them
 * each lookup is one query that brings the movie and the user back with the entry
 */
public class WatchlistEntryDao extends GenericDao<WatchlistEntry> {

    // check the cognito sub too in case a user id gets reused
    private static final String OWNER_ENTRIES = "select e from WatchlistEntry e"
            + " join fetch e.movie m join fetch e.user u"
            + " where u.id = :ownerId and u.username = :username";

    /** creates a dao for watchlist entries */
    public WatchlistEntryDao() {
        super(WatchlistEntry.class);
    }

    /**
     * gets one user's whole watchlist
     * @param owner the user the watchlist belongs to
     * @return that user's entries, saved and watched
     */
    public List<WatchlistEntry> getByOwner(User owner) {
        try (Session session = getSession()) {
            return ownerQuery(session, "", owner).getResultList();
        }
    }

    /**
     * looks for one movie on a user's watchlist
     * @param owner the user the watchlist belongs to
     * @param imdbId the imdb id of the movie
     * @return the user's entry for that movie, or null when they haven't saved it
     */
    public WatchlistEntry getByOwnerAndImdbId(User owner, String imdbId) {
        try (Session session = getSession()) {
            return ownerQuery(session, " and m.imdbId = :imdbId", owner)
                    .setParameter("imdbId", imdbId)
                    .uniqueResult();
        }
    }

    /**
     * gets an entry by its id only if it is on the user's own watchlist
     * @param owner the user the watchlist belongs to
     * @param entryId the id of the entry
     * @return the user's entry, or null when it is gone or it is someone else's
     */
    public WatchlistEntry getByOwnerAndId(User owner, int entryId) {
        try (Session session = getSession()) {
            return ownerQuery(session, " and e.id = :entryId", owner)
                    .setParameter("entryId", entryId)
                    .uniqueResult();
        }
    }

    /**
     * @param session an open session
     * @param filter more hql for the end of the where, empty for the whole watchlist
     * @param owner the user the watchlist belongs to
     * @return the query for the owner's entries, with the owner's id and username already set
     */
    private SelectionQuery<WatchlistEntry> ownerQuery(Session session, String filter, User owner) {
        return session.createSelectionQuery(OWNER_ENTRIES + filter, WatchlistEntry.class)
                .setParameter("ownerId", owner.getId())
                .setParameter("username", owner.getUsername());
    }
}
