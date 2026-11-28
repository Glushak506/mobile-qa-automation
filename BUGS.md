# Bugs found

Format and severity scale: `.claude/skills/report-bug/SKILL.md`. Each bug that can be automated has a test of the **correct**
behaviour in the known-bugs suite (`./gradlew test -Psuite=known-bugs`); it stays red until the bug is fixed.

**Environment (all entries):** sdk_gphone64_x86_64 (AVD Pixel 3a) · Android 14 (API 34) · app 1.0 (1) · emulator.
CI: same API 34 Google APIs image in GitHub Actions — BUG-1 and BUG-2 reproduce there too.

| ID | Title | Severity | Repro | Test |
|---|---|---|---|---|
| [BUG-1](#bug-1) | A double tap on DOWNLOAD opens two paywalls | Medium | 3/3 by hand | manual (timing-dependent, see entry) |
| [BUG-2](#bug-2) | The paywall disappears when the screen is rotated | Medium | 6/6 | `KnownBugsTests.paywallSurvivesRotation` |
| [BUG-3](#bug-3) | DOWNLOAD buttons of "Earth 10" and "Earth 11" are not aligned with the others | Low | always | manual (visual) |
| [Q-1](#q-1) | System Back does not close the paywall | question | always | — |

---

<a id="bug-1"></a>
### BUG-1: A double tap on DOWNLOAD opens two paywalls
**Severity:** Medium — the user has to close the paywall twice; in a build with real billing the same race could start two purchase flows and double analytics events (re-assess as High there) · **Reproducibility:** 3/3 by hand with two quick system taps (`adb shell "input tap X Y; input tap X Y"`).
The automated double tap through Appium reproduced it 5/5 on a loaded emulator (4 local runs + 1 CI run) but 0/5 on an idle one: the bug is a race,
it shows when the second tap reaches the button before the first dialog takes the input — so a slower device makes it more likely

**Steps**
1. Start the app and wait for the list.
2. Double-tap DOWNLOAD next to "Earth 1" (two quick taps). Reliable way: `adb shell "input tap X Y; input tap X Y"` with the centre of the button
   (on a 1080×2220 screen: `input tap 496 319`).
3. Tap "NOT NOW".

**Expected:** one paywall opens; after "NOT NOW" the list is shown.  
**Actual:** a second, identical paywall is still on screen; a second "NOT NOW" is needed. The dim behind the dialog is darker because two dialogs are stacked.  
**Evidence:** ![bug-1](docs/bugs/bug-1-two-paywalls-after-double-tap.png) · automated run on a loaded emulator: `Element should be hidden {…paywall_title} … Actual value: visible` · no crash or ANR in logcat  
**Not automated (on purpose):** a test of this race passed 5/5 on an idle emulator while the bug was still there; a known-bug test that can turn green without a fix
would mislead. Making it deterministic needs two system-level taps from the test (`mobile: shell` + a relaxed Appium security flag) — listed under "What I would do next" in the README.

---

<a id="bug-2"></a>
### BUG-2: The paywall disappears when the screen is rotated
**Severity:** Medium — the revenue screen is lost after a common action; the user can open it again with DOWNLOAD; the leaked window shows a wrong dialog lifecycle · **Reproducibility:** 6/6 (5 local runs + 1 CI run of the known-bugs suite; also by hand)

**Steps**
1. Start the app and wait for the list.
2. Tap DOWNLOAD next to "Earth 1" — the paywall opens.
3. Rotate the device to landscape.

**Expected:** the paywall is still shown after rotation.  
**Actual:** the paywall is gone; the list is shown in landscape.  
**Evidence:** ![bug-2](docs/bugs/bug-2-paywall-lost-after-rotation.png) · logcat: `E WindowManager: android.view.WindowLeaked: Activity com.zipo.interviewproject.MainActivity has leaked window DecorView@95ea0bb[MainActivity]` · no crash or ANR

---

<a id="bug-3"></a>
### BUG-3: DOWNLOAD buttons of "Earth 10" and "Earth 11" are not aligned with the others
**Severity:** Low — cosmetic, every button works · **Reproducibility:** always (static layout)

**Steps**
1. Start the app and wait for the list.
2. Scroll to the bottom of the list.

**Expected:** all DOWNLOAD buttons are in one column.  
**Actual:** the buttons of "Earth 10" and "Earth 11" are shifted to the right: the button position follows the width of the title instead of a fixed column.  
**Evidence:** ![bug-3](docs/bugs/bug-3-download-buttons-misaligned.png) · not automated: a visual check (layout regression would need screenshot comparison, not worth it for 3 screens)

---

<a id="q-1"></a>
### Q-1 (question to the product owner): System Back does not close the paywall
With the paywall open, the system Back button and a tap outside the dialog do nothing; only "NOT NOW" closes it.
If this is an intended "hard" paywall, no change is needed. If not, Back is the gesture Android users expect for dismissing a dialog,
and today they may feel trapped. Not reported as a bug until the expected behaviour is confirmed.

---

## Observed but not reported as app bugs

- **ANR during launch, 1 time in ~70 launches (local emulator).** The framework caught it (`App not responding (ANR)`).
  The ANR trace shows the main thread waiting in `ThreadedRenderer.syncAndDrawFrame` for the render thread, with no app frames,
  while the emulator's CPU pressure was high. Most likely an emulator rendering stall, not app code. Kept under observation; CI retries a test once.
- **Splash stayed on screen for more than 10 s, 1 time.** The evidence was lost (at that moment the precondition wait was in `@BeforeMethod`,
  outside the failure listener; fixed since then). Not reproduced again; needs investigation if it recurs.
