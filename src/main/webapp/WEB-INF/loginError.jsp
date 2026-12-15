<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Movie Hunter</title>
  <link rel="stylesheet" href="style.css">
</head>
<body>
  <header class="wrap">
    <a class="brand" href="index.html">Movie Hunter</a>
    <nav aria-label="Main navigation">
      <a href="index.html">Discover</a>
      <a href="watchlist">Watchlist</a>
    </nav>
  </header>
  <main class="wrap">
    <%-- LogIn and Auth forward here w an errorMessage when something goes wrong --%>
    <h1>Something went wrong logging in</h1>
    <p><c:out value="${errorMessage}"/></p>
    <p><a href="logIn">Try logging in again</a></p>
  </main>
</body>
</html>
