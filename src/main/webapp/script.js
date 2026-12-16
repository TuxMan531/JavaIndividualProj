const searchStatus = document.querySelector('.search-status');
// show when a search or save is running and keep a second click from sending it again
for (const form of document.querySelectorAll('.search-form, .save-form')) {
    form.addEventListener('submit', function () {
        const button = form.querySelector('button');
        button.disabled = true;
        if (form.classList.contains('save-form')) {
            button.querySelector('span').textContent = 'Saving…';
        } else {
            searchStatus.textContent = 'Searching…';
        }
    });
}

// the watched box saves as soon as it changes, so the update button is only for when this file didn't load
for (const form of document.querySelectorAll('.watched-form')) {
    const checkbox = form.querySelector('input[type="checkbox"]');
    form.querySelector('button').remove();
    checkbox.addEventListener('change', function () {
        form.submit();
    });
}

// some poster links from omdb are dead, show the same text poster.jspf uses in place of a broken image
function showMissingPoster(image) {
    image.parentElement.textContent = 'No poster';
}

for (const image of document.querySelectorAll('.movie-poster img')) {
    if (image.complete && image.naturalWidth === 0) {
        showMissingPoster(image); // it already failed before this file ran
    } else {
        image.addEventListener('error', function () {
            showMissingPoster(image);
        });
    }
}

// the back button can bring back a list from before a change or a sign out
window.addEventListener('pageshow', function (event) {
    if (event.persisted) {
        window.location.reload();
    }
});

// list view shows the plots without having to open each movie
const views = document.querySelector('.views');
const featured = document.querySelector('.featured');
const rows = document.querySelectorAll('.shelf-row');
if (views) {
    const gridButton = views.querySelector('button:first-child');
    const listButton = views.querySelector('button:last-child');

    function showList(useList) {
        featured.classList.toggle('list', useList);
        gridButton.setAttribute('aria-pressed', !useList);
        listButton.setAttribute('aria-pressed', useList);
        for (const row of rows) {
            // a list doesn't scroll sideways, so tab can skip the row and go to its movies
            if (useList) {
                row.removeAttribute('tabindex');
            } else {
                row.setAttribute('tabindex', '0');
            }
        }
    }

    gridButton.addEventListener('click', function () {
        showList(false);
        sessionStorage.removeItem('movieListView');
    });
    listButton.addEventListener('click', function () {
        showList(true);
        sessionStorage.setItem('movieListView', 'list');
    });
    views.hidden = false;
    if (sessionStorage.getItem('movieListView') === 'list') {
        showList(true);
    }
}

// how far it is from one poster in a row to the next
function posterStep(row) {
    const posters = row.querySelectorAll('.movie');
    if (posters.length < 2) {
        return row.clientWidth;
    }
    return posters[1].offsetLeft - posters[0].offsetLeft;
}

// the rows on discover scroll with the arrow buttons and the arrow keys, style.css stops them on a poster
// and only animates the move for people who didn't ask for reduced motion
rows.forEach(function (row, index) {
    const buttons = row.parentElement.querySelector('.shelf-buttons');
    const previousButton = buttons.querySelector('button:first-child');
    const nextButton = buttons.querySelector('button:last-child');

    // an arrow fades when there is nothing more that way, it isn't disabled so it keeps the keyboard focus
    function fadeButtons() {
        previousButton.setAttribute('aria-disabled', row.scrollLeft < 1);
        nextButton.setAttribute('aria-disabled', row.scrollLeft + row.clientWidth > row.scrollWidth - 2);
    }

    // the buttons move by as many posters as fit on the screen
    function showMore(direction) {
        const step = posterStep(row);
        const posters = Math.max(1, Math.round(row.clientWidth / step));
        row.scrollBy({ left: direction * posters * step });
    }

    previousButton.addEventListener('click', function () {
        showMore(-1);
    });
    nextButton.addEventListener('click', function () {
        showMore(1);
    });
    row.addEventListener('keydown', function (event) {
        if (featured.classList.contains('list')) {
            return;
        }
        // one poster for each press, from the row or from any link or button in it
        if (event.key === 'ArrowRight') {
            event.preventDefault();
            row.scrollBy({ left: posterStep(row) });
        } else if (event.key === 'ArrowLeft') {
            event.preventDefault();
            row.scrollBy({ left: -posterStep(row) });
        }
    });
    row.addEventListener('scroll', fadeButtons);
    window.addEventListener('resize', fadeButtons);
    fadeButtons();
    buttons.hidden = false;

    // saving a movie or marking it watched reloads the page, remember where this row and the page were
    row.addEventListener('submit', function () {
        const position = { row: index, left: row.scrollLeft, top: window.scrollY };
        sessionStorage.setItem('rowPosition', JSON.stringify(position));
    });
});

// puts the page and the row back where they were before a save, with the movie that was clicked still showing
function restorePosition() {
    const position = JSON.parse(sessionStorage.getItem('rowPosition'));
    const card = document.getElementById(location.hash.substring(1));
    // no card in the address means the change didn't go through, stay at the top where the message is
    if (!position || !card || !rows[position.row]) {
        return;
    }
    rows[position.row].scrollTo({ left: position.left, behavior: 'instant' });
    window.scrollTo({ top: position.top, behavior: 'instant' });
    card.scrollIntoView({ block: 'nearest', inline: 'nearest', behavior: 'instant' });
}

if (rows.length > 0) {
    restorePosition();
    window.addEventListener('load', function () {
        // the browser jumps to the card in the address while the page loads, so go back once more after that
        setTimeout(function () {
            restorePosition();
            sessionStorage.removeItem('rowPosition');
        }, 0);
    });
}
