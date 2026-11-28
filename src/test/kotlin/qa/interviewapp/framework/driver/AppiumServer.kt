package qa.interviewapp.framework.driver

import io.appium.java_client.service.local.AppiumDriverLocalService
import io.appium.java_client.service.local.AppiumServiceBuilder
import qa.interviewapp.framework.config.RunSettings
import java.io.File
import java.net.URI
import java.net.URL

/**
 * Where the driver connects: `appium_url` if given, otherwise a local Appium 3 server
 * started from node_modules (version pinned in package.json) for the whole run.
 */
object AppiumServer {
    private var local: AppiumDriverLocalService? = null

    fun url(): URL {
        RunSettings.config.appiumUrl()?.takeIf { it.isNotBlank() }?.let { return URI(it).toURL() }
        return (local ?: startLocal()).url
    }

    fun stop() {
        local?.stop()
        local = null
    }

    private fun startLocal(): AppiumDriverLocalService =
        AppiumServiceBuilder()
            .withAppiumJS(File("node_modules/appium/build/lib/main.js"))
            .usingAnyFreePort()
            .withLogFile(File("build/appium.log"))
            .build()
            .also {
                it.start()
                local = it
            }
}
