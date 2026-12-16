<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<%-- imported jsps share the request, not page scope --%>
<c:set var="currentPage" value="discover" scope="request"/>
<c:import url="/WEB-INF/head.jsp"/>
<body>
  <c:import url="/WEB-INF/navigation.jsp"/>
  <main class="wrap">
    <c:import url="/WEB-INF/searchForm.jsp"/>
    <c:choose>
      <c:when test="${searchFailed}">
        <h1>Search failed</h1>
        <p>We couldn't load results for “<c:out value="${query}"/>”.</p>
        <button class="retry" form="movie-search">Try again</button>
      </c:when>
      <c:when test="${not empty searchMessage}">
        <h1><c:out value="${searchMessage}"/></h1>
      </c:when>
      <c:when test="${searched}">
        <h1>Results for “<c:out value="${query}"/>”</h1>
        <c:set var="titleTag" value="h2" scope="request"/>
        <div class="results">
          <c:forEach var="result" items="${movies}">
            <c:set var="movie" value="${result}" scope="request"/>
            <c:import url="/WEB-INF/movieCard.jsp"/>
          </c:forEach>
        </div>
      </c:when>
      <c:when test="${not empty movieRows}">
        <div class="section-header">
          <h1>Discover</h1>
          <div class="views" role="group" aria-label="Movie layout" hidden>
            <button type="button" aria-label="Grid view" title="Grid view" aria-pressed="true"></button>
            <button type="button" aria-label="List view" title="List view" aria-pressed="false"></button>
          </div>
        </div>
        <c:set var="titleTag" value="h3" scope="request"/>
        <div class="featured">
          <c:forEach var="movieRow" items="${movieRows}" varStatus="status">
            <section class="shelf" aria-labelledby="shelf${status.count}">
              <div class="section-header">
                <div>
                  <h2 id="shelf${status.count}"><c:out value="${movieRow.key}"/></h2>
                  <c:if test="${movieRow.key == hotRow}">
                    <p>Past ${hotMonths} months &middot; ranked by IMDb votes</p>
                  </c:if>
                </div>
                <%-- script.js shows these, without it the row still scrolls by swipe, trackpad or arrow keys --%>
                <div class="shelf-buttons" hidden>
                  <button type="button" aria-label="Previous in <c:out value="${movieRow.key}"/>" title="Previous"></button>
                  <button type="button" aria-label="Next in <c:out value="${movieRow.key}"/>" title="Next"></button>
                </div>
              </div>
              <div class="shelf-row" role="group" aria-labelledby="shelf${status.count}" tabindex="0">
                <c:forEach var="rowMovie" items="${movieRow.value}">
                  <c:set var="movie" value="${rowMovie}" scope="request"/>
                  <c:import url="/WEB-INF/movieCard.jsp"/>
                </c:forEach>
              </div>
            </section>
          </c:forEach>
        </div>
      </c:when>
      <c:otherwise>
        <h1>Movies are unavailable right now</h1>
        <p>You can still search by title. Check back in a few minutes.</p>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>
