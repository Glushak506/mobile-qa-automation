package qa.interviewapp.framework.driver

import com.codeborne.selenide.WebDriverRunner
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.nativekey.AndroidKey
import io.appium.java_client.android.nativekey.KeyEvent
import io.appium.java_client.appmanagement.ApplicationState
import org.openqa.selenium.ScreenOrientation
import qa.interviewapp.framework.config.RunSettings

object AppControl {
    private val appPackage get() = RunSettings.config.appPackage()

    fun driver(): AndroidDriver = WebDriverRunner.getWebDriver() as AndroidDriver

    fun startApp() = driver().activateApp(appPackage)

    fun pressHome() = driver().pressKey(KeyEvent(AndroidKey.HOME))

    /** Device-wide: it outlives the session, so a test that rotates must rotate back. */
    fun rotateTo(orientation: ScreenOrientation) = driver().rotate(orientation)

    fun appState(): ApplicationState = driver().queryAppState(appPackage)

    /** The activity in focus as the system reports it, e.g. ".SplashActivity" (no UI-tree lookup). */
    fun currentActivity(): String? = driver().currentActivity()

    /** Device logcat lines since the previous call; a session lives one test, so the first call returns this test's lines. */
    fun logcat(): List<String> = driver().manage().logs().get("logcat").all.map { it.message }
}
