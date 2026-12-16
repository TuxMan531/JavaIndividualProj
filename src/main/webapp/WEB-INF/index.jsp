<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<c:set var="currentPage" value="discover"/>
<%@include file="/WEB-INF/head.jspf"%>
<body>
  <%@include file="/WEB-INF/navigation.jspf"%>
  <main class="wrap">
    <%@include file="/WEB-INF/searchForm.jspf"%>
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
        <div class="results">
          <c:forEach var="movie" items="${movies}">
            <%@include file="/WEB-INF/movieCard.jspf"%>
          </c:forEach>
        </div>
      </c:when>
      <c:when test="${not empty featuredMovies}">
        <div class="section-header">
          <h1>Featured movies</h1>
          <div class="views" role="group" aria-label="Featured movie layout" hidden>
            <button type="button" aria-label="Grid view" title="Grid view" aria-pressed="true"></button>
            <button type="button" aria-label="List view" title="List view" aria-pressed="false"></button>
          </div>
        </div>
        <div class="featured">
          <c:forEach var="movie" items="${featuredMovies}">
            <%@include file="/WEB-INF/movieCard.jspf"%>
          </c:forEach>
        </div>
      </c:when>
      <c:otherwise>
        <h1>Featured movies are unavailable</h1>
        <p>You can still search by title. Check back in a few minutes.</p>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>
