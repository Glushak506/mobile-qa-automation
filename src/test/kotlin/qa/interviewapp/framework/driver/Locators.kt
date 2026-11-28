package qa.interviewapp.framework.driver

import io.appium.java_client.AppiumBy
import org.openqa.selenium.By
import qa.interviewapp.framework.config.RunSettings

private val appPackage get() = RunSettings.config.appPackage()

/** An element of the app under test by its resource-id, without the package prefix: byResourceId("list_rv"). */
fun byResourceId(id: String): By = AppiumBy.id("$appPackage:id/$id")

/** The element with exactly this text (UiAutomator, no XPath). */
fun byText(text: String): By = AppiumBy.androidUIAutomator("""new UiSelector().text("$text")""")

/** Scrolls the scrollable container until the element with exactly this text is on screen. */
fun byTextScrolledIntoView(text: String): By = AppiumBy.androidUIAutomator(
    """new UiScrollable(new UiSelector().scrollable(true)).scrollTextIntoView("$text")""",
)

/** The element with this resource-id in the same row (same parent) as the element with this text. */
fun byResourceIdNextToText(text: String, id: String): By = AppiumBy.androidUIAutomator(
    """new UiSelector().text("$text").fromParent(new UiSelector().resourceId("$appPackage:id/$id"))""",
)
