# Rules for adding and changing tests

For people and AI agents. The README explains *why*; this file is *how*.

## Layout

- `framework/` — generic runtime, knows nothing about screens: `config/` (RunConfig + `general.properties`), `driver/` (AppiumServer, AndroidDriverProvider, AppControl, Locators), `BaseTest`, `listeners/`, `reporting/`, `constants/Timeouts`.
- `screens/` — one folder per screen; `Screens` is the only entry point to them.
- `constants/TextConstants.kt` — every expected text, grouped by screen with `//` comments.
- `tests/` — scenarios. `tests/knownbugs/` — tests of the correct behaviour for open bugs, own suite.

## Screen objects

- One `private val` per element with its own locator; one method per action (`clickOnSubscribe`, `waitForPaywall`). `@Step` on every public method.
- Gates (`waitForX`) wait and fail with a clear message. State getters (`isX`, `xText`) never wait and never assert.
- An action that opens another screen waits for it and returns it (`openPaywallFor(): PaywallDialog`).

## Locators

- `byResourceId` first. Text and scrolling through UiAutomator: `byText`, `byTextScrolledIntoView`, `byResourceIdNextToText`.
- XPath only with a one-line reason comment (today: the toast).

## Waits

- No `sleep`, ever. Selenide waits up to 10 s by default. A longer wait gets a name in `Timeouts` and is used in one place.

## Tests

- First line: the precondition gate (`Screens.main.waitForMainScreen()`), then steps, then checks.
- Every check has `as("...")`. Two or more value checks: `SoftAssertions`, `assertAll()` as the last line.
- No helper methods inside test classes: each test shows its own steps and checks top to bottom.
- Never weaken a check to make a test green. A new app bug: a test of the correct behaviour in `tests/knownbugs/` with `@Issue("bug-N")`, plus an entry in `BUGS.md`.

## Running

- `./gradlew test` (main suite), `./gradlew test -Psuite=known-bugs`, one class: `./gradlew test -PsingleTest --tests 'qa.interviewapp.tests.PaywallTests'`.
- A new test must pass with `-Dmax_retry_count=0` three times in a row.
- A failure leaves `build/failures/<Class.method>/` (error, screenshot, logcat).

## AI skills (Claude Code, `.claude/skills/`)

- `/triage-failure` — classifies each failure in `build/failures/` from its evidence and writes `ai-triage.md` next to it. Read-only: never changes code or the test result.
- `/report-bug` — turns a reproduced app bug into a `BUGS.md` entry (environment line, screenshot, severity) and a test in `tests/knownbugs/`.
