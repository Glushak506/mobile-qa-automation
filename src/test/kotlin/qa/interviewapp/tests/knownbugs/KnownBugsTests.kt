package qa.interviewapp.tests.knownbugs

import io.qameta.allure.Feature
import io.qameta.allure.Issue
import org.openqa.selenium.ScreenOrientation
import org.testng.annotations.Test
import qa.interviewapp.framework.BaseTest
import qa.interviewapp.framework.driver.AppControl
import qa.interviewapp.screens.Screens
import qa.interviewapp.constants.TextConstants.FIRST_ITEM
@Feature("Known bugs")
class KnownBugsTests : BaseTest() {

    @Issue("bug-1")
    @Test(description = "A double tap on Download opens only one paywall")
    fun doubleTapOpensOnePaywall() {
        Screens.main.waitForMainScreen()
        Screens.main.scrollTo(FIRST_ITEM).doubleTapOnDownload()
        val paywall = Screens.paywall.also { it.waitForPaywall() }

        paywall.clickOnNotNow()

        paywall.waitForPaywallClosed()
    }

    @Issue("bug-2")
    @Test(description = "The paywall stays open after the screen is rotated")
    fun paywallSurvivesRotation() {
        Screens.main.waitForMainScreen()
        val paywall = Screens.main.openPaywallFor(FIRST_ITEM)

        try {
            AppControl.rotateTo(ScreenOrientation.LANDSCAPE)

            paywall.waitForPaywall()
        } finally {
            AppControl.rotateTo(ScreenOrientation.PORTRAIT)
        }
    }
}
