package qa.interviewapp.framework

import com.codeborne.selenide.Configuration
import com.codeborne.selenide.Selenide.closeWebDriver
import com.codeborne.selenide.appium.SelenideAppium
import org.testng.annotations.AfterMethod
import org.testng.annotations.AfterSuite
import org.testng.annotations.BeforeMethod
import org.testng.annotations.BeforeSuite
import qa.interviewapp.framework.driver.AndroidDriverProvider
import qa.interviewapp.framework.driver.AppControl
import qa.interviewapp.framework.driver.AppiumServer

/**
 * Lifecycle of every test method: a new Appium session per test.
 * A new session clears the app data and starts the app cold, so tests never depend on each other.
 */
abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    fun configureSelenide() {
        Configuration.browser = AndroidDriverProvider::class.java.name
        Configuration.timeout = 10_000 // default wait of every should*/click; longer waits are passed explicitly
        Configuration.browserSize = null
    }

    @BeforeMethod(alwaysRun = true)
    fun launchApp() {
        closeWebDriver()
        SelenideAppium.launchApp()
        AppControl.startApp()
    }

    @AfterMethod(alwaysRun = true)
    fun closeApp() = closeWebDriver()

    @AfterSuite(alwaysRun = true)
    fun stopAppium() = AppiumServer.stop()
}
