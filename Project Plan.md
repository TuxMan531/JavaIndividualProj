# Movie Hunter project plan

Updated December 16, 2026. Final project due December 16 at 9 p.m. Central.

## Checkpoints

These were the dates I originally planned on getting everything done by

### Nov 16–17 · Design

- [x] Put the problem statement and the technologies I used in the README
- [x] Write the user stories and make the wireframes for search, sign in and the watchlist
- [x] Fix the user stories and wireframes after the checkpoint 1 feedback and reply on the issue

### Nov 17 · Database

- [x] Make the user, movie and watchlist_entry tables in MySQL
- [x] Make it so two people can save the same movie but I can't save it twice on my own account
- [x] Set up Log4j and test adding, finding, updating and deleting entries with Hibernate
- [x] Use the data from `cleandb.sql` to set up the find tests
- [x] Add the ERD and a screenshot of the DAO tests passing together and reply on checkpoint 2

### Nov 18 · First deployment

- [x] Deploy Movie Hunter to AWS Elastic Beanstalk
- [x] Connect Cognito accounts to MySQL and show the user's watchlist on a JSP
- [x] Add the deployment URL to the class project list
- [ ] Reply on checkpoint 3 with the deployment URL once the time log is updated

## Nov 19–25 · Search and movie details

### 1. Search by title

- [x] Search OMDb by title and show the results with posters
- [x] Let me edit the search if nothing comes up or try again if OMDb is down
- [x] Handle movies that don't have a poster
- [x] Add movie rows to Discover and let me switch between grid and list view

### 2. Tell two releases apart

- [x] Show the title and year so I can tell which Dune is which
- [x] Open the movie by IMDb ID and show the cast, director, plot and rating
- [x] Check that both the 1984 and 2021 versions come up and open the right movie

## Nov 26–Dec 9 · Accounts and watchlists

### 3. Create an account

- [x] Use Cognito for sign up and account confirmation
- [x] Add the user to my database the first time they sign in and start them off with an empty watchlist

### 4. Sign in

- [x] Send me to Cognito if I try to open my watchlist without signing in
- [x] Get the same user back when I sign in again
- [x] Try signing in on AWS and test a failed login locally

### 5. Reset my password

- [x] Use the forgot password option on the Cognito sign in page
- [x] Check that it opens the reset form from Movie Hunter on AWS

### 6. Save a movie

- [x] Let me save a movie from Discover, the search results or the movie page
- [x] Make sure saving one Dune doesn't save the other one and clicking save twice only adds it once

### 7. View my private watchlist

- [x] Split the watchlist into Saved and Watched
- [x] Make sure users can only see and edit their own watchlist
- [x] Get the movies with the watchlist entries in one query. With 20 movies this went from 23 database reads to 1 locally

### 8. Mark a movie as watched

- [x] Let me mark a movie watched from a card, the movie page or my watchlist
- [x] Move it back to Saved if I uncheck it and show the change in another session

### 9. Remove a movie

- [x] Let me remove a movie from either list
- [x] Make sure removing it from my list doesn't take it off someone else's

### 10. Sign out

- [x] Sign out of Movie Hunter and Cognito and go back to Discover
- [x] Require a login to open the watchlist when signed out

## Dec 10–16 · Final build

- [x] Use JSTL imports for the parts of the JSPs I reuse
- [x] Cache up to 50 movies a day so opening the same movie again saves a call to OMDb
- [x] Test repeat views, the daily reset and which movie gets removed when the cache fills up
- [x] Explain how the cache works in the README
- [x] Run all 144 tests and build the WAR
- [x] Generate the HTML JavaDoc and add it and the AWS link to the README
- [x] Deploy the JSTL and watchlist changes to AWS and check Discover, search and both Dune pages

## Final checks on AWS

- [x] Try signing up with a new account, enter the confirmation code and check that the list starts empty
- [x] Save Dune (1984), check that Dune (2021) still has a save button and make sure a second account can't see or edit the first account's list
- [x] Mark it watched, sign out and try opening the watchlist again. Sign back in and check that it's still in Watched
- [x] Finish a password reset with a code and check that my movies are still there
- [x] Remove the movie, refresh and sign back in to make sure it stays off my list
- [x] Run through the app on desktop and my phone

## Review and submission

- [ ] Confirm caching counts for the independent technology requirement
- [ ] Finish the weekly reflections and add my time since checkpoint 2
- [ ] Check the design and code reviews with two classmates and the instructor and match the feedback to the fixes
- [ ] Record the demo showing both Dune movies, saving one, signing back in, separate accounts and the cache
- [ ] Add the video to the README, push the reviewed changes and check that the app, JavaDoc and video all open from GitHub
- [ ] Finish the presentation and submit the project
