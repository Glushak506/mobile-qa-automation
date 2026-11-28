package qa.interviewapp.tests

import io.qameta.allure.Feature
import org.assertj.core.api.SoftAssertions
import org.testng.annotations.Test
import qa.interviewapp.framework.BaseTest
import qa.interviewapp.framework.driver.AppControl
import qa.interviewapp.screens.Screens

@Feature("Launch")
class LaunchTests : BaseTest() {

    @Test(description = "The app opens on the splash screen, then the main list appears within the launch budget")
    fun splashThenMainScreen() {
        val softly = SoftAssertions()
        AppControl.waitForAppInForeground()

        softly.assertThat(Screens.splash.isOnScreen()).`as`("The first screen after start is the splash").isTrue()

        Screens.main.waitForMainScreen()

        softly.assertThat(Screens.splash.isOnScreen()).`as`("The splash is closed once the list is shown").isFalse()
        softly.assertAll()
    }
}
