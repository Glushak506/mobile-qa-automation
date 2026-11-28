package qa.interviewapp.framework.driver

import com.codeborne.selenide.WebDriverRunner
import io.appium.java_client.android.AndroidDriver
import qa.interviewapp.framework.config.RunSettings

/** App lifecycle through the current Appium session. */
object AppControl {
    fun driver(): AndroidDriver = WebDriverRunner.getWebDriver() as AndroidDriver

    fun startApp() = driver().activateApp(RunSettings.config.appPackage())
}
