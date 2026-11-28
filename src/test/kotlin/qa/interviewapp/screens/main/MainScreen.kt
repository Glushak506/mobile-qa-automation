package qa.interviewapp.screens.main

import com.codeborne.selenide.Condition.visible
import com.codeborne.selenide.Selenide.element
import io.qameta.allure.Step
import qa.interviewapp.framework.constants.Timeouts
import qa.interviewapp.framework.driver.byResourceId

class MainScreen {
    private val list = element(byResourceId("list_rv"))

    @Step("Wait for the main screen")
    fun waitForMainScreen() {
        list.shouldBe(visible, Timeouts.LAUNCH)
    }
}
