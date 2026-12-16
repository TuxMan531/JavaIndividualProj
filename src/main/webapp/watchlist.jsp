<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<c:set var="currentPage" value="watchlist" scope="request"/>
<c:import url="/WEB-INF/head.jsp"/>
<body>
  <c:import url="/WEB-INF/navigation.jsp"/>
  <main class="wrap watchlist">
    <h1>Watchlist</h1>
    <div class="watchlist-views" role="group" aria-label="Watchlist views">
      <a class="button" href="watchlist" ${view == 'saved' ? 'aria-current="page"' : ''}>Saved <span>${savedCount}</span></a>
      <a class="button" href="watchlist?view=watched" ${view == 'watched' ? 'aria-current="page"' : ''}>Watched <span>${watchedCount}</span></a>
    </div>
    <c:choose>
      <c:when test="${empty entries}">
        <div class="empty-state">
          <c:choose>
            <c:when test="${view == 'watched'}">
              <p class="empty-message">Movies you mark as watched will appear here.</p>
            </c:when>
            <c:when test="${watchedCount > 0}">
              <p class="empty-message">You’ve watched everything you saved.</p>
            </c:when>
            <c:otherwise>
              <p class="empty-message">Your watchlist is empty.</p>
            </c:otherwise>
          </c:choose>
          <a class="button" href="index.html">Browse movies</a>
        </div>
      </c:when>
      <c:otherwise>
        <ul class="watchlist-entries">
          <c:forEach var="entry" items="${entries}">
            <li class="watchlist-entry">
              <c:set var="posterKey" value="poster.${entry.movie.imdbId}"/>
              <c:set var="poster" value="${sessionScope[posterKey]}" scope="request"/>
              <c:import url="/WEB-INF/poster.jsp"/>
              <div class="entry-info">
                <c:url var="movieUrl" value="/movie">
                  <c:param name="id" value="${entry.movie.imdbId}"/>
                  <c:param name="from" value="watchlist"/>
                  <c:if test="${view == 'watched'}">
                    <c:param name="view" value="watched"/>
                  </c:if>
                </c:url>
                <h2><a href="<c:out value="${movieUrl}"/>"><c:out value="${entry.movie.title}"/></a> <span class="year">${entry.movie.releaseYear}</span></h2>
                <%-- script.js submits the form when the box changes --%>
                <form class="watched-form" action="editWatchlist" method="post">
                  <c:import url="/WEB-INF/formToken.jsp"/>
                  <input type="hidden" name="view" value="${view}">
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
                <c:import url="/WEB-INF/formToken.jsp"/>
                <input type="hidden" name="view" value="${view}">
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
