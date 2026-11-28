package qa.interviewapp.screens.main

import com.codeborne.selenide.Selenide.element
import com.codeborne.selenide.appium.AppiumClickOptions.doubleTap
import io.qameta.allure.Step
import qa.interviewapp.framework.driver.byResourceIdNextToText

// We have this class, but if we have normal id-keys so normal index, we can put all methods in MainScreen
class EarthRow(private val title: String) {
    private val downloadButton = element(byResourceIdNextToText(title, "my_adapter_item_btn"))

    @Step
    fun downloadButtonText(): String = downloadButton.text

    @Step
    fun clickOnDownload() {
        downloadButton.click()
        return
    }

    @Step
    fun doubleTapOnDownload() {
        downloadButton.click(doubleTap())
    }

    override fun toString() = title
}
