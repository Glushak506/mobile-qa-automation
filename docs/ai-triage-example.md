# AI triage — example output

Produced by Claude Code following `.claude/skills/triage-failure/SKILL.md` (the instructions behind `/triage-failure`)
on the evidence of a local `./gradlew test -Psuite=known-bugs` run, 28 Nov 2026.
Input per test: `build/failures/<Class.method>/{error.txt, screenshot.png, logcat.txt}`. Output: `ai-triage.md` in the same folder.
The test results were already final; the triage only explains them. (`doubleTapOpensOnePaywall` was later made a manual check: its reproduction is timing-dependent, see BUGS.md.)

---

# KnownBugsTests.doubleTapOpensOnePaywall
**Classification:** PRODUCT_BUG (confidence: high)
**Expected:** given the main list, when DOWNLOAD is double-tapped and "Not now" pressed once, then no paywall is left on screen
**Screen at failure:** the "Premium" paywall is still shown; the dim behind it is darker than for a single dialog, which points to two dialogs stacked
**Evidence:**
- error.txt: `Element should be hidden {AppiumBy.id: com.zipo.interviewproject:id/paywall_title}` / `Actual value: visible`
- logcat 16:45:54.009: `Displayed com.zipo.interviewproject/.MainActivity for user 0: +2s600ms` (normal start)
- logcat: no `FATAL EXCEPTION`, no `ANR in` for the app
**Root cause:** probable — every tap on DOWNLOAD shows a new paywall dialog and a second tap is not ignored while one is open; "Not now" closes only the top one.
**Next step:** same symptom as BUG-1 in BUGS.md — not a new issue; the fix to verify is "do not show the paywall if it is already shown" (or debounce the button).

---

# KnownBugsTests.paywallSurvivesRotation
**Classification:** PRODUCT_BUG (confidence: high)
**Expected:** given an open paywall, when the screen is rotated, then the paywall is still shown
**Screen at failure:** the main list in landscape; no paywall
**Evidence:**
- error.txt: `Element not found {AppiumBy.id: com.zipo.interviewproject:id/paywall_title}` / `Expected: visible`
- logcat 16:46:34.765: `E WindowManager: android.view.WindowLeaked: Activity com.zipo.interviewproject.MainActivity has leaked window DecorView@95ea0bb[MainActivity]`
- logcat: no `FATAL EXCEPTION`, no `ANR in` for the app
**Root cause:** probable — rotation recreates MainActivity; the dialog belongs to the old activity instance and is not restored, so it disappears and its window leaks.
**Next step:** same symptom as BUG-2 in BUGS.md — not a new issue; the fix to verify is a paywall that survives recreation (e.g. a DialogFragment or a "paywall shown" flag in saved state).
