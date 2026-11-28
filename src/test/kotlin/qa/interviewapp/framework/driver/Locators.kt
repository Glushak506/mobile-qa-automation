package qa.interviewapp.framework.driver

import io.appium.java_client.AppiumBy
import org.openqa.selenium.By
import qa.interviewapp.framework.config.RunSettings

/** An element of the app under test by its resource-id, without the package prefix: byResourceId("list_rv"). */
fun byResourceId(id: String): By = AppiumBy.id("${RunSettings.config.appPackage()}:id/$id")
