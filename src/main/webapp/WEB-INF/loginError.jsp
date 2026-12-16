<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<%@include file="/WEB-INF/head.jspf"%>
<body class="page-login-error">
  <%@include file="/WEB-INF/navigation.jspf"%>
  <main class="wrap">
    <%-- LogIn and Auth forward here w an errorMessage when something goes wrong --%>
    <h1>Something went wrong logging in</h1>
    <p><c:out value="${errorMessage}"/></p>
    <p><a class="button" href="logIn">Try again</a></p>
  </main>
</body>
</html>
