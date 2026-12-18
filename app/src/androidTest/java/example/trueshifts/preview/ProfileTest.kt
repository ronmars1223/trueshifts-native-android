package example.trueshifts.preview

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import java.io.File

class ProfileTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun capture(name: String) {
        rule.waitForIdle()
        val test = InstrumentationRegistry.getInstrumentation()
        test.uiAutomation.waitForIdle(350,5000)
        val shot = test.uiAutomation.takeScreenshot()
        File(test.targetContext.cacheDir,"Android-$name.png").outputStream().use {
            shot.compress(Bitmap.CompressFormat.PNG,100,it)
        }
        shot.recycle()
    }

    @Test fun performance() = with(rule) {
        onNodeWithContentDescription("My profile").performClick()
        onNodeWithText("5 stars · Excellent").assertIsDisplayed()
        onNodeWithText("Rating retained").assertExists()
        onNodeWithText("Excluded from averages").assertExists()
        capture("History")
        onAllNodesWithText("Raise a concern")[0].performScrollTo().performClick()
        onNodeWithText("5 stars · Excellent").assertIsDisplayed()
        onNodeWithText("Submit demo concern").assertIsNotEnabled()
        capture("Concern")
        onNode(hasSetTextAction()).performTextInput("Please check the shift.")
        onNodeWithText("Submit demo concern").performScrollTo().performClick()
        onNodeWithText("Please check the shift.").performScrollTo().assertIsDisplayed()
        capture("Pending")
        onNodeWithText("Excluded from averages").performScrollTo()
        onNodeWithText("The briefing was for a different shift.",substring=true).performScrollTo()
        capture("Excluded")
        onNodeWithContentDescription("Demo worker").performClick()
        onNodeWithText("Sam Patel").performClick()
        onNodeWithText("Checked every pallet before dispatch.").assertExists()
        onNodeWithText("Please check the shift.").assertDoesNotExist()
        capture("Switch")
        onNodeWithContentDescription("Demo worker").performClick()
        onNodeWithText("Alex Chen").performClick()
        onNodeWithText("No ratings yet").assertIsDisplayed()
        capture("Empty")
        onNodeWithContentDescription("Demo worker").performClick()
        onNodeWithText("Sign out of demo").performClick()
        onNodeWithText("Signed out").assertExists()
        onNodeWithText("Checked every pallet before dispatch.").assertDoesNotExist()
        Unit
    }
}
