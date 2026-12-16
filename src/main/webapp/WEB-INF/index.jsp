<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<%@include file="/WEB-INF/head.jspf"%>
<body class="page-discover">
  <c:set var="currentPage" value="discover"/>
  <%@include file="/WEB-INF/navigation.jspf"%>
  <main class="wrap">
    <c:choose>
      <c:when test="${searched}">
        <%@include file="/WEB-INF/searchForm.jspf"%>
        <c:choose>
          <c:when test="${searchFailed}">
            <h1>Search failed.</h1>
            <p>We couldn't reach OMDb. Try your search again.</p>
            <form class="retry-form" action="index.html" method="get">
              <input type="hidden" name="q" value="<c:out value="${query}"/>">
              <button>Try again</button>
            </form>
          </c:when>
          <c:when test="${not empty searchMessage}">
            <h1><c:out value="${searchMessage}"/></h1>
          </c:when>
          <c:otherwise>
            <h1>Results for “<c:out value="${query}"/>”</h1>
            <div class="results">
              <c:forEach var="movie" items="${movies}">
                <%@include file="/WEB-INF/movieCard.jspf"%>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>
      </c:when>
      <c:otherwise>
        <section class="hero">
          <h1>Find your<br>next movie<span>.</span></h1>
          <%@include file="/WEB-INF/searchForm.jspf"%>
        </section>
        <c:if test="${not empty featuredMovies}">
          <h2>Featured movies</h2>
          <div class="featured">
            <c:forEach var="movie" items="${featuredMovies}">
              <%@include file="/WEB-INF/movieCard.jspf"%>
            </c:forEach>
          </div>
        </c:if>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>
