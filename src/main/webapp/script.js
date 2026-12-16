const searchStatus = document.querySelector('.search-status');
// show when a search or save is running and keep a second click from sending it again
for (const form of document.querySelectorAll('.search-form, .retry-form, .save-form')) {
    form.addEventListener('submit', function () {
        const button = form.querySelector('button');
        button.disabled = true;
        if (form.classList.contains('save-form')) {
            button.textContent = 'Saving…';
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
