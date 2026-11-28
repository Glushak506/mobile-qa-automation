package qa.interviewapp.screens.paywall

import com.codeborne.selenide.Condition.disappear
import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selenide.element
import io.qameta.allure.Step
import qa.interviewapp.framework.driver.byResourceId

class PaywallDialog {
    private val title = element(byResourceId("paywall_title"))
    private val message = element(byResourceId("paywall_message"))
    private val subscribeButton = element(byResourceId("paywall_btn_subscribe"))
    private val purchaseButton = element(byResourceId("paywall_btn_purchase"))
    private val restoreButton = element(byResourceId("paywall_btn_restore"))
    private val notNowButton = element(byResourceId("paywall_btn_not_now"))

    @Step
    fun waitForPaywall() {
        title.shouldBe(visible)
    }

    @Step
    fun waitForPaywallClosed() {
        title.should(disappear)
    }

    @Step
    fun titleText(): String = title.text

    @Step
    fun messageText(): String = message.text

    @Step
    fun buttonTexts(): List<String> = listOf(subscribeButton, purchaseButton, restoreButton, notNowButton).map { it.text }

    @Step
    fun clickOnSubscribe() {
        subscribeButton.click()
    }

    @Step
    fun clickOnPurchase() {
        purchaseButton.click()
    }

    @Step
    fun clickOnRestore() {
        restoreButton.click()
    }

    @Step
    fun clickOnNotNow() {
        notNowButton.click()
    }
}
