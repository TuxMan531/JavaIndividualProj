<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%-- the same poster and watchlist buttons are used on discover and in the results --%>
<c:set var="poster" value="${movie.poster}" scope="request"/>
<c:set var="movieName" value="${movie.title} (${movie.year})"/>
<c:set var="savedEntry" value="${savedEntries[movie.imdbID]}"/>
<article class="movie" id="<c:out value="${movie.imdbID}"/>">
  <c:import url="/WEB-INF/poster.jsp"/>
  <div class="movie-body">
    <%-- h3 under a row's name on discover, h2 in the results --%>
    <${titleTag} class="movie-title">
      <%-- the movie page gets the search too so its back link can return to these results --%>
      <c:url var="movieUrl" value="/movie">
        <c:param name="id" value="${movie.imdbID}"/>
        <c:if test="${not empty query}">
          <c:param name="q" value="${query}"/>
        </c:if>
      </c:url>
      <a href="<c:out value="${movieUrl}"/>"><c:out value="${movie.title}"/></a>
      <span class="year"><c:out value="${movie.year}"/></span>
    </${titleTag}>
    <c:if test="${not empty movie.plot}">
      <p class="plot"><c:out value="${movie.plot}"/></p>
    </c:if>
    <%-- the bookmark is first and the eye second, the text in each one is its label --%>
    <div class="movie-action">
      <c:choose>
        <c:when test="${not empty savedEntry}">
          <%-- a watched movie is in the watched view of the watchlist, not in saved --%>
          <a class="saved" href="${savedEntry.watched ? 'watchlist?view=watched' : 'watchlist'}" aria-label="Saved to watchlist, <c:out value="${movieName}"/>">
            <span>Saved to watchlist</span>
          </a>
          <form class="save-form" action="editWatchlist" method="post">
            <c:import url="/WEB-INF/formToken.jsp"/>
            <%-- page and imdbId bring the change back to this card --%>
            <input type="hidden" name="page" value="discover">
            <input type="hidden" name="imdbId" value="<c:out value="${movie.imdbID}"/>">
            <input type="hidden" name="q" value="<c:out value="${query}"/>">
            <input type="hidden" name="entryId" value="${savedEntry.id}">
            <input type="hidden" name="action" value="setWatched">
            <c:choose>
              <c:when test="${savedEntry.watched}">
                <%-- no watched field means not watched, the same as an unchecked box on the watchlist --%>
                <button class="watched" aria-label="Watched, mark as unwatched, <c:out value="${movieName}"/>">
                  <span>Mark as unwatched</span>
                </button>
              </c:when>
              <c:otherwise>
                <input type="hidden" name="watched" value="true">
                <button class="watch" aria-label="Mark as watched, <c:out value="${movieName}"/>">
                  <span>Mark as watched</span>
                </button>
              </c:otherwise>
            </c:choose>
          </form>
        </c:when>
        <c:when test="${not empty sessionScope.user}">
          <form class="save-form" action="saveMovie" method="post">
            <c:import url="/WEB-INF/formToken.jsp"/>
            <input type="hidden" name="imdbId" value="<c:out value="${movie.imdbID}"/>">
            <input type="hidden" name="q" value="<c:out value="${query}"/>">
            <button aria-label="Save to watchlist, <c:out value="${movieName}"/>">
              <span>Save to watchlist</span>
            </button>
          </form>
          <%-- saves the movie as already watched --%>
          <form class="save-form" action="saveMovie" method="post">
            <c:import url="/WEB-INF/formToken.jsp"/>
            <input type="hidden" name="imdbId" value="<c:out value="${movie.imdbID}"/>">
            <input type="hidden" name="q" value="<c:out value="${query}"/>">
            <input type="hidden" name="watched" value="true">
            <button class="watch" aria-label="Mark as watched, <c:out value="${movieName}"/>">
              <span>Mark as watched</span>
            </button>
          </form>
        </c:when>
        <c:otherwise>
          <%-- signing in comes back to this card and changes nothing, they click again after --%>
          <c:url var="login" value="/logIn">
            <c:param name="imdbId" value="${movie.imdbID}"/>
            <c:param name="q" value="${query}"/>
          </c:url>
          <a href="<c:out value="${login}"/>" aria-label="Sign in to save, <c:out value="${movieName}"/>">
            <span>Sign in to save</span>
          </a>
          <a class="watch" href="<c:out value="${login}"/>" aria-label="Sign in to mark watched, <c:out value="${movieName}"/>">
            <span>Sign in to mark watched</span>
          </a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</article>
