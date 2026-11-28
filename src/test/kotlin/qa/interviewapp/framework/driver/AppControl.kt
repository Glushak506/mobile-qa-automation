package qa.interviewapp.framework.driver

import com.codeborne.selenide.Selenide.Wait
import com.codeborne.selenide.WebDriverRunner
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.nativekey.AndroidKey
import io.appium.java_client.android.nativekey.KeyEvent
import io.appium.java_client.appmanagement.ApplicationState
import org.openqa.selenium.ScreenOrientation
import qa.interviewapp.framework.config.RunSettings
import qa.interviewapp.framework.constants.Timeouts

object AppControl {
    private val appPackage get() = RunSettings.config.appPackage()

    fun driver(): AndroidDriver = WebDriverRunner.getWebDriver() as AndroidDriver

    fun startApp() = driver().activateApp(appPackage)

    fun pressHome() = driver().pressKey(KeyEvent(AndroidKey.HOME))

    /** Device-wide: it outlives the session, so a test that rotates must rotate back. */
    fun rotateTo(orientation: ScreenOrientation) = driver().rotate(orientation)

    fun appState(): ApplicationState = driver().queryAppState(appPackage)

    /** `startApp()` only sends the start command; on a slow cold start the launcher stays in focus for a moment. */
    fun waitForAppInForeground() {
        Wait().withTimeout(Timeouts.LAUNCH)
            .withMessage("The app is not in the foreground after start")
            .until { appState() == ApplicationState.RUNNING_IN_FOREGROUND }
    }

    /** The activity in focus as the system reports it, e.g. ".SplashActivity" (no UI-tree lookup). */
    fun currentActivity(): String? = driver().currentActivity()

    /** Device logcat lines since the previous call; a session lives one test, so the first call returns this test's lines. */
    fun logcat(): List<String> = driver().manage().logs().get("logcat").all.map { it.message }
}
