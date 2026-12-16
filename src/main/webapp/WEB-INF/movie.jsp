<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<c:set var="currentPage" value="movie"/>
<%@include file="/WEB-INF/head.jspf"%>
<body>
  <%@include file="/WEB-INF/navigation.jspf"%>
  <main class="wrap">
    <a class="back" href="<c:out value="${backUrl}"/>">
      <c:choose>
        <c:when test="${from == 'watchlist'}">Back to watchlist</c:when>
        <c:when test="${not empty query}">Back to results for “<c:out value="${query}"/>”</c:when>
        <c:otherwise>Back to Discover</c:otherwise>
      </c:choose>
    </a>
    <c:choose>
      <c:when test="${not empty movie}">
        <article class="movie-page">
          <c:set var="poster" value="${movie.poster}"/>
          <%@include file="/WEB-INF/poster.jspf"%>
          <div class="movie-body">
            <h1>
              <c:out value="${movie.title}"/>
              <c:if test="${not empty movie.year}">
                <span class="year"><c:out value="${movie.year}"/></span>
              </c:if>
            </h1>
            <c:if test="${not empty movie.plot}">
              <p class="plot"><c:out value="${movie.plot}"/></p>
            </c:if>
            <c:choose>
              <c:when test="${not empty entry}">
                <p class="movie-status">On your watchlist &middot; ${entry.watched ? 'Watched' : 'Not watched yet'}</p>
                <div class="movie-buttons">
                  <form action="editWatchlist" method="post">
                    <%@include file="/WEB-INF/formToken.jspf"%>
                    <%@include file="/WEB-INF/movieFields.jspf"%>
                    <input type="hidden" name="entryId" value="${entry.id}">
                    <input type="hidden" name="action" value="setWatched">
                    <c:choose>
                      <c:when test="${entry.watched}">
                        <%-- no watched field means not watched, the same as an unchecked box on the watchlist --%>
                        <button class="watched">Mark as unwatched</button>
                      </c:when>
                      <c:otherwise>
                        <input type="hidden" name="watched" value="true">
                        <button class="watch">Mark as watched</button>
                      </c:otherwise>
                    </c:choose>
                  </form>
                  <form action="editWatchlist" method="post">
                    <%@include file="/WEB-INF/formToken.jspf"%>
                    <%@include file="/WEB-INF/movieFields.jspf"%>
                    <input type="hidden" name="entryId" value="${entry.id}">
                    <input type="hidden" name="action" value="remove">
                    <button class="remove-button">Remove from watchlist</button>
                  </form>
                </div>
              </c:when>
              <c:when test="${not empty sessionScope.userId}">
                <div class="movie-buttons">
                  <form class="save-form" action="saveMovie" method="post">
                    <%@include file="/WEB-INF/formToken.jspf"%>
                    <%@include file="/WEB-INF/movieFields.jspf"%>
                    <button class="primary save"><span>Save to watchlist</span></button>
                  </form>
                  <form class="save-form" action="saveMovie" method="post">
                    <%@include file="/WEB-INF/formToken.jspf"%>
                    <%@include file="/WEB-INF/movieFields.jspf"%>
                    <input type="hidden" name="watched" value="true">
                    <button class="watch"><span>Mark as watched</span></button>
                  </form>
                </div>
              </c:when>
              <c:otherwise>
                <c:url var="login" value="/logIn">
                  <c:param name="page" value="movie"/>
                  <c:param name="imdbId" value="${movie.imdbID}"/>
                  <c:param name="q" value="${query}"/>
                  <c:param name="from" value="${from}"/>
                  <c:param name="view" value="${view}"/>
                </c:url>
                <div class="movie-buttons">
                  <a class="button primary save" href="<c:out value="${login}"/>">Sign in to save</a>
                </div>
              </c:otherwise>
            </c:choose>
            <dl class="movie-facts">
              <c:if test="${not empty movie.released}">
                <dt>Released</dt>
                <dd><c:out value="${movie.released}"/></dd>
              </c:if>
              <c:if test="${not empty movie.runtime}">
                <dt>Runtime</dt>
                <dd><c:out value="${movie.runtime}"/></dd>
              </c:if>
              <c:if test="${not empty movie.imdbRating}">
                <dt>IMDb rating</dt>
                <dd><c:out value="${movie.imdbRating}"/> out of 10</dd>
              </c:if>
              <c:if test="${not empty movie.genre}">
                <dt>Genres</dt>
                <dd><c:out value="${movie.genre}"/></dd>
              </c:if>
              <c:if test="${not empty movie.director}">
                <dt>Director</dt>
                <dd><c:out value="${movie.director}"/></dd>
              </c:if>
              <c:if test="${not empty movie.actors}">
                <dt>Actors</dt>
                <dd><c:out value="${movie.actors}"/></dd>
              </c:if>
            </dl>
          </div>
        </article>
      </c:when>
      <c:when test="${movieUnavailable}">
        <h1>This movie can't be loaded right now</h1>
        <p>Its details are unavailable at the moment. Try again in a few minutes.</p>
      </c:when>
      <c:otherwise>
        <h1>Movie not found</h1>
        <p>There is no movie at this link.</p>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>
