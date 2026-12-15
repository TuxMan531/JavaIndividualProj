<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%> <%-- or else the dot between the year and the name shows up as weird characters --%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<%@include file="/WEB-INF/head.jspf"%>
<body>
  <header class="wrap">
    <%@include file="/WEB-INF/navigation.jspf"%>
    <form action="logOut" method="post"><button>Log out</button></form>
  </header>
  <main class="wrap">
    <h1>Watchlist</h1>
    <p>Signed in as account ${user.id} · <c:out value="${user.username}"/></p>
    <p>${entries.size()} saved movies</p>
    <c:if test="${empty entries}">
      <p>Your watchlist is empty. <a href="index.html">Browse movies</a></p>
    </c:if>
    <div class="cards">
      <c:forEach var="entry" items="${entries}">
        <article>
          <div class="poster" aria-hidden="true">Example</div>
          <div class="body">
            <h3><c:out value="${entry.movie.title}"/></h3>
            <p>${entry.movie.releaseYear}</p>
            <p>${entry.watched ? 'Watched' : 'Not watched yet'}</p>
          </div>
        </article>
      </c:forEach>
    </div>
  </main>
</body>
</html>
