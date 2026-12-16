<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:choose>
    <c:when test="${currentPage == 'watchlist'}">Watchlist</c:when>
    <c:when test="${searched}"><c:out value="${query}"/></c:when>
    <c:when test="${currentPage == 'discover'}">Discover</c:when>
    <c:when test="${currentPage == 'movie' and not empty movie}"><c:out value="${movie.title}"/></c:when>
    <c:when test="${currentPage == 'movie'}">Movie</c:when>
    <c:otherwise>Sign in</c:otherwise>
  </c:choose> &middot; Movie Hunter</title>
  <link rel="icon" href="images/mark.png">
  <link rel="stylesheet" href="style.css">
  <script src="script.js" defer></script>
</head>
