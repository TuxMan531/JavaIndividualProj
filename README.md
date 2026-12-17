# Movie Hunter

[Try Movie Hunter](https://movie-hunter-env.eba-37bky3q9.us-east-2.elasticbeanstalk.com/) · [JavaDoc](https://tuxman531.github.io/JavaIndividualProj/javadoc/)

Movie Hunter Walkthrough here: https://youtu.be/Q5BzJOTdSQg?si=kGln2JTi9ojtoiLo

To browse the JavaDoc locally, open `docs/javadoc/index.html` in a browser.

## Problem statement

A friend tells me to watch Dune. A week later, I remember the title but can't remember if they meant the 1984 movie or the 2021 one.
I want to compare the two without opening a bunch of tabs just to find the year, movie poster and plot.

My goal with Movie Hunter is to put those details together in the search results so I can save the right movie while I'm looking at it.

When I sign back in, I want to see the exact version I picked, mark it as watched or take it off my list. Someone else can save the same movie and keep their own list. The idea is like IMDB but IMDB looks old and is slow to use.

## Features

- I can search by title and compare the year, poster and plot when available
- I can browse Featured, Hot movies, Animation, Action and Sci-fi in a grid or a list
- Opening a movie shows more details from OMDb like the cast, director, runtime and IMDb rating
- I sign in through Cognito and my watchlist stays with my account
- Checking Watched moves a movie out of Saved. Unchecking it moves it back. I can remove a movie from either list.

## Technologies

| Part of the app | What I'm using |
| --- | --- |
| Web app | Java 11, servlets, JSP, JSTL, HTML and CSS |
| Movie search | OMDb API, Jersey client and Jackson |
| Accounts | Cognito |
| Watchlists | MySQL, Hibernate and JPA |
| Build, tests and logging | Maven, JUnit 5 and Log4j |
| Hosting | Tomcat on AWS Elastic Beanstalk and MySQL on Amazon RDS |

## Independent research on in-memory caching

If I open Dune (2021) and someone else opens it a minute later, there's no reason to ask OMDb for the same details twice. I used the [cache-aside pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/cache-aside) for the movie pages.

[ViewMovie](src/main/java/edu/matc/controller/ViewMovie.java) checks [MovieCache](src/main/java/edu/matc/controller/MovieCache.java) by IMDb ID first. If the movie is missing, it gets the details from OMDb and puts them in the cache. Using the ID keeps Dune (1984) and Dune (2021) separate.

I limited the cache to 50 movies. When it fills up, the movie with the fewest different viewers gets removed first. If two movies are tied, I remove the one that went the longest without being used. Refreshing the page doesn't add another viewer. I count each account or guest session once per cached movie, up to 1,000. [Saving a movie](src/main/java/edu/matc/controller/SaveMovie.java) can reuse the details without adding a view.

The cache clears on the first request that uses it each day and when the app restarts. That means a rating can be out of date for the rest of the day. Saved and Watched stay in MySQL, so clearing the cache doesn't affect anyone's watchlist.

[MovieCacheTest](src/test/java/edu/matc/controller/MovieCacheTest.java) has 12 tests covering lookups, repeat viewers, the daily reset and which movie gets removed when the cache fills up.
