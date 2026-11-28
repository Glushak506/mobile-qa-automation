# Test Plan — Interview Project (Android)

<!--
  SKELETON. Replace every "hint" comment block with your own words, then delete the hints.
  Keep it short: the whole plan should fit on 1–2 screens.
-->

## App under test

<!-- hint: 3–4 lines of facts you saw while exploring.
  - APK com.zipo.interviewproject 1.0 (debug), minSdk 21, targetSdk 32; tested on emulator API 34 (google_apis).
  - Splash (~3 s) -> Main: list "Earth 1".."Earth 11", each row has a DOWNLOAD button.
  - DOWNLOAD opens a TEST paywall dialog ("Premium"): Subscribe / Purchase / Restore purchases show a "(no-op)" toast and close;
    "Not now" closes. Billing is disabled in this build, so Google Play sign-in does not change what the app shows.
  - The image download feature exists in the code but is not reachable from the UI in this build.
-->

## 1. What must the app get right?

<!-- hint: 3–5 bullets, most important first. Think as the business:
  starts without crashing; gets from splash to the list quickly; the paywall (= revenue) opens from every item;
  the user can always leave the paywall; the app survives normal life (background, rotation).
-->

## 2. What could break, and what is the impact?

<!-- hint: a table. One row per risk. Priority P1 = blocks users or revenue, P2 = hurts UX, P3 = cosmetic.

| Risk | Impact if it happens | Priority |
|------|----------------------|----------|
| crash / ANR on launch | ... | P1 |
| splash hangs, main screen never appears | ... | |
| paywall does not open from an item (first / last / after scroll) | ... | |
| paywall cannot be closed | ... | |
| two paywalls on a fast double tap | ... | |
| paywall lost on rotation / after background | ... | |
| paywall buttons do something unexpected (start a download, crash) | ... | |
| layout broken on some rows / screen sizes | ... | |
-->

## 3. What will be automated, and what is left for manual / exploratory testing? Why?

<!-- hint: two short lists + one line of "why" each.
  Automate: repeatable, critical, stable to check through the UI (launch, list, paywall open/close, each paywall button,
  background/foreground, known bugs as a separate suite).
  Manual: visual layout (alignment), real Google Play billing on a signed-in device, accessibility (TalkBack, font scale),
  other locales, poor network, many device sizes. Explain why (needs human eyes / real account / low value per hour of automation).
-->

## 4. How will I know there is enough coverage?

<!-- hint: concrete exit criteria, e.g.
  - every P1/P2 risk has an automated test or a written reason why it is manual;
  - every paywall button is checked at least once;
  - the suite is green N times in a row locally and in CI (no flaky tests);
  - known bugs are reproduced by tests and listed in BUGS.md.
-->
