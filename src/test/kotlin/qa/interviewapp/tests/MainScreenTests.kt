package qa.interviewapp.tests

import io.qameta.allure.Feature
import org.assertj.core.api.Assertions.assertThat
import org.testng.annotations.DataProvider
import org.testng.annotations.Test
import qa.interviewapp.framework.BaseTest
import qa.interviewapp.screens.Screens
import qa.interviewapp.constants.TextConstants.DOWNLOAD_BUTTON
import qa.interviewapp.constants.TextConstants.FIRST_ITEM
import qa.interviewapp.constants.TextConstants.LAST_ITEM

@Feature("Main screen")
class MainScreenTests : BaseTest() {

    /** Two equivalence classes: a row visible at once and a row reachable only by scrolling. */
    @DataProvider
    fun items(): Array<Array<Any>> = arrayOf(arrayOf(FIRST_ITEM), arrayOf(LAST_ITEM))

    @Test(dataProvider = "items", description = "A list item is shown with a Download button")
    fun itemHasDownloadButton(item: String) {
        Screens.main.waitForMainScreen()

        val row = Screens.main.scrollTo(item)

        assertThat(row.downloadButtonText()).`as`("Button text of $item").isEqualTo(DOWNLOAD_BUTTON)
    }
}
