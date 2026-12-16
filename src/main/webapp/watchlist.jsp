<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<%@include file="/WEB-INF/head.jspf"%>
<body class="page-watchlist">
  <c:set var="currentPage" value="watchlist"/>
  <%@include file="/WEB-INF/navigation.jspf"%>
  <main class="wrap watchlist">
    <h1>Watchlist</h1>
    <p class="watchlist-meta">Your private list · ${entries.size()} ${entries.size() == 1 ? 'saved movie' : 'saved movies'}</p>
    <c:choose>
      <c:when test="${empty entries}">
        <div class="empty-state">
          <p class="empty-message">Your watchlist is empty.</p>
          <a class="button" href="index.html">Browse movies</a>
        </div>
      </c:when>
      <c:otherwise>
        <ul class="watchlist-entries">
          <c:forEach var="entry" items="${entries}">
            <li class="watchlist-entry">
              <c:set var="posterKey" value="poster.${entry.movie.imdbId}"/>
              <c:set var="poster" value="${sessionScope[posterKey]}"/>
              <%@include file="/WEB-INF/poster.jspf"%>
              <div>
                <h2><c:out value="${entry.movie.title}"/> <span class="movie-year">(${entry.movie.releaseYear})</span></h2>
                <%-- the box shows what is saved, script.js sends the form as soon as it changes --%>
                <form class="watched-form" action="editWatchlist" method="post">
                  <%@include file="/WEB-INF/formToken.jspf"%>
                  <input type="hidden" name="entryId" value="${entry.id}">
                  <input type="hidden" name="action" value="setWatched">
                  <label class="watched-label">
                    <input type="checkbox" name="watched" value="true" aria-label="Watched <c:out value="${entry.movie.title}"/> (${entry.movie.releaseYear})" ${entry.watched ? 'checked' : ''}>
                    Watched
                  </label>
                  <button>Update</button>
                </form>
              </div>
              <form class="remove-form" action="editWatchlist" method="post">
                <%@include file="/WEB-INF/formToken.jspf"%>
                <input type="hidden" name="entryId" value="${entry.id}">
                <input type="hidden" name="action" value="remove">
                <button class="remove-button" aria-label="Remove <c:out value="${entry.movie.title}"/> (${entry.movie.releaseYear})">Remove</button>
              </form>
            </li>
          </c:forEach>
        </ul>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>
