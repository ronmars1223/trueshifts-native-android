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
class RosterTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context = inst.targetContext
    private val ui = UiDevice.getInstance(inst)
    private val mid get() = ui.displayWidth / 2
    private val height get() = ui.displayHeight
    private val shiftViews = listOf("My week", "Upcoming", "Offers", "Open work", "Swaps", "Changes")
    private fun tap(name: String) {
        repeat(6) {
            val control = ui.wait(Until.findObject(By.desc(name)), 900)
            if (control != null && control.visibleBounds.height() > 40 && control.visibleBounds.width() > 80 &&
                control.visibleCenter.x in 40..(ui.displayWidth - 40) && control.isEnabled) {
                control.click()
                ui.waitForIdle()
                return
            }
            if (name == "Shift views") top() else down()
        }
        error(name)
    }
    private fun text(name: String) {
        check(ui.wait(Until.hasObject(By.text(name)), 7000)) { name }
    }
    private fun capture(name: String) {
        ui.waitForIdle()
        val image = inst.uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null), "Android-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
    private fun down() {
        ui.swipe(mid, height * 4 / 5, mid, height / 3, 45)
        ui.waitForIdle()
    }
    private fun top() {
        ui.swipe(mid, height / 4, mid, height * 9 / 10, 35)
        ui.waitForIdle()
    }
    @Test fun roster() {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        text("2 shifts")
        text("Harbour Logistics")
        capture("Today")
        tap("Shift views")
        for (name in shiftViews) {
            val button = ui.wait(Until.findObject(By.desc(name)), 4000)
            check(button != null && button.visibleBounds.width() > 80) { name }
        }
        capture("Shift-views")
        ui.pressBack()
        ui.waitForIdle()
        check(ui.wait(Until.gone(By.desc("Offers")), 4000))
        down()
        text("Northline Events")
        capture("Two-clients")
        top()
        tap("Site instructions")
        down()
        text("On-site contact")
        capture("Arrival")
        top()
        tap("Sunday, 20 December, 1 shift")
        text("22:00 – 06:00 (+1 day)")
        capture("Overnight")
        tap("Shift views")
        tap("Offers")
        tap("Accept shift")
        text("Shift confirmed")
        capture("Accepted")
        tap("Decline shift")
        tap("Confirm decline shift")
        text("Shift declined")
        text("No offers awaiting a reply")
        capture("Declined")
        tap("Demo")
        tap("Roster")
        tap("Demo")
        tap("Fill next offer elsewhere")
        tap("Accept shift")
        text("This shift changed or is no longer available. Roster refreshed.")
        capture("Filled")
        tap("Demo")
        tap("Cancel next offer")
        text("Shift cancelled")
        text("No offers awaiting a reply")
        check(!ui.hasObject(By.desc("Accept shift")))
        capture("Cancelled")
        tap("Shift views")
        tap("Changes")
        capture("ChangesTab")
        text("Roster changes")
        text("Offer filled elsewhere")
        capture("Changes")
        tap("Shift views")
        tap("Open work")
        tap("Request shift")
        tap("Confirm request shift")
        text("Sent for review")
        capture("Open-work")
        tap("Shift views")
        tap("Swaps")
        tap("Accept swap")
        tap("Confirm accept swap")
        text("Shift confirmed")
        capture("Swaps")
    }
}
