package qa.interviewapp.framework.driver

import com.codeborne.selenide.WebDriverRunner
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.appmanagement.ApplicationState
import qa.interviewapp.framework.config.RunSettings

/** App lifecycle through the current Appium session. */
object AppControl {
    private val appPackage get() = RunSettings.config.appPackage()

    fun driver(): AndroidDriver = WebDriverRunner.getWebDriver() as AndroidDriver

    fun startApp() = driver().activateApp(appPackage)

    fun appState(): ApplicationState = driver().queryAppState(appPackage)

    /** Device logcat lines since the previous call; a session lives one test, so the first call returns this test's lines. */
    fun logcat(): List<String> = driver().manage().logs().get("logcat").all.map { it.message }
}
