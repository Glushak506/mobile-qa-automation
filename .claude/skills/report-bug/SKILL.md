---
name: report-bug
description: Turn a reproduced app bug into an entry of BUGS.md with evidence (environment line, screenshot, short video only for timing bugs, logcat excerpt) and link it to a known-bugs test. Use when exploratory testing or a failed test shows a product bug in the Android app under test.
argument-hint: "[short description of the bug, or a build/failures/<Class.method> folder]"
allowed-tools: Read, Grep, Glob, Write, Edit, Bash
---

# Report an app bug

A developer must reproduce the bug from the report alone and see from the first screen what is wrong and on which build.

## 1. Confirm it is a product bug

- The behaviour contradicts the test intent or a reasonable user expectation, not just the current test code.
- Reproduce it at least 3 times. Write the rate: `3/3`, or `2/5` for an intermittent bug.
- If the cause may be the test or the emulator, run `/triage-failure` first. Do not report what you cannot reproduce.

## 2. Environment line (mandatory)

Take it from the device the bug was seen on, right after reproducing:

```bash
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb shell dumpsys package com.zipo.interviewproject | grep -m2 -E "versionName|versionCode"
```

Format: `<model> · Android <release> (API <sdk>) · app <versionName> (<versionCode>) · emulator|device`.

## 3. Evidence

- **Screenshot:** reuse `build/failures/<Class.method>/screenshot.png` when a test caught the bug; otherwise bring the app to the state
  and run `adb exec-out screencap -p > docs/bugs/bug-<n>.png`. One screenshot per bug, the state that shows the problem.
- **Video:** only when the bug needs time or animation (a state changes after N seconds, a transition goes wrong).
  `adb shell screenrecord --time-limit 15 /sdcard/bug.mp4`, reproduce, then `adb pull /sdcard/bug.mp4 docs/bugs/bug-<n>.mp4`. Keep it short.
- **Logcat:** 1-5 lines that matter (`FATAL EXCEPTION`, `ANR in`, `WindowLeaked`, an error of the app process) with timestamps.
- File names in English: `docs/bugs/bug-<n>-<what>.png`.

## 4. Severity

| Severity | Meaning for this app |
|---|---|
| Critical | crash or ANR in the main flow, the app cannot be used, or no user can reach the paywall |
| High | the paywall flow is broken for many users (does not open, cannot be closed) or money/purchase state is wrong |
| Medium | wrong behaviour with a workaround or in a common but not main case (duplicate dialogs, state lost on rotation) |
| Low | cosmetic: layout, alignment, text style |

Add one line why this level. Unclear expected behaviour is not a bug yet: write it as a question to the product owner.

## 5. Write the entry in BUGS.md

```markdown
<a id="bug-<n>"></a>
### BUG-<n>: <what is wrong, where>  
**Severity:** <level> — <why> · **Reproducibility:** <rate> · **Environment:** <environment line>

**Steps**
1. ...

**Expected:** ...  
**Actual:** ...  
**Evidence:** ![bug-<n>](docs/bugs/bug-<n>-<what>.png) · logcat: `<line>` · test: `KnownBugsTests.<method>` (red until fixed)
```

The anchor `bug-<n>` is what `@Issue("bug-<n>")` in the test links to.

## 6. Cover it with a test when it can be automated

Add a test of the **correct** behaviour to `src/test/kotlin/qa/interviewapp/tests/knownbugs/KnownBugsTests.kt` with `@Issue("bug-<n>")`,
following `AGENTS.md`. It stays red until the bug is fixed; then it moves to the main suite. Visual-only bugs stay manual: say so in the entry.

## Rules

- Steps start from a cold start of the app and use the words a user sees on screen.
- Expected and actual are one sentence each, observable, no guesses about the code.
- Quote only real evidence; never stage or edit a screenshot.
