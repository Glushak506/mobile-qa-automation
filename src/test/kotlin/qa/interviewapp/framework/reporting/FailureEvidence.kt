package qa.interviewapp.framework.reporting

import io.qameta.allure.Allure
import org.openqa.selenium.OutputType
import org.testng.ITestResult
import qa.interviewapp.framework.driver.AppControl
import java.io.ByteArrayInputStream
import java.io.File

/** Screenshot + logcat of a failed test: attached to the Allure report and saved to build/failures/<Class.method>/. */
object FailureEvidence {

    fun save(result: ITestResult, logcat: List<String>) {
        val dir = File("build/failures/${result.testClass.realClass.simpleName}.${result.method.methodName}")
        dir.mkdirs()

        val logText = logcat.joinToString("\n")
        File(dir, "logcat.txt").writeText(logText)
        Allure.addAttachment("Logcat", "text/plain", logText, "txt")

        val screenshot = runCatching { AppControl.driver().getScreenshotAs(OutputType.BYTES) }.getOrNull()
        if (screenshot != null) {
            File(dir, "screenshot.png").writeBytes(screenshot)
            Allure.addAttachment("Screenshot", "image/png", ByteArrayInputStream(screenshot), "png")
        }
    }
}
