package qa.interviewapp.tests

import io.qameta.allure.Feature
import org.assertj.core.api.SoftAssertions
import org.testng.annotations.Test
import qa.interviewapp.framework.BaseTest
import qa.interviewapp.screens.Screens
import qa.interviewapp.screens.splash.SplashTexts.APP_NAME

@Feature("Launch")
class LaunchTests : BaseTest() {

    @Test(description = "Splash is shown, then the main list appears within the launch budget")
    fun splashThenMainScreen() {
        val softly = SoftAssertions()

        Screens.splash.apply {
            waitForSplash()

            softly.assertThat(appNameText()).`as`("Splash shows the app name").isEqualTo(APP_NAME)
        }
        Screens.main.waitForMainScreen()

        softly.assertAll()
    }
}
