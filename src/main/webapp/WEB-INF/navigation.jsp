<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<header>
  <div class="wrap">
    <a class="brand" href="index.html">
      <img src="images/mark.png" width="32" height="32" alt="">
      Movie Hunter
    </a>
    <nav aria-label="Main navigation">
      <a href="index.html" ${currentPage == 'discover' ? 'aria-current="page"' : ''}>Discover</a>
      <a href="watchlist" ${currentPage == 'watchlist' ? 'aria-current="page"' : ''}>Watchlist</a>
    </nav>
    <c:choose>
      <c:when test="${not empty sessionScope.user}">
        <form action="logOut" method="post">
          <c:import url="/WEB-INF/formToken.jsp"/>
          <button>Sign out</button>
        </form>
      </c:when>
      <c:otherwise>
        <a class="button" href="logIn">Sign in</a>
      </c:otherwise>
    </c:choose>
  </div>
</header>
<c:if test="${not empty sessionScope.notice}">
  <div class="wrap">
    <p class="notice" role="alert"><c:out value="${sessionScope.notice}"/></p>
  </div>
  <c:remove var="notice" scope="session"/>
</c:if>
