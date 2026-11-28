# AI-Assisted AQA Workflow & Structured Prompt Log

**Agent:** Claude Code (Desktop) with Claude Opus 5.5 · **Session:** ~9 hours  (single continuous session).  
**Division of Responsibility:** The agent executed discovery (APK analysis, emulator exploration), drafted the test plan and framework code, generated documentation, and ran local verification suites. I owned test strategy, framework architecture, code quality standards, every trade-off, line-by-line diff review, and all Git operations (one reviewable PR per milestone).

---

## 1. Operating Model & Context Engineering

| Practice | How It Was Enforced |
|---|---|
| **Discovery before implementation** | The agent analyzed the assignment, inspected the APK (manifest, layouts, strings), and explored the app on an emulator before proposing options. Zero code was written until the design and 8-step plan were approved. |
| **Codified guardrails (`AGENTS.md`)** | Rather than repeating constraints in chat, standing rules were committed into `AGENTS.md` (auto-loaded via `CLAUDE.md`): no agent git commits/pushes · zero fixed sleeps · never weaken an assertion to get green · test plan committed before test code · complexity proportional to a single-app repo. |
| **Compounding code review** | Every recurring style or architecture correction caught in diff review was immediately fed back into `AGENTS.md` or project skills so subsequent steps never repeated the same mistake. |
| **Small, gated PRs** | One plan step = one PR. Every prompt ended with an explicit stop gate and definition of done before I reviewed the diff and committed. |
| **Verification over agent claims** | "Green" required 3 consecutive passing emulator runs with `-Dmax_retry_count=0`. CI artifacts were downloaded and inspected manually; crash/ANR listeners were proven against a real crash and a real ANR. |
| **Human-owned trade-offs** | Tech stack alignment, API cost boundaries, and manual-vs-automated triage remained explicit engineering decisions (Section 4). |

---

## 2. Structured Prompts by Phase

### Phase 1 — Discovery & Implementation Planning

