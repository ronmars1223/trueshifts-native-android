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
@org.junit.FixMethodOrder(org.junit.runners.MethodSorters.NAME_ASCENDING)
class HoursTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context = inst.targetContext
    private val ui = UiDevice.getInstance(inst)
    private val mid get() = ui.displayWidth / 2
    private val height get() = ui.displayHeight
    private fun tap(name: String) {
        for (attempt in 0..3) {
            val control = ui.wait(Until.findObject(By.desc(name)), 2000)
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
        val image = inst.uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null), "Android-Hours-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
    private fun launch() {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        text("Harbour Logistics")
        tap("Hours")
        text("Harbour Logistics")
    }
    @Test fun submit() {
        launch()
        tap("Demo")
        tap("Reset demo hours")
        tap("Clear demo hours")
        tap("Scan QR")
        tap("Use demo QR")
        capture("QR")
        tap("Review job 2701 · Forklift Operator")
        tap("Confirm check in")
        text("In 06:00 · On shift")
        capture("Clock")
        tap("Check out")
        tap("Confirm check out")
        tap("Demo")
        tap("Finish demo day")
        tap("Demo")
        tap("Drop next reply")
        tap("Log hours")
        tap("30 min")
        text("Worked · 7h 30m")
        capture("Break")
        tap("Submit hours")
        text("Waiting for receipt")
        capture("Pending")
    }
    @Test fun verifyAfterRestart() {
        launch()
        text("Waiting for receipt")
        capture("Restart")
        tap("Reconnect")
        text("7h 30m in review")
        tap("Log hours")
        tap("Submit hours")
        text("11h 00m in review")
        tap("Agency review")
        text("2 timesheets · 2 receipts")
        capture("Review")
        tap("Return for correction")
        text("Returned for correction")
        capture("Return")
        tap("Correct hours")
        tap("45 min")
        tap("Submit hours")
        text("10h 45m in review")
        capture("Corrected")
    }
}
