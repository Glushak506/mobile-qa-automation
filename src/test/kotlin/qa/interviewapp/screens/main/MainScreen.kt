package qa.interviewapp.screens.main

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selenide.element
import io.qameta.allure.Step
import qa.interviewapp.framework.constants.Timeouts
import qa.interviewapp.framework.driver.byResourceId
import qa.interviewapp.framework.driver.byTextScrolledIntoView
import qa.interviewapp.screens.Screens
import qa.interviewapp.screens.paywall.PaywallDialog

class MainScreen {
    private val list = element(byResourceId("list_rv"))
    private val downloadStatus = element(byResourceId("download_status_layout"))

    @Step
    fun waitForMainScreen() {
        list.shouldBe(visible, Timeouts.LAUNCH)
    }

    @Step
    fun scrollTo(title: String): EarthRow {
        element(byTextScrolledIntoView(title)).shouldBe(visible)
        return EarthRow(title)
    }

    @Step
    fun openPaywallFor(title: String): PaywallDialog {
        scrollTo(title).clickOnDownload()
        return Screens.paywall.also { it.waitForPaywall() }
    }

    @Step
    fun isListShown(): Boolean = list.isDisplayed

    @Step
    fun isDownloadStatusShown(): Boolean = downloadStatus.isDisplayed
}
