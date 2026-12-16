<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<c:import url="/WEB-INF/head.jsp"/>
<body>
  <c:import url="/WEB-INF/navigation.jsp"/>
  <main class="wrap">
    <h1>Couldn't sign in</h1>
    <p><c:out value="${errorMessage}"/></p>
    <a class="button retry" href="logIn">Try again</a>
  </main>
</body>
</html>