| # | Prompt | Engineering Intent → Outcome |
|---|---|---|
| 1 | *(full assignment text)* + APK path `[…]\files\`. "Analyze the assignment and inspect the APK (manifest, layouts, strings, testability hooks). Launch the app on the emulator for an exploratory pass, list any defects found. Do not write framework code yet." | Front-load full spec and artifact with a hard no-code gate → APK reverse-inspected, app explored on emulator, 3 bugs surfaced, automation options compared |
| 2 | "Draft the initial design doc using Appium + WebdriverIO as the baseline. Define layer boundaries, locator strategy, failure artifact capture, and an 8-step implementation plan structured as one PR per step. Wait for sign-off before scaffolding." | Lock architecture boundaries and incremental delivery before coding → design doc and 8-step plan drafted (stack later revisited in #8–#9) |
| 3 | "Plan approved. Before starting Step 1, write our operating rules into `AGENTS.md` (loaded via `CLAUDE.md`): no git commits/pushes by the agent, zero fixed sleeps, never weaken checks to pass, commit `TEST_PLAN.md` before test code, and stop for diff review after each step." | Persist working rules as repository context instead of relying on chat memory → `AGENTS.md` established; 8-step gated execution started |

### Phase 2 — Risk-Based Test Design

| # | Prompt | Engineering Intent → Outcome |
|---|---|---|
| 4 | "Draft `TEST_PLAN.md` from the assignment requirements and APK findings. Group scenarios by risk priority (critical path, functional coverage, known-bug isolation) and explicitly mark out-of-scope flows. Write for an experienced AQA peer—skip explanations of basic testing concepts and save this communication rule to `AGENTS.md`." | Calibrate technical density and enforce risk-based design → concise `TEST_PLAN.md` drafted; concise peer-review mode persisted |
| 5 | "Before I commit `TEST_PLAN.md`, walk through the rationale behind your priority tiers, justify what was left out for this timebox, and map each planned case directly to an assignment requirement." | Audit test-design reasoning before locking scope → traceability and risk rationale verified; `TEST_PLAN.md` committed ahead of any test code |

### Phase 3 — Architecture Mapping & Stack Pivot

| # | Prompt | Engineering Intent → Outcome |
|---|---|---|
| 6 | *(local blueprint file on myPC that i created for Automation WorkFlow, testTask and etc.)* "Map this framework blueprint to our single-app scope. Output a three-column breakdown: (1) patterns to adopt as-is, (2) patterns to simplify, and (3) enterprise modules to exclude as over-engineering. Do not generate files until I approve the mapping." | Transfer proven tested by owner patterns while preventing leaked reducent data  → scoped blueprint mapping produced without premature code |
| 7 | "Mapping approved. Implement only the base project skeleton and configuration layer for this step, and list the files created for review." | Enforce narrow PR scope → clean base structure ready for diff review |
| 8 | "Pause and evaluate our stack choice against [hiring company]'s real engineering environment. 1) How well does Kotlin + Appium fit a team shipping native Kotlin Android apps whose role specifies 'Appium or Espresso'? 2) If kept in TypeScript, what idioms are standard for native mobile suites vs. Kotlin?" | Challenge initial assumptions against hiring-team reality → confirmed native Kotlin alignment lowers team friction and fits role expectations |
| 9 | "Pivot the uncommitted draft to Kotlin + TestNG + Selenide + Allure following our approved blueprint mapping. Discard the TypeScript prototype cleanly, verify the Gradle build compiles, and prove one smoke check runs on the emulator before I review the diff." | Execute a clean, verified stack pivot before any commit → Kotlin framework scaffolded and verified locally; TS draft discarded cleanly |

### Phase 4 — Code Review & Architecture Steering

| # | Prompt | Engineering Intent → Outcome |
|---|---|---|
| 10 | "Diff review (over-abstraction): remove `ScreenshotSoftAssertions` and use standard AssertJ `SoftAssertions`. Keep screenshot capture in the TestNG listener/Allure lifecycle rather than coupling reporting logic to assertion helpers." | Eliminate unnecessary wrapper classes and preserve separation of concerns → custom class removed |
| 11 | "Diff review (API clarity): `waitForMainScreen(timeout = Duration.ofMillis(…launchBudgetMs()))` leaks timing plumbing into test/screen call sites. Extract a named `Timeouts.LAUNCH` constant in the timeouts config and remove the parameter from the method signature." | Keep Screen Object APIs declarative and readable → `Timeouts.LAUNCH` introduced; method signature cleaned up |
| 12 | "Diff review (Screen Object standard): replace `enum class PaywallButton(val resourceId: String)` with explicit per-element locator fields and dedicated action methods on the Screen Object. Add 'no generic locator enums in Screen Objects' to `AGENTS.md`." | Enforce maintainable Screen Object conventions and prevent recurrence → explicit fields/actions applied; rule codified in `AGENTS.md` |
| 13 | "Diff review (test readability & hidden assertions): 1) Inline `checkNoOpOutcome()` back into each test—tests must read top-to-bottom without jumping to test-class helpers. 2) Explain what the trailing `waitForMainScreen()` proves; if it acts as an expected result, propose an explicit assertion alternative." | Eliminate hidden test logic and implicit waits posing as assertions → agent proposed concrete options for explicit verification |
| 14 | "Apply Option 1: replace the trailing wait with an explicit state assertion using `.as(…)`, restore the readiness wait inside `openPaywallFor()`, and add 'no assertion helpers inside test classes' to `AGENTS.md`." | Lock explicit assertion contract and separate synchronization from verification → clean, self-documenting tests; rule persisted |
| 15 | "Three targeted tasks: 1) Centralize all expected UI strings into a single `TextConstants` file sectioned by screen. 2) Justify why `EarthRow` exists as a separate class rather than flat locators on the parent screen. 3) Provide the exact capability config to attach Appium Inspector to the active emulator session." | Consolidate test data, audit every abstraction, and enable manual locator inspection → `TextConstants` created; `EarthRow` justified (list-item component pattern) and kept; Inspector attached |
| 16 | "Before committing this milestone, run a full requirements traceability audit against the original assignment text. List every requirement as Covered, Partial, or Missing with file references, and rank remaining gaps by reviewer impact." | Catch requirement gaps before final polish → item-by-item audit produced; remaining time prioritized accurately |

### Phase 5 — CI Verification, AI Triage & Flake Discipline

| # | Prompt | Engineering Intent → Outcome |
|---|---|---|
| 17 | "Latest branch is pushed. Watch the GitHub Actions run to completion, download the uploaded artifacts, and verify that Allure results, failure screenshots, and logs are populated—do not treat a green exit code alone as proof." | Validate end-to-end CI observability, not just pass status → first CI run green; artifact bundle verified locally |
| 18 | "Quote the exact lines in the assignment that mention AI capabilities. I do not want paid external API keys or LLM pass/fail decisions in CI. Propose zero-cost architectural options (such as an on-demand local Claude Code triage skill reading CI artifacts) and compare trade-offs." | Ground AI architecture in real requirements and cost constraints → clear trade-off comparison produced; paid CI API eliminated |
| 19 | "Proceed with Option A: implement failure triage as a read-only, on-demand Claude Code skill that consumes saved failure bundles, and document the optional CI API integration in `README.md` as a future extension." | Deliver deterministic, cost-free AI triage without contaminating CI gating → `/triage-failure` skill built; CI option documented |
| 20 | *(archive of work AI skills)* "Audit these production skills, extract only the failure-classification taxonomy and bug-report standard that add real value to this single-app scope, strip all company-specific references, and run a `grep` check across `.claude/` to confirm zero confidential terms remain." | Safely reuse proven AI workflows with an explicit sanitization check → `/triage-failure` and `/report-bug` adopted; zero leakage verified via `grep` |
| 21 | "Final verification shows the automated `BUG-1` double-tap race only reproduces on a slow emulator and passes falsely on faster runs. Remove the automated test—never keep a test that can go green while the defect exists. Move `BUG-1` to manual verification in `TEST_PLAN.md` and `BUGS.md`, and note `mobile: shell` taps as a future deterministic option." | Enforce zero tolerance for false-positive tests → unreliable automated test removed; rationale and next step documented transparently |

*Operational gate prompts omitted from the table:* milestone handoffs after manual diff review and local commit ("PR merged — proceed to Step N and stop for review"), minor IDE/file cleanup directives (`build.gradle` IDE additions, restoring overwritten plan lines, re-adding `@Step` annotations), brief API-key exploration superseded by #18, and one pasted Appium Inspector stack trace for local troubleshooting.

---

## 3. What Human Diff Review Caught

The agent routinely produced compiling, green code on the first pass—but passing tests can still be untrustworthy. Structured review caught four common LLM automation failure modes:

* **Hidden assertions & blurred verification:** A test-class helper (`checkNoOpOutcome()`) obscured test flow, and a trailing `waitForMainScreen()` looked like a check without proving state. Inlined steps, enforced explicit `.as(…)` assertions, and moved synchronization back into navigation methods (#13–#14).
* **Premature abstraction:** The agent defaulted to generic wrappers (`PaywallButton` enum, `ScreenshotSoftAssertions`) that added indirection without value in a single-app suite. Replaced with plain per-element Screen Object fields and standard AssertJ `SoftAssertions`, then codified the rules in `AGENTS.md` (#10, #12).
* **A test that could lie (false positive):** The automated `BUG-1` double-tap test passed on faster emulators while the race condition remained unfixed. Removed it and moved verification to manual checks rather than shipping a dishonest test (#21).
* **Unproven stability:** Refused to accept a single green run. Requiring 3 consecutive passes with `-Dmax_retry_count=0` exposed five stability defects (logged in the README stability table), each fixed at its root cause rather than hidden behind retries or sleeps.

---

## 4. Engineering Decision Log

| Decision | Alternatives Considered | Rationale |
|---|---|---|
| **Appium (black-box)** | Espresso, Maestro | Only the compiled APK is available (ruling out white-box Espresso); Maestro restricts framework design and granular per-test diagnostic capture |
| **Kotlin + TestNG + Selenide + Allure** | WebdriverIO + TypeScript | Matches the team's native Android language (Kotlin) and leverages the production framework architecture I maintain daily |
| **Separate suite for known bugs** | Red tests in main suite; `@Ignore`/disabled tests | Keeps the main regression suite a clean signal while keeping known defects active, visible, and runnable |
| **On-demand AI triage skill** | Claude API call in CI; GitHub Models | Zero paid API dependencies and keeps AI strictly out of pass/fail gating; automated CI hook documented in `README.md` as an option |
| **Keep `BUG-1` manual** | System taps via `mobile: shell` | A deterministic automated version requires relaxing Appium security flags; logged as a next step rather than shipping a flaky check |

---

## 5. Versioned AI Workflows Inside the Framework

Prompts and rules are treated as production code—versioned in Git, reviewed in PRs, and executed deterministically against repository artifacts:

* [`.claude/skills/triage-failure/SKILL.md`](.claude/skills/triage-failure/SKILL.md) — Read-only failure classification from saved run evidence ([example output](docs/ai-triage-example.md)).
* [`.claude/skills/report-bug/SKILL.md`](.claude/skills/report-bug/SKILL.md) — Standardized bug-report generator enforcing environment metadata and reproducible evidence (used to produce `BUGS.md`).
* [`AGENTS.md`](AGENTS.md) *(loaded via `CLAUDE.md`)* — Living engineering contract defining locator rules, wait strategies, assertion standards, and review gates for every future agent task.

---

## Appendix — Reusable AQA Prompt Templates

*Generalized prompt patterns distilled from this session for daily team workflows.*

### Automate a UI Test Case
> **Context:** `AGENTS.md`, existing Screen Objects in `screens/`, and test case `<id>` below.  
> **Task:** Automate `<id>` as one test in `tests/<Feature>Tests.kt`. Reuse existing screen methods; add a new method only if none fits.  
> **Constraints:** Zero fixed sleeps; one explicit assertion per expected result with `.as(…)`; no helper methods inside the test class; no new dependencies.  
> **Definition of Done:** Passes 3 consecutive runs with `-Dmax_retry_count=0`, and intentionally breaking an expected value fails with a clear assertion message.  
> **Report:** Reused vs. new methods, assumptions made, and exact commands executed with their results.

### Triage a Failed Run (Read-Only)
> **Context:** `build/failures/` from run `<id>`. Run `/triage-failure`.  
> **Task:** Assign one primary failure class per failed test, quote the exact supporting evidence (logs/screenshots/XML), and tag root-cause confidence as `confirmed`, `probable`, or `hypothesis`.  
> **Constraints:** Read-only — do not edit code, rerun tests, or recommend weaker checks. `"unknown"` is preferred over speculation.

### Rule-Based Diff Review
> **Context:** Git diff of `<branch>` and `AGENTS.md`.  
> **Task:** List all rule violations (locators, waits, assertions, structure) and flag any assertion that could pass while application behavior is broken.  
> **Output:** `file:line` — violated rule — one-line fix. Do not suggest refactors for untouched code.