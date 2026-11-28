# Mobile QA Automation — Interview Project (Android)

[![Android UI tests](https://github.com/Glushak506/mobile-qa-automation/actions/workflows/android-ui-tests.yml/badge.svg)](https://github.com/Glushak506/mobile-qa-automation/actions/workflows/android-ui-tests.yml)

UI tests for the 3-screen Android app (splash → list → paywall): **Appium 3 + Kotlin, TestNG, Selenide, Allure**, run in GitHub Actions on an emulator.

| Document | What is in it |
|---|---|
| [TEST_PLAN.md](TEST_PLAN.md) | risks, priorities, automated vs manual, exit criteria (committed before any test code) |
| [BUGS.md](BUGS.md) | 3 bugs + 1 product question, with steps, expected/actual, severity, screenshots |
| [AGENTS.md](AGENTS.md) | rules for adding tests (for people and AI agents) |
| [PROMPTS.md](PROMPTS.md) | the prompts I used with the AI assistant |

## Run it

**Prerequisites:** JDK 17+ · Node.js 20.19+ · Android SDK with a running emulator (Google APIs image; API 34 used) · `ANDROID_HOME` set.
Once: `npm ci` — installs the Appium 3 server and the UiAutomator2 driver, versions pinned in `package-lock.json`.

**One command** (the emulator is running):

```bash
./gradlew test          # Windows: gradlew.bat test
```

The tests start their own Appium server from `node_modules` and stop it at the end.

| Command | Purpose |
|---|---|
| `./gradlew test` | main suite (10 tests) — the CI gate |
| `./gradlew test -Psuite=known-bugs` | tests of the correct behaviour for open bugs — red until fixed |
| `./gradlew test -PsingleTest --tests 'qa.interviewapp.tests.PaywallTests'` | one class or method |
| `./gradlew allureReport` | HTML report → `build/reports/allure-report/allureReport/index.html` |
| `./gradlew compileTestKotlin` | fast check without a device |

Run parameters (`-Dkey=value` → environment variable → `src/test/resources/general.properties`): `device_udid`, `appium_url` (use an already running server),
`app_android_path`, `launch_budget_ms` (10000 locally, 20000 in CI), `max_retry_count` (0 locally, 1 in CI).

## What is tested

| Test | Risk from the test plan |
|---|---|
| `LaunchTests.splashThenMainScreen` — the app opens on the splash, then the list appears within the launch budget | R1, R2 |
| `MainScreenTests.itemHasDownloadButton` × "Earth 1", "Earth 11" — a row visible at once and a row reached by scrolling | R3 |
| `PaywallTests.downloadOpensPaywall` × first, last item — title, message, four buttons (soft assertions) | R3 |
| `PaywallTests.notNowClosesPaywall` — "Not now" closes the paywall and the list is shown again | R4 |
| `PaywallTests.subscribeIsNoOp`, `purchaseIsNoOp`, `restoreIsNoOp` — toast "(no-op)", paywall closed, no download started | R5 |
| `PaywallTests.paywallSurvivesBackground` — Home and back: the paywall is still open | R6 |
| `KnownBugsTests.paywallSurvivesRotation` (own suite, red until BUG-2 is fixed) — the paywall survives rotation | R7 |
| **Every test:** fails on a crash, an ANR or a dead app; a failed test saves its evidence | R1 |

Left for manual testing, with reasons, in [TEST_PLAN.md §3](TEST_PLAN.md): visual layout (BUG-3 was found this way), the double-tap race (BUG-1, R8),
real Google Play billing, accessibility, other locales, poor network.

## Why Appium + Kotlin

- **Black box.** We have only the APK, no source: Espresso/UI Automator tests need the app project. Appium drives the release-like build as a user does.
- **The team's stack.** The team's Android apps are Kotlin, and the QA role names "Appium or Espresso". Kotlin + TestNG + Selenide on top of the Appium Java client + Allure is also the stack of the mobile test project I work on, so the structure follows patterns I have used in a real team (adapted to one app and one platform).
- **Selenide** gives conditions with built-in waits (`shouldBe(visible)`, `should(disappear)`), so there is no hand-written waiting code and no `sleep`.
- **Considered:** Maestro (fast to write, but YAML gives little room for framework design, and per-test logcat / crash checks would need a wrapper script); WebdriverIO + TypeScript (good, but further from the team's Kotlin stack).

## Framework design

```
src/test/kotlin/qa/interviewapp/
  framework/        generic runtime, knows nothing about screens
    config/         RunConfig (Owner): -D → env → general.properties
    driver/         AppiumServer (local server from node_modules), AndroidDriverProvider (capabilities),
                    AppControl (start, Home, rotate, logcat, current activity), Locators
    BaseTest        a new Appium session per test, cold start of the app
    listeners/      AppHealthListener (crash/ANR/foreground → fail + evidence), RetryTransformer
    reporting/      FailureEvidence (error + screenshot + logcat → Allure and build/failures)
    constants/      Timeouts (the one longer wait: launch budget)
  screens/          one folder per screen; Screens = the single entry point
    splash/ main/ (MainScreen, EarthRow = one list row) paywall/ shared/ (Toast)
  constants/        TextConstants — every expected text, grouped by screen
  tests/            LaunchTests, MainScreenTests, PaywallTests; knownbugs/ (own suite)
src/test/resources/ general.properties, suites/*.xml (TestNG), allure/categories.json, META-INF/services (listeners)
```

- **Lifecycle.** Each test gets a new session: the app is installed, its data cleared, and it is started right before the test
  (`autoLaunch=false` + `activateApp`), so tests never depend on each other and the launch budget is measured from a real start.
- **Screen objects.** One field per element, one method per action, `@Step` on each (Allure steps).
  Gates (`waitForX`) wait and fail clearly; state getters (`isX`, `xText`) never wait. An action that opens a screen waits for it and returns it.
- **Tests** read top to bottom: precondition gate → steps → checks, every check with a description, soft assertions for 2+ value checks.
- **Locators:** resource-id first, UiAutomator for text and scrolling; one XPath (the toast — it has no id).
- **Extend:** a new screen = a folder in `screens/` + a field in `Screens` + its texts in `TextConstants`; a new test = a class in `tests/` that extends `BaseTest`.
  Rules: [AGENTS.md](AGENTS.md). A new test must pass 3 times in a row with `-Dmax_retry_count=0`.

## Failure diagnostics

- **Every failed test** gets `build/failures/<Class.method>/` with `error.txt`, `screenshot.png` and `logcat.txt` (that test's log only:
  `clearDeviceLogsOnStart`, one session per test). The same screenshot and logcat are attached to the test in the Allure report.
- **Crash / ANR / dead app** fail the test even when all its checks passed: after each test a TestNG listener looks for `FATAL EXCEPTION` /
  `ANR in <package>` in the test's logcat and checks that the app is still in the foreground. If the test already failed, the crash becomes the
  headline and the original error stays as the cause.
  *Verified* on a real crash (`adb shell am crash`) and a real ANR (process frozen with `run-as … kill -STOP` + a tap), with throwaway tests.
- **Allure categories** sort failures: app crash/ANR · device/Appium session · element not found · check failed.
- **Nothing ran ≠ green:** Gradle 9 fails a run that finds no tests (`failOnNoDiscoveredTests`), checked with an empty suite.

## Stability: problems found while building, and how they were fixed

| Symptom | Root cause | Fix |
|---|---|---|
| splash check failed 1 in 3 | the app was auto-started during session creation (slow), the 1.5–3 s splash was already gone | `autoLaunch=false` + start the app right before the test |
| splash still missed on a loaded emulator | a UI-tree lookup takes hundreds of ms; the splash lives ~1.5 s | the splash is recognised by the activity in focus (`.SplashActivity`), reported by the system at once; its text stays a manual check |
| CI on `main`: splash check saw the launcher, both attempts | `activateApp` returns before the app is shown; the check was an instant read 94 ms later, during a cold start | the test first waits for the launch (`AppControl.waitForAppInForeground()`), then checks which screen is in front; an app with no splash still fails. Found with `/triage-failure` on the CI artifact |
| a crash of one test showed up in the next | the session returned the whole device log buffer | `clearDeviceLogsOnStart` → per-test logcat |
| a slow launch skipped a whole class, no evidence | the precondition wait was in `@BeforeMethod` (a config failure, outside the listener) | the gate is the first line of each test; `configFailurePolicy=continue` |
| toast never "found" | the toast node goes stale at once, `exist` calls `isDisplayed()` | read through one Selenide condition (`shouldHave(exactText)`) that finds it again on every poll |
| one ANR in ~70 launches | main thread waiting for the render thread, no app frames, high CPU (emulator) | kept: the framework reports it correctly; CI retries once (`max_retry_count=1`), locally 0 |
| the known-bug test for the double tap turned green while BUG-1 was still there | an Appium double tap hits the race only on a slow emulator (5/5 loaded, 0/5 idle); two system taps reproduce it 3/3 | BUG-1 is manual with exact steps; a known-bug test that can pass without a fix would mislead |

No fixed sleeps anywhere: Selenide waits up to 10 s by default; the launch budget is the one named longer wait.

## CI

[`.github/workflows/android-ui-tests.yml`](.github/workflows/android-ui-tests.yml), on push to `main`, on PRs and by hand:
KVM → JDK 21 → Node + `npm ci` (Appium) → `compileTestKotlin` (fails fast, before the emulator) → emulator API 34 `google_apis`
(Google Play services, not signed in) → known-bugs suite (a warning, never fails the job) → main suite (retry 1) → Allure report.
Artifact `test-results`: `failures/` (error, screenshot, logcat per failed test), the Allure HTML report, raw results, Gradle reports, `appium.log`.
First run green; ~5 min per run.

## AI in the framework

- **Where AI helps — understanding a failure.** `/triage-failure` (a Claude Code skill in `.claude/skills/`) reads `build/failures/` — locally or from
  the CI artifact — and writes `ai-triage.md` next to each failure: one class (product bug, locator, synchronization, test logic, infrastructure, flaky, unknown),
  quoted evidence, root cause marked confirmed/probable/hypothesis, next step. Example: [docs/ai-triage-example.md](docs/ai-triage-example.md).
  `/report-bug` turns a reproduced bug into a `BUGS.md` entry with the environment line and evidence (used for this BUGS.md).
  `AGENTS.md` gives an AI agent (and a new engineer) the rules for writing tests in this style.
- **Where I chose not to rely on AI.** Locators, waits and assertions are deterministic code. AI never decides pass/fail, never edits tests and is told never to
  suggest a sleep, a retry or a weaker check.
- **Trade-offs.** It runs on demand, by a person, not in every CI run. The logs and the screenshot go to the model provider — fine for a test app, a real app
  needs a data review. A model can be wrong, so the output must quote the files and may answer "unknown".
- **The automated alternative** I did not enable: call the Claude API from `AppHealthListener` for every failed test and attach the summary to Allure
  (≈ $0.05 per failure, needs an API key secret in CI). It is a small change on top of the saved evidence; I kept the manual skill to avoid a paid dependency.

## Paywall and Google Play

In this build billing is disabled: the paywall is a test dialog, and its buttons show "(no-op)" toasts — this is what the tests check, identically on CI
without a Google account. On a signed-in device with a billing-enabled build I would also check: products and prices load, local currency and formatting,
the Google Play purchase sheet opens for Subscribe/Purchase, cancelling it returns to the paywall, restore purchases with an existing purchase,
pending and declined payments, the premium state after purchase (no paywall on DOWNLOAD), the paywall without network.

## Scaling to 20 apps and several devices / OS versions

- **Layers:** one shared framework library (driver, lifecycle, listeners, reporting, AI skills) + one module per app with its screens, texts and tests.
  Apps depend on the framework, never on each other; versions live in one version catalog.
- **Platforms:** a screen contract per screen with Android and iOS implementations behind `Screens`, so a scenario is written once.
- **Configuration:** app, environment and device are run parameters (`RunConfig`), not code; one properties file per app/environment.
- **Devices and OS versions:** a CI matrix over API levels and form factors, each cell a separate job; real devices from a farm (Appium Device Farm,
  BrowserStack, Firebase Test Lab) through `appium_url`. Inside a job, TestNG runs one session per device in parallel.
- **Suites:** smoke on every PR, full regression nightly, known-bugs and quarantine suites outside the gate; suites generated from annotations, not hand-written XML.
- **Speed and state:** test data and app state through launch arguments or APIs instead of UI steps; deep links to the screen under test.
- **Signal:** one Allure report per run merged from all shards, failure categories, a check that every shard actually ran tests, flaky-test tracking.
- **People:** `AGENTS.md` and review rules per module, so 20 apps keep one style.

## Optional extras

- **Done:** Allure HTML report as a CI artifact.
- **Not done:** more API levels — one `strategy.matrix.api-level: [30, 34]` in the workflow, doubles CI time; poor network / offline — the reachable flows of
  this build use no network (the paywall is a stub, downloads are not reachable from the UI), so there is nothing meaningful to break yet.

## What I would do next

1. A deterministic test for BUG-1: two system-level taps from the test (`mobile: shell` + `--allow-insecure uiautomator2:adb_shell` on the local server only).
1. API-level matrix (30 + 34) and a tablet profile in CI.
2. A screenshot-comparison check for the list layout (would catch BUG-3).
3. Offline and poor-network tests once a flow uses the network (real billing, downloads).
4. The automated AI summary in CI if a paid API key is acceptable.
5. Cache the AVD in CI to cut ~1–2 min per run.

## Troubleshooting

- `Could not find a connected Android device in 20000ms` — start an emulator (`adb devices` must list it).
- `Could not find a driver for automationName 'UiAutomator2'` — Appium was started outside the project; run `npm ci` and start it from the project folder (`npx appium`).
- Appium Inspector: `npx appium` in the project folder, then a session to `127.0.0.1:4723`, path `/`, with `appPackage`, `appActivity` and `noReset: true`; quit it before running the tests.
