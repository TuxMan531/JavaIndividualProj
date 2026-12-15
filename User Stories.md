# Movie Hunter user stories
## 1. Search by title

As a viewer, I want to search by a movie's title so that I can find a movie even if the title, or part of the title, is all I remember.

I can see when a search is running and if nothing matches, I can edit my search, If the search fails, I can try again without retyping the title.

## 2. Tell two releases apart

As a viewer, I want to compare movies with the same title so that I can pick the version im looking for.

Each result shows the title and year, plus a poster and short description when available. I can tell *Dune (1984)* from *Dune (2021)* even if a poster is missing.

## 3. Create an account

As a new viewer, I want to create an account so that I have a watchlist of my own.

I can sign up through Cognito, confirm my account and return to the site.

## 4. Sign in

As a returning viewer, I want to sign in so that I can view the movies I saved.

If I open Watchlist while signed out, I get redirected to sign in first, If sign-in fails, I can try again.

## 5. Reset my password

As a viewer who forgot my password, I want to reset it so that I can get back into my account so I don't lose my watchlist.

I can request a code from the sign in page, enter it with a new password and sign in again.

## 6. Save a movie

As a signed in viewer, I want to save a movie from the results so that I don't have to look it up again.

The result shows when it's saved. Clicking twice only adds it once, and saving *Dune (1984)* only saves that movie and not the 2021 version example.

## 7. View my private watchlist

As a signed in viewer, I want to open my own watchlist so that I can see what I saved on my last visit.

Only I can see or change my entries when im signed in to my account.

## 8. Mark a movie as watched

As a signed in viewer, I want to mark a movie as watched so that I can tell which movies I still have left to watch and which ones I've watched already

The watched status stays the same when I refresh the page, and after signing out and back into my account.

## 9. Remove a movie

As a signed in viewer, I want to remove a movie from my watchlist so that I can take off movies I'm no longer interested in watching.

Removing it from my list, removes it from my list, and this persists across refreshes and if i were to sign out and back in.

## 10. Sign out

As a viewer on a shared computer, I want to sign out so that the next person can't open my watchlist, or view anything I've marked as watched.

After signing out I return to the home page, opening Watchlist again requires signing in.
