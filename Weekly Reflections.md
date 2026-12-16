# Weekly reflections

## Week of November 16, 2026

This week I narrowed Movie Hunter down to a simple flow for the design mockup, i want to be able to search for a movie, see the year with a short description and save it from one card
 i wrote five user stories and broke the work into checkpoints making the HTML and CSS mockup helped me decide what should belong on each card and I used placeholder posters so I could focus on how someone gets from the home page to their watchlist but they looked warped and odd and i don't think it mattered all that much for the design mockup

I estimate I spent about 4.5 hours on Movie Hunter.


## Checkpoint 2, database and dao

What I got done:
The database for Movie Hunter is made and good, it has a user, and watchlist_entry table with a few sample movies in it
I also made the three entities and a generic dao based on the one from the week 5 video it can insert, get, update and delete 
I wrote 13 tests for it using watchlist entries and they pass, and Log4J is set up so there's no printlns anywhere (almost forgot this) I also put my design mockup in the webapp folder and got it running on Tomcat just so there's something to look at

What challenged me:
The relationships took me the longest, a watchlist entry belongs to one user and one movie, I think we did something similar in adv java but i don't remember it too well
and the same user shouldn't be able to save the same movie twice but two different users should be able to save the same one

What problems I solved and what I used to solve them:
For the duplicate saves I put a unique key on the user and movie together in the table and tested that it gets rejected
I also used the Database class from the demos to reset the test data this time like the week 4 feedback said 
Tomcat wasn't installed on my mac so I installed Tomcat 9 to run the project. I used the week 5 generic dao video and my week 4 and 5 exercises, i got a different macbook recently so some small config things like this everywhere
but i did make a backup so i didn't have to like set everything up again

What's next:
Checkpoint 3, cognito sign in, a jsp that shows the watchlist from the database, and getting it deployed on aws

I spent about 3.5 to 4.5 hours on Movie Hunter, including the time I got distracted.

## November 18, 2026 · First deployment and Week 8

I got the watchlist on AWS to show the movies I had in my database. At this point I could open the page and see the sample movies but it wasn't actually my watchlist yet. I still had to connect the person logging in to a user in my database.

For Week 8 I used Jersey to call OMDb and Jackson to turn the JSON into Java objects. The part that threw me off was how the search results came back. I was looking at the fields for one movie when the response was a whole list of movies with some other stuff outside of it. Looking at the raw JSON helped. I ended up making a class for the response and another one for each movie in it.

I used Dune for the test since the entire reason I wanted to make this was to tell two movies with the same name apart. I checked that I got both the 1984 and 2021 versions back.

- About 3 hours on the watchlist page, AWS and the OMDb search after the database work above
- About 3 hours separately on the Week 7 Cognito exercise, testing the login and getting the screenshots

## Week of December 7, 2026

On Sunday I went back through the project, did some general fixes and maintenance and checked what I still needed to submit. I had the Week 8 tests written but still needed to run them again and get the screenshot. I decided to finish that first and then use the login from Week 7 for checkpoint 3.

I estimate I spent about 4.5 hours on Movie Hunter.

## Week of December 14, 2026

### December 14 · Week 8 and checkpoint 3

I ran the OMDb tests, took the screenshot and submitted Week 8. Then I got Cognito working with Movie Hunter on AWS. Getting HTTPS working for the callback took longer than I thought it would.

The part I had to figure out was how to tell if someone was signing in for the first time. I used the `sub` Cognito gives each account to look for the user in MySQL. If I find them I use that row, otherwise I add them. When I finally signed in it said I had no movies on my watchlist, which made sense since at that point I hadn't even added a way to save a movie yet.

### December 15 · Week 9 and checkpoint fixes

Week 9 was interesting because I was doing the other side of what I did in Week 8. This time I was the one returning JSON. I used the Hello World example from class to figure out where the application path ended and the service path started. I put `/api` on the application and `/movies` on the service so I could go to `/api/movies` in my browser and see the movies from my database.

I went through the issue comments and redid my wireframes in Figma. I also split up some of the user stories. I originally had removing a movie mentioned in another story even though it's something a user would open the app specifically to do.

One thing I missed in my DAO tests was that I was doing database lookups just to put together what I expected another lookup to return. I already knew which user and movie went with each entry because I put them in `cleandb.sql`. I changed the find tests to check against those values and ran the DAO tests together for the screenshot. I also updated the ERD, moved the database credentials out of the Hibernate config and stopped setting up the OMDb client on every search.

### December 15–16 · Getting the whole app working

I connected the search to the actual site and added the buttons to save, mark watched and remove movies. Once I started using it I realized it didn't make much sense to have everything in one list. If I'm looking for something to watch I don't want to go through all the movies I've already seen. I split it into Saved and Watched and made it so I can move a movie back if I hit the wrong button.

I added the movie rows on Discover and a details page so I could click a poster and see the cast, director and plot. I also went back through the CSS and tried the grid and list views on my phone and desktop.

For my independent research I looked into caching. If I open Dune and someone else opens the same one a minute later there's really no reason to ask OMDb for the same information twice. I read Microsoft's explanation of the cache-aside pattern and used the IMDb ID to keep up to 50 movies in memory. I count different viewers so I can't just refresh a movie 20 times and make it popular. The cache resets daily. The actual watchlists stay in MySQL.

I also went back through the JSPs and changed the repeated parts to use JSTL imports. The biggest surprise was how many times I was going back to the database just to load one page. With 20 movies on the watchlist it took 23 reads locally. Getting the movies with the entries in the same query and keeping the signed-in user in the session got it down to one.

All 144 tests passed. I redeployed to AWS, checked that my movies were still there after signing back in and made sure a second account couldn't see or edit my list. I updated the project plan, replied on checkpoints 2 and 3 and published the JavaDoc on GitHub Pages. The README link now opens the actual documentation.

### Time log for December 14–16

| Day | What I worked on | Estimated time |
| --- | --- | ---: |
| Dec 14 | Week 8 tests and submission, Cognito, HTTPS, deployment and login testing | 5 hours |
| Dec 15 | Week 9 service, browser test and reflection | 2 hours |
| Dec 15 | Week 8 feedback, config and OMDb changes | 2.25 hours |
| Dec 15 | Checkpoint 1 wireframes, user stories, README and review | 5 hours |
| Dec 15 | Checkpoint 2 tests, screenshot and ERD | 2 hours |
| Dec 15 | Connecting search to the site and working on watchlist buttons | 2.25 hours |
| Dec 16 | UI, movie details, caching, Saved and Watched, testing and query fixes | 4.75 hours |
| Dec 16 | Final deployment, project plan, issue replies, JavaDoc and time log | 2.25 hours |
| **Total** | | **25.5 hours** |

### Time so far

I used my commits, test runs and issue replies to estimate my hours after checkpoint 2. I left out the longer breaks and counted the Week 8 and 9 work once since I did both in Movie Hunter. I added an hour and a half to each of the 13 individual estimates before totaling them.

| Work | Estimated time |
| --- | ---: |
| Original design and checkpoint 2 | 8–9 hours |
| Nov 18, first deployment and OMDb | 3 hours |
| Dec 13, overview, general fixes and maintenance | 4.5 hours |
| Dec 14–16 | 25.5 hours |
| **Movie Hunter** | **41–42 hours** |
| Week 7 Cognito exercise, separate from Movie Hunter | 3 hours |
| **Total including Week 7** | **44–45 hours** |

### What's next

I want to show both Dune movies in the demo, save one and sign back in so it's obvious which one I saved. I also need to go over the review feedback, finish the presentation and add the video to the README.
