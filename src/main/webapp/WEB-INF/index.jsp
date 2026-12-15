<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<!doctype html>
<html lang="en">
<%@include file="/WEB-INF/head.jspf"%>
<body>
  <header class="wrap">
    <%@include file="/WEB-INF/navigation.jspf"%>
    <div class="search" role="search">
      <input type="search" value="Dune" readonly aria-label="Example search for Dune">
      <a href="#results">Search</a> </div>
  </header>
  <main class="wrap">
    <h1 id="discover">Popular movies now</h1>
    <h1 id="results">Search results for “Dune”</h1>
    <p class="demo-note">Sample movies for this design. Try the Dune search.</p>
    <div class="cards">
      <article class="featured">
        <div class="poster" aria-hidden="true">Example</div>
        <div class="body">
          <h3>Interstellar</h3>
        <p>2014 · Sci-Fi · <a href="https://www.imdb.com/title/tt0816692/ratings/">IMDb 8.7/10</a></p>
          <p>A pilot leaves his family on a failing Earth to search for a new home beyond a wormhole.</p>
        </div>
      </article>
      <article class="featured">
        <div class="poster" aria-hidden="true">Example</div>
        <div class="body">
          <h3>The Matrix</h3>
          <p>1999 · Sci-Fi · <a href="https://www.imdb.com/title/tt0133093/ratings/">IMDb 8.7/10</a></p>
          <p>A hacker follows a stranger out of the world he knows and learns who built it.</p>
        </div>
      </article>
      <article class="featured">
        <div class="poster" aria-hidden="true">Example</div>
        <div class="body">
          <h3>The Dark Knight</h3>
          <p>2008 · Crime · <a href="https://www.imdb.com/title/tt0468569/ratings/">IMDb 9.1/10</a></p>
          <p>Batman and Gotham’s new district attorney face a criminal who wants the city to turn on its heroes.</p>
        </div>
      </article>
      <article class="featured">
        <div class="poster" aria-hidden="true">Example</div>
        <div class="body">
          <h3>The Shawshank Redemption</h3>
          <p>1994 · Drama · <a href="https://www.imdb.com/title/tt0111161/ratings/">IMDb 9.3/10</a></p>
          <p>Inside Shawshank prison, a banker and a longtime inmate build a friendship that spans decades.</p>
        </div>
      </article>
      <article class="dune">
        <div class="poster" aria-hidden="true">Example</div>
        <div class="body">
          <h3>Dune</h3>
          <p>2021 · Sci-Fi · <a href="https://www.imdb.com/title/tt1160419/ratings/">IMDb 8.0/10</a></p>
          <p>Paul Atreides travels to Arrakis as rival houses compete for control of its spice.</p>
        </div>
      </article>
      <article class="dune">
        <div class="poster" aria-hidden="true">Example</div>
        <div class="body">
          <h3>Dune</h3>
          <p>1984 · Sci-Fi · <a href="https://www.imdb.com/title/tt0087182/ratings/">IMDb 6.2/10</a></p>
          <p>David Lynch’s adaptation follows a young heir into a struggle over a desert planet.</p>
        </div>
      </article>
    </div>
    <div class="browse">
      <section>
        <h2>Top movies in your region</h2>
        <div class="carousel" aria-label="Sample regional picks">
          <p id="pick-1"><a href="#pick-3" aria-label="Previous movie">←</a> Dune (2021) <a href="#pick-2" aria-label="Next movie">→</a></p>
          <p id="pick-2"><a href="#pick-1" aria-label="Previous movie">←</a> The Dark Knight (2008) <a href="#pick-3" aria-label="Next movie">→</a></p>
          <p id="pick-3"><a href="#pick-2" aria-label="Previous movie">←</a> The Matrix (1999) <a href="#pick-1" aria-label="Next movie">→</a></p>
        </div>
      </section>
      <section>
        <h2>Browse by genre</h2>
        <details><summary>Sci-Fi</summary><ul><li>Interstellar (2014)</li><li>The Matrix (1999)</li><li>Dune (1984)</li><li>Dune (2021)</li></ul></details>
        <details><summary>Crime</summary><p>The Dark Knight (2008)</p></details>
        <details><summary>Drama</summary><p>The Shawshank Redemption (1994)</p></details>
      </section>
    </div>
  </main>
</body>
</html>
