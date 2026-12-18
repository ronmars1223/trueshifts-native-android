package example.trueshifts.preview

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class TodayTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun scenarios() = with(rule) {
        onNodeWithText("Harbour Logistics").assertExists()
        onAllNodesWithText("Site instructions")[0].performScrollTo().performClick()
        onNodeWithText("Check in at the dispatch", substring = true).assertExists()
        for ((option, expected) in listOf("Offline" to "You’re offline", "Error" to "Couldn’t load shifts",
            "Empty" to "No shifts on this date", "Loading" to "Loading shifts…")) {
            onNodeWithText("Demo").performScrollTo().performClick()
            onNodeWithText(option).performClick()
            onNodeWithText(expected).assertExists()
            onNodeWithText("Harbour Logistics").assertDoesNotExist()
        }
        onNodeWithText("Try again").performClick()
        onNodeWithText("Harbour Logistics").assertExists()
        Unit
    }
}
