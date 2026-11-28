package qa.interviewapp.framework.listeners

import com.codeborne.selenide.WebDriverRunner
import io.appium.java_client.appmanagement.ApplicationState
import org.testng.IInvokedMethod
import org.testng.IInvokedMethodListener
import org.testng.ITestResult
import qa.interviewapp.framework.config.RunSettings
import qa.interviewapp.framework.driver.AppControl
import qa.interviewapp.framework.reporting.FailureEvidence

/**
 * Runs after every test method, before @AfterMethod closes the session:
 * 1. a crash, an ANR or a dead app fails the test, even if all its checks passed;
 * 2. a failed test gets a screenshot and its logcat (Allure + build/failures).
 */
class AppHealthListener : IInvokedMethodListener {

    override fun afterInvocation(method: IInvokedMethod, result: ITestResult) {
        if (!method.isTestMethod || !WebDriverRunner.hasWebDriverStarted()) return

        val logcat = runCatching { AppControl.logcat() }.getOrDefault(emptyList())
        val problem = crashOrAnr(logcat) ?: appNotInForeground()
        if (problem != null) {
            val original = result.throwable
            val message = if (original == null) problem else "$problem\nTest failure: ${original.message}"
            result.throwable = AssertionError(message, original)
            result.status = ITestResult.FAILURE
        }

        if (result.status == ITestResult.FAILURE) FailureEvidence.save(result, logcat)
    }

    private fun crashOrAnr(logcat: List<String>): String? {
        val appPackage = RunSettings.config.appPackage()

        // AndroidRuntime prints: "FATAL EXCEPTION: main" / "Process: <package>, PID: ..." / "<exception>"
        val processLine = logcat.indexOfFirst { "Process: $appPackage" in it }
        if (processLine >= 0 && logcat.take(processLine).any { "FATAL EXCEPTION" in it }) {
            val exception = logcat.getOrNull(processLine + 1)?.substringAfter("AndroidRuntime:")?.trim()
            return "App crashed during the test: $exception"
        }

        val anr = logcat.firstOrNull { "ANR in $appPackage" in it }
        if (anr != null) return "App not responding (ANR) during the test: ${anr.substringAfter("ANR in ").trim()}"

        return null
    }

    /** Catches a silent death too (e.g. a native crash with no Java stack trace). */
    private fun appNotInForeground(): String? {
        val state = runCatching { AppControl.appState() }.getOrNull() ?: return null
        return if (state == ApplicationState.RUNNING_IN_FOREGROUND) null
        else "App is not in the foreground after the test (state: $state)"
    }
}
