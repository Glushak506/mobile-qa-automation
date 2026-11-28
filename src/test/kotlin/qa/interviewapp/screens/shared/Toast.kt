package qa.interviewapp.screens.shared

import com.codeborne.selenide.Condition.exactText
import com.codeborne.selenide.Selenide.element
import io.qameta.allure.Step
import org.openqa.selenium.By

class Toast {
    private val toast = element(By.xpath("//android.widget.Toast"))

    @Step
    fun waitForToast(text: String) {
        toast.shouldHave(exactText(text))
    }
}
