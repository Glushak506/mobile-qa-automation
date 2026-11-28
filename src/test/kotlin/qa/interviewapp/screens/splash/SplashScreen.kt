package qa.interviewapp.screens.splash

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selenide.element
import io.qameta.allure.Step
import qa.interviewapp.framework.driver.byResourceId

class SplashScreen {
    private val appName = element(byResourceId("splash_app_name"))

    @Step
    fun waitForSplash() {
        appName.shouldBe(visible)
    }

    @Step
    fun appNameText(): String = appName.text
}
