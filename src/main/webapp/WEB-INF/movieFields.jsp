<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%-- every form on the movie page sends these so the change comes back to the same movie --%>
<input type="hidden" name="page" value="movie">
<input type="hidden" name="imdbId" value="<c:out value="${movie.imdbID}"/>">
<input type="hidden" name="q" value="<c:out value="${query}"/>">
<input type="hidden" name="from" value="<c:out value="${from}"/>">
<input type="hidden" name="view" value="<c:out value="${view}"/>">
