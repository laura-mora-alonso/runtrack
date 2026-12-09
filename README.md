# RunTrack

A mobile-first running journal inspired by my half-marathon preparation. Log distance and duration, calculate weighted average pace, review sessions and track the days remaining until 4 April 2027. The web prototype persists records in localStorage. Seed records are fictional and can be reset.

## Run locally
Start `python -m http.server 8000` and open http://localhost:8000. No external dependencies. Run `npm test` with Node.js 20+ for unit tests of validation, pace and countdown.

## Scope
This is a responsive browser application, not yet a native Android release. It does not collect GPS data or prescribe training. All data stays in the browser; there is no cloud synchronization.
