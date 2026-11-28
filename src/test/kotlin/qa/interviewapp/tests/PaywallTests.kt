package qa.interviewapp.tests

import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.SoftAssertions
import org.testng.annotations.DataProvider
import org.testng.annotations.Test
import qa.interviewapp.framework.BaseTest
import qa.interviewapp.framework.driver.AppControl
import qa.interviewapp.screens.Screens
import qa.interviewapp.constants.TextConstants.FIRST_ITEM
import qa.interviewapp.constants.TextConstants.LAST_ITEM
import qa.interviewapp.constants.TextConstants.PAYWALL_BUTTONS
import qa.interviewapp.constants.TextConstants.PAYWALL_MESSAGE
import qa.interviewapp.constants.TextConstants.PAYWALL_TITLE
import qa.interviewapp.constants.TextConstants.PURCHASE_TOAST
import qa.interviewapp.constants.TextConstants.RESTORE_TOAST
import qa.interviewapp.constants.TextConstants.SUBSCRIBE_TOAST
import qa.interviewapp.screens.Screens.main
import qa.interviewapp.screens.Screens.toast
import qa.interviewapp.screens.Screens.main



@Feature("Paywall")
class PaywallTests : BaseTest() {

    @DataProvider
    fun items(): Array<Array<Any>> = arrayOf(arrayOf(FIRST_ITEM), arrayOf(LAST_ITEM))

    @Test(dataProvider = "items", description = "Download opens the paywall: title, message and four buttons")
    fun downloadOpensPaywall(item: String) {
        main.waitForMainScreen()

        val paywall = main.openPaywallFor(item)
        val softly = SoftAssertions()

        softly.assertThat(paywall.titleText()).`as`("Paywall title").isEqualTo(PAYWALL_TITLE)
        softly.assertThat(paywall.messageText()).`as`("Paywall message").isEqualTo(PAYWALL_MESSAGE)
        softly.assertThat(paywall.buttonTexts()).`as`("Paywall buttons, top to bottom").containsExactlyElementsOf(PAYWALL_BUTTONS)
        softly.assertAll()
    }

    @Test(description = "\"Not now\" closes the paywall and returns to the list")
    fun notNowClosesPaywall() {
        main.waitForMainScreen()

        val paywall = main.openPaywallFor(FIRST_ITEM)

        paywall.clickOnNotNow()
        paywall.waitForPaywallClosed()

        assertThat(main.isListShown()).`as`("The list is shown again after Not now").isTrue()
    }

    @Test(description = "\"Subscribe\" shows a no-op message, closes the paywall and starts no download")
    fun subscribeIsNoOp() {
        main.waitForMainScreen()

        val paywall = main.openPaywallFor(FIRST_ITEM)

        paywall.clickOnSubscribe()
        toast.waitForToast(SUBSCRIBE_TOAST)
        paywall.waitForPaywallClosed()

        assertThat(main.isDownloadStatusShown()).`as`("Download progress after Subscribe").isFalse()
    }

    @Test(description = "\"Purchase\" shows a no-op message, closes the paywall and starts no download")
    fun purchaseIsNoOp() {
        main.waitForMainScreen()

        val paywall = main.openPaywallFor(FIRST_ITEM)

        paywall.clickOnPurchase()
        toast.waitForToast(PURCHASE_TOAST)
        paywall.waitForPaywallClosed()

        assertThat(main.isDownloadStatusShown()).`as`("Download progress after Purchase").isFalse()
    }

    @Test(description = "\"Restore purchases\" shows a no-op message, closes the paywall and starts no download")
    fun restoreIsNoOp() {
        main.waitForMainScreen()

        val paywall = main.openPaywallFor(FIRST_ITEM)

        paywall.clickOnRestore()
        toast.waitForToast(RESTORE_TOAST)
        paywall.waitForPaywallClosed()

        assertThat(main.isDownloadStatusShown()).`as`("Download progress after Restore purchases").isFalse()
    }

    @Test(description = "The paywall is still open after the app goes to background and comes back")
    fun paywallSurvivesBackground() {
        main.waitForMainScreen()

        val paywall = main.openPaywallFor(FIRST_ITEM)

        AppControl.pressHome()
        AppControl.startApp()

        paywall.waitForPaywall()
    }
}
