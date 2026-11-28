package qa.interviewapp.framework.listeners

import org.testng.IAnnotationTransformer
import org.testng.IRetryAnalyzer
import org.testng.ITestResult
import org.testng.annotations.ITestAnnotation
import qa.interviewapp.framework.config.RunSettings
import java.lang.reflect.Constructor
import java.lang.reflect.Method

/** Attaches the retry analyzer to every test, so no test has to declare it. */
class RetryTransformer : IAnnotationTransformer {
    override fun transform(
        annotation: ITestAnnotation,
        testClass: Class<*>?,
        testConstructor: Constructor<*>?,
        testMethod: Method?,
    ) {
        annotation.setRetryAnalyzer(RetryAnalyzer::class.java)
    }
}

/** Retries a failed test up to `max_retry_count` times (0 locally, 1 in CI). */
class RetryAnalyzer : IRetryAnalyzer {
    private var retries = 0

    override fun retry(result: ITestResult): Boolean = retries++ < RunSettings.config.maxRetryCount()
}
