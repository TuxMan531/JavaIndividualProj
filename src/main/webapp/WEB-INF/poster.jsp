<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div class="movie-poster">
  <c:choose>
    <c:when test="${not empty poster}">
      <img src="<c:out value="${poster}"/>" alt="" loading="lazy">
    </c:when>
    <c:otherwise>No poster</c:otherwise>
  </c:choose>
</div>
