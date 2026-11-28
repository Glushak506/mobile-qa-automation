package qa.interviewapp.framework.constants

import qa.interviewapp.framework.config.RunSettings
import java.time.Duration

/**
 * Waits that are longer than Selenide's default (10 s, set in BaseTest).
 * The global timeout is never raised: a longer wait gets a name here and is used at one specific place.
 */
object Timeouts {
    val LAUNCH: Duration get() = Duration.ofMillis(RunSettings.config.launchBudgetMs())
}
