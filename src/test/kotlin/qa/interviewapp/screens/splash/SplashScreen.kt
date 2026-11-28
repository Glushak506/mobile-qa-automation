package qa.interviewapp.screens.splash

import io.qameta.allure.Step
import qa.interviewapp.framework.driver.AppControl

/**
 * The splash lives 1.5-3 s depending on device speed. Reading its views through the UI tree
 * (hundreds of ms per lookup on a loaded emulator) can miss it, so the splash is recognised
 * by the activity in focus, which the system reports at once.
 */
class SplashScreen {
    private val splashActivity = ".SplashActivity"

    @Step
    fun isOnScreen(): Boolean = AppControl.currentActivity() == splashActivity
}
