# Movie Hunter wireframes
## Search and save

![Search results for Dune with the 1984 release saved and the 2021 release still available to save.](search.png)

1. **Search** - the discover button opens the search page. The text at the bottom shows three possible search messages.
only one of the messages at the bottom will appear at a time. The try again button keeps what's in the search bar

2. **Compare Movies** - each card shows the title and year even when the poster or plot is missing, if you're viewing it on a phone the cards stack
3. **Saving** - *Dune (1984)* changes just that card to the user's saved watchlist. a signed-out visitor must sign in before saving

## Account access

![Sign-in, registration, account confirmation and password reset steps in Cognito.](account.png)

1. **Create an account** - moves the user to the sign-up page and confirms the account with a code (default cognito feature)
2. **Sign in** - opening the watchlist while signed out takes the viewer to the cognito sign-in page. Signing in opens their watchlist. A failed sign-in lets them try again
3. **Reset a password** - you can select "forgot password", request a code, enter the code and a new password, then sign in

## Watchlist

![A watchlist with watched and unwatched movies, plus an empty list on a phone after the last movie is removed.](watchlist.png)

1. **View my list** - the watchlist shows only the signed-in user's movies. Discover and browse movies lead back to search
2. **Mark as watched** - checking "watched" saves that status for the entry, it stays checked after a refresh because it is tied to that user's account
3. **Remove** - remove takes the movie off this viewer's list. removing the last movie shows an empty list 
4. **Sign out** - sign out ends the session and returns to the discover page, opening watchlist again requires signing in still
