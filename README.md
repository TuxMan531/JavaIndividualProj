# Movie Hunter

## Problem statement

A friend tells me to watch Dune. A week later, I remember the title but can't remember if they meant the 1984 movie or the 2021 one.
I want to compare the two without opening a bunch of tabs just to find the year, movie poster and plot.

My goal with Movie Hunter is to put those details together in the search results so I can save the right movie while I'm looking at it.

When I sign back in, I want to see the exact version I picked, mark it as watched or take it off my list. Someone else can save the same movie and keep their own list. The idea is like IMDB but IMDB looks old and is slow to use.

## Technologies

| Part of the app | What I'm using |
| --- | --- | 
| Web app | Java 11, servlets, JSP, JSTL, HTML and CSS |
| Movie search | OMDb API, Jersey client and Jackson |
| Accounts | Cognito |
| Watchlists | MySQL, Hibernate and JPA |
| Build, tests and logging | Maven, JUnit 5 and Log4j |
| Hosting | Tomcat on aws Elastic Beanstalk and MySQL on Amazon RDS |
