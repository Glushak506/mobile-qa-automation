---
name: triage-failure
description: Triage failed Android UI tests of this project from the evidence the framework saved (error, screenshot, logcat). Use when a local `./gradlew test` run or a CI run failed and you need to know why; works on the `test-results` artifact downloaded from GitHub Actions too.
argument-hint: "[path to a failures folder; default build/failures]"
allowed-tools: Read, Grep, Glob, Write
---

# Triage failed UI tests

Read what the framework saved for each failed test and write a short, evidence-based triage next to it.
You never change code, never rerun tests and never decide pass or fail: the test result is already final.
The goal is not a green test. The goal is the layer that owns the failure, proven by evidence.

## Input

- Folder: `$ARGUMENTS`, or `build/failures/` when empty. One sub-folder per failed test, `<Class.method>/`, with
  `error.txt` (failure message + stack trace), `screenshot.png` (screen at the moment of failure), `logcat.txt` (device log of that test only:
  the buffer is cleared when the session starts).
- App: package `com.zipo.interviewproject`. Flow: splash -> main list ("Earth 1".."Earth 11", DOWNLOAD buttons) -> paywall dialog "Premium".
- Open bugs are listed in `BUGS.md`. Rules of the framework are in `AGENTS.md`.

## For each test folder

1. **Expected behaviour.** From the test name and `error.txt`, say in one line: given / when / then.
2. **First meaningful divergence.** Read `error.txt` (the failing check or the framework message `App crashed during the test`,
   `App not responding (ANR)`, `App is not in the foreground`). Do not stop at the last line of the stack trace.
3. **Screen.** Look at `screenshot.png`: which screen is shown.
4. **Timeline.** Search `logcat.txt` instead of reading it all: `START u0`, `Displayed com.zipo`, `FATAL EXCEPTION`, `ANR in`,
   `WindowLeaked`, Appium `"error"` responses. Rebuild it: what the test waited for -> what the screen showed -> why the check read that value.
5. **Classify: exactly one primary class.**

| Class | Signals in this project |
|---|---|
| `PRODUCT_BUG` | crash or ANR with app frames, wrong screen or text, behaviour contradicts the test intent, symptom of a bug from `BUGS.md` |
| `LOCATOR_FAILURE` | `Element not found` while the screenshot shows the element; resource-id or text changed |
| `SYNCHRONIZATION_FAILURE` | the check read the screen too early or too late (see traps below) |
| `TEST_LOGIC_DEFECT` | wrong action, step order or expected value in the test |
| `UI_CHANGE` | intended redesign or new text; needs proof that it is intended, a changed screenshot alone is a hypothesis |
| `INFRASTRUCTURE_FAILURE` | session not created, device offline, Appium error; ANR whose main thread waits in rendering with no app frames under heavy CPU |
| `FLAKY_TEST` | only with evidence of nondeterminism (same build passed and failed), never as a synonym of "failed once" |
| `UNKNOWN` | the evidence is not enough: say what is missing and how to get it |

## Known traps in this framework

- **A wait for a state that is already true.** `waitForMainScreen()` passes at once if the list is already visible; the next read may race a change.
- **Instant state getters.** `isListShown()`, `isDownloadStatusShown()` do not wait. A negative check (`isFalse`) is valid only after a gate proved the end state (e.g. `waitForPaywallClosed()`).
- **Short-lived UI.** The splash lives 1.5-3 s, a toast ~2 s; a UI-tree lookup takes hundreds of ms on a loaded emulator.
- **Retries hide order dependence.** In CI a test may pass on attempt 2; attempt 1 is in the report as skipped.
- **Device state outlives the session.** Rotation is device-wide: a test that rotates and fails before rotating back breaks the next ones.

## Output

Write `ai-triage.md` into the same folder:

```markdown
# <Class.method>
**Classification:** <one class from the table> (confidence: high | medium | low)
**Expected:** given / when / then in one line
**Screen at failure:** one line
**Evidence:** 2-5 quoted lines from error.txt / logcat.txt (with timestamps), nothing invented
**Root cause:** confirmed | probable | hypothesis — 1-3 sentences
**Next step:** one concrete action, e.g. "same symptom as BUG-2 in BUGS.md" or "check X in Y"
```

Then print one line per test: `<Class.method> — <class> — <cause in a few words>`.

## Rules

- Quote only what is in the files. "Not enough evidence" is a valid result; never guess a cause.
- If the app contradicts the expected behaviour, the test is right: never suggest changing the check to accept it.
- Never suggest weakening a check, adding a sleep or a retry to make a test green.
- Logs and screenshots of a real app may hold user data: quote only the lines you need.
