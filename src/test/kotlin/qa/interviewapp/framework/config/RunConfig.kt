package qa.interviewapp.framework.config

import org.aeonbits.owner.Config
import org.aeonbits.owner.ConfigFactory

/**
 * Every run parameter in one typed interface (Owner).
 * Sources by priority: -D system property -> environment variable -> general.properties.
 */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources("system:properties", "system:env", "classpath:general.properties")
interface RunConfig : Config {
    @Config.Key("app_android_path")
    fun appPath(): String

    @Config.Key("app_android_appPackage")
    fun appPackage(): String

    @Config.Key("device_udid")
    fun deviceUdid(): String?

    @Config.Key("appium_url")
    fun appiumUrl(): String?

    @Config.Key("launch_budget_ms")
    fun launchBudgetMs(): Long

    @Config.Key("max_retry_count")
    fun maxRetryCount(): Int
}

/** Created once per run and cached: overrides are given before the start, never during a test. */
object RunSettings {
    val config: RunConfig by lazy { ConfigFactory.create(RunConfig::class.java) }
}
