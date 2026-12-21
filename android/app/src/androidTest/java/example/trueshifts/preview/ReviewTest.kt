package example.trueshifts.preview

import android.content.Intent
import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReviewTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context = inst.targetContext
    private val ui = UiDevice.getInstance(inst)
    private val mid get() = ui.displayWidth / 2
    private val height get() = ui.displayHeight
    private fun tap(name: String) {
        for (attempt in 0..6) {
            val control = ui.wait(Until.findObject(By.desc(name)), 1300)
            if (control != null && control.visibleBounds.height() > 40 && control.isEnabled) {
                control.click()
                ui.waitForIdle()
                return
            }
            ui.swipe(mid, height * 3 / 4, mid, height / 3, 40)
        }
        error(name)
    }
    private fun text(name: String) {
        check(ui.wait(Until.hasObject(By.text(name)), 7000)) { name }
    }
    private fun capture(name: String) {
        ui.waitForIdle()
        Thread.sleep(700)
        val image = inst.uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null), "Android-Review-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
    @Test fun approvalDemo() {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        text("Harbour Logistics")
        for ((page, heading) in listOf("Onboarding" to "My details", "Internal hours" to "Record internal hours",
            "Training" to "Training invitations", "Experience" to "Skills and feedback", "Expenses" to "Placement expenses")) {
            tap("More")
            check(ui.wait(Until.hasObject(By.desc("Cancel")), 4000))
            ui.waitForIdle()
            tap(page)
            text(heading)
            capture(page)
            // The hours editor also contains a Training button. Start every check from Shifts.
            tap("Back")
            text("Harbour Logistics")
        }
        tap("Open web backup")
        text("Web backup")
        capture("Backup")
        tap("Back to demo")
    }

    @Test fun review() {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        text("Harbour Logistics")
        tap("My profile")
        text("Rating history")
        capture("Performance")
        tap("Back")
        tap("Inbox")
        check(ui.wait(Until.hasObject(By.desc("Open Site briefing")), 7000))
        capture("Inbox")
        tap("Back")
        tap("More")
        tap("Weekly earnings")
        capture("Earnings")
        tap("Back")
        tap("More")
        tap("Availability")
        capture("Availability")
        tap("Submit availability")
        text("Unavailable · Awaiting review")
        capture("AvailabilitySent")
        tap("Back")
        tap("More")
        tap("Leave")
        capture("Leave")
        tap("Submit request")
        text("Annual holiday · Awaiting review")
        capture("LeaveSent")
        tap("Back")
        tap("More")
        tap("Pay")
        capture("Pay")
        tap("Back")
        tap("More")
        tap("Site actions")
        tap("Yes")
        capture("Required")
        tap("Submit form")
        tap("Open document")
        tap("I have read this version")
        tap("Open equipment")
        tap("Confirm equipment receipt")
        capture("Read")
        tap("Back")
        tap("More")
        tap("Incident reports")
        text("Draft · Not submitted")
        capture("Incident")
        tap("Back")
        tap("Demo")
        tap("Overnight travel")
        tap("Running late")
        tap("45 min")
        capture("Travel")
        tap("Share status")
        text("Travel update shared")
        capture("Shared")
        ui.swipe(mid, height * 3 / 4, mid, height / 3, 40)
        capture("ETA")
        tap("Clear update")
        tap("Confirm clear")
        text("Travel update cleared")
    }
}
