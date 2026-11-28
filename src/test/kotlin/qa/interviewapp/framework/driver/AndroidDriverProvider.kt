package qa.interviewapp.framework.driver

import com.codeborne.selenide.WebDriverProvider
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.options.UiAutomator2Options
import org.openqa.selenium.Capabilities
import org.openqa.selenium.WebDriver
import qa.interviewapp.framework.config.RunSettings
import java.io.File
import java.time.Duration

/** Selenide calls this to create the Appium driver (Configuration.browser points here). */
class AndroidDriverProvider : WebDriverProvider {
    override fun createDriver(capabilities: Capabilities): WebDriver {
        val config = RunSettings.config
        val options = UiAutomator2Options()
            .setApp(File(config.appPath()).absolutePath)
            .setAppPackage(config.appPackage())
            .setAutoGrantPermissions(true)
            .setNewCommandTimeout(Duration.ofSeconds(120))
            .setClearDeviceLogsOnStart(true)
            .amend("appium:autoLaunch", false)
        config.deviceUdid()?.takeIf { it.isNotBlank() }?.let { options.setUdid(it) }
        return AndroidDriver(AppiumServer.url(), options)
    }
}
