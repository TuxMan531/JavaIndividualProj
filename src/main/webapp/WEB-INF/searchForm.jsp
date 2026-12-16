<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<form id="movie-search" class="search-form" action="index.html" method="get" role="search">
  <label class="visually-hidden" for="title">Movie title</label>
  <input id="title" type="search" name="q" value="<c:out value="${query}"/>"
         placeholder="Search movies" maxlength="100" pattern=".*\S.*" required>
  <button>Search</button>
</form>
<p class="search-status" role="status"></p>
