# Test Plan — Interview Project (Android)

## App under test

- `com.zipo.interviewproject` 1.0 (debug APK), minSdk 21 / targetSdk 32. Tested on an Android emulator, API 34, Google APIs image.
- Flow: **Splash** (~3 s) → **Main screen** (list "Earth 1" … "Earth 11", each row has a DOWNLOAD button) → **Paywall** dialog "Premium".
- The paywall in this build is a test stub: billing is disabled. *Subscribe*, *Purchase* and *Restore purchases* show a "(no-op)" toast and close the dialog; *Not now* closes it. A Google Play sign-in does not change what the app shows. What to check with real billing is listed in the README.
- Image download code exists in the APK but is not reachable from the UI in this build, so it is out of scope.

## 1. What must the app get right?

1. **Start and stay alive.** No crash or ANR on launch or on any user action. A crash is the worst outcome: the user sees nothing and may uninstall.
2. **Get from splash to the main screen fast.** Target: ≤ 10 s on a local emulator.
3. **Open the paywall from every item**, including items reached by scrolling. The paywall is the revenue path.
4. **Let the user leave the paywall** at any time and return to a working main screen. A trapped user is a lost user.
5. **Keep the paywall state consistent** through normal life events: background/foreground, rotation, fast repeated taps.

## 2. What could break, and what is the impact?

P1 = blocks the user or revenue · P2 = hurts UX or conversion · P3 = cosmetic

| # | Risk | Impact | Priority | Coverage |
|---|------|--------|----------|----------|
| R1 | Crash / ANR on launch or in any flow | App unusable, store rating drops | P1 | Auto: health check after every test |
| R2 | Splash hangs, main screen never appears | Same as a crash for the user | P1 | Auto: launch test with a time budget |
| R3 | Paywall does not open from an item (first, or last after scrolling) | Lost revenue | P1 | Auto: first + last item |
| R4 | Paywall cannot be closed, or closes to a broken screen | User trapped, bad reviews | P1 | Auto: "Not now" |
| R5 | A paywall button does something unexpected (crash, download, stays open) | Broken purchase flow; in a real build — wrong charges | P1 | Auto: each button |
| R6 | Paywall lost after background → foreground | Lost conversion | P2 | Auto |
| R7 | Paywall lost on rotation | Lost conversion, leaked window | P2 | Auto, known-bugs suite (BUG-2) |
| R8 | Fast double tap opens two paywalls | Confusing UX; in a real build — double purchase flow / analytics events | P2 | Manual (BUG-1): an Appium double tap hits this race only on a slow device |
| R9 | Broken layout on some rows or screen sizes | Looks unpolished | P3 | Manual (BUG-3) |
| R10 | Real billing: prices not loaded, purchase sheet does not open | Lost revenue | P1 in a release build | Manual, signed-in device (out of scope for this stub) |

R7, R8 and R9 were found during exploratory testing before automation; details are in `BUGS.md`.

## 3. What is automated, and what is left for manual testing?

**Automated** (Appium with Kotlin: Selenide + TestNG, locally and in CI):
- Launch: splash → main screen within the time budget.
- Main list: first item is shown, scrolling reaches the last item.
- Paywall: opens from the first and the last item; content (title, message, 4 buttons); *Not now*; each of *Subscribe / Purchase / Restore*; background → foreground.
- Known bugs as a separate suite, expected to fail until fixed: rotation (BUG-2). The double-tap race (BUG-1) is checked by hand: see BUGS.md.
- After every test: crash / ANR check. On failure: screenshot + logcat of that test.

*Why:* these are the P1/P2 risks, they are deterministic and cheap to check through the UI, and they must not regress on any build.

**Manual / exploratory:**
- Visual layout and alignment on different screen sizes and font scales. *Needs human eyes; screenshot-diff tooling is not worth it for 3 screens.*
- Real Google Play billing on a signed-in device: prices, currency, purchase sheet, cancel, restore, pending purchase. *Needs a real account and a billing-enabled build.*
- Accessibility: TalkBack labels, touch target size, large fonts.
- Poor network / offline, low memory, process death. *Matters once the download feature is reachable.*
- Other locales and RTL.

*Why:* these need human judgement or real accounts, or give little value per hour of automation at this scope.

## 4. How will I know there is enough coverage?

- Every P1 and P2 risk in the table has an automated test or a written reason why it is manual.
- Every way out of the paywall (4 buttons) is checked at least once.
- The main suite is green 3 runs in a row locally and green in CI: no flaky tests, no fixed sleeps.
- Every bug found has a report in `BUGS.md` and, where it can be automated, a test that reproduces it.
- A new risk found during testing goes into the table first, then gets covered.
