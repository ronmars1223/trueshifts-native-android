package example.trueshifts.preview

import android.content.Intent
import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context = inst.targetContext
    private val device = UiDevice.getInstance(inst)
    private fun button(title: String): androidx.test.uiautomator.UiObject2 {
        repeat(7) {
            val control = device.wait(Until.findObject(By.desc(title)), 1400)
            if (control != null && control.visibleBounds.height() > 30) return control
            if (title == "Demo worker")
                device.swipe(320, device.displayHeight * 3 / 4, 320, device.displayHeight / 3, 35)
        }
        error(title)
    }
    private fun text(title: String) = checkNotNull(device.wait(Until.findObject(By.text(title)), 6000)) { title }
    private fun capture(name: String) {
        device.waitForIdle()
        val image = inst.uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null), "Android-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }

    @Test fun profile() {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        button("My profile").click()
        button("5 stars · Excellent")
        capture("History")
        button("Raise a concern").click()
        val input = checkNotNull(device.wait(Until.findObject(By.clazz("android.widget.EditText")), 5000))
        button("5 stars · Excellent")
        capture("Concern")
        input.text = "Please check the shift."
        device.waitForIdle()
        if (!device.hasObject(By.desc("Submit demo concern"))) {
            device.swipe(320, device.displayHeight * 3 / 4, 320, device.displayHeight / 5, 35)
        }
        button("Submit demo concern").click()
        text("Concern submitted for review.")
        device.swipe(320, device.displayHeight * 2 / 3, 320, device.displayHeight / 2, 40)
        device.waitForIdle()
        text("Under review")
        text("Please check the shift.")
        capture("Pending")
        val decision = "The briefing was for a different shift. We’ve excluded this rating."
        for (i in 1..9) {
            val response = device.findObject(By.text(decision))
            if (response != null && response.visibleBounds.bottom < device.displayHeight * 9 / 10) break
            device.swipe(320, device.displayHeight * 3 / 4, 320, device.displayHeight / 2, 55)
            device.waitForIdle()
        }
        text(decision)
        text("Excluded from averages")
        capture("Excluded")
        button("Demo worker").click()
        button("Sam Patel").click()
        text("Checked every pallet before dispatch.")
        assertFalse(device.hasObject(By.text("Please check the shift.")))
        capture("Switch")
        button("Demo worker").click()
        button("Alex Chen").click()
        text("No ratings yet")
        capture("Empty")
        button("Demo worker").click()
        button("Sign out of demo").click()
        text("Signed out")
    }
}

@RunWith(AndroidJUnit4::class)
class LearningTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context = inst.targetContext
    private val ui = UiDevice.getInstance(inst)
    private fun open() {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
    private fun find(selector: androidx.test.uiautomator.BySelector): androidx.test.uiautomator.UiObject2 {
        for (i in 0..6) {
            val item = ui.wait(Until.findObject(selector), 900)
            try {
                if (item != null && item.visibleBounds.height() > 16) return item
            } catch (_: androidx.test.uiautomator.StaleObjectException) {
                continue // Fabric replaced the step during the accessibility query.
            }
            ui.swipe(ui.displayWidth / 2, ui.displayHeight * 3 / 4, ui.displayWidth / 2, ui.displayHeight / 3, 40)
            ui.waitForIdle()
        }
        error("Missing $selector")
    }
    private fun tap(name: String) {
        find(By.desc(name)).click()
        android.os.SystemClock.sleep(350)
        ui.waitForIdle(900)
    }
    private fun capture(name: String) {
        ui.waitForIdle(1000)
        val image = inst.uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null), "Android-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
    private fun startFresh() {
        val entry = find(By.descEndsWith("guided tour"))
        val resume = entry.contentDescription == "Resume guided tour"
        entry.click()
        android.os.SystemClock.sleep(400)
        ui.waitForIdle()
        if (resume) {
            finish()
            tap("Replay guided tour")
        }
    }
    private fun finish() {
        repeat(5) { if (ui.hasObject(By.desc("Next"))) tap("Next") }
        tap("Finish")
    }
    @Test fun tour() {
        open()
        check(ui.wait(Until.hasObject(By.desc("My profile")), 16000))
        find(By.text("2 shifts"))
        capture("My-shifts")
        for (starter in listOf(false, true)) {
            if (starter) {
                tap("Demo")
                tap("Alex Chen")
                find(By.text("No shifts on this date"))
            }
            startFresh()
            tap("Next")
            tap("Save & exit")
            tap("Resume guided tour")
            find(By.desc(if (starter) "Open profile" else "Open instructions"))
            capture(if (starter) "Starter" else "Two-jobs")
            finish()
            tap("Replay guided tour")
            find(By.text("Step 1 of " + if (starter) 4 else 5))
            tap("Save & exit")
        }
        tap("More")
        tap("How to use the app")
        find(By.clazz("android.widget.EditText")).text = "week ending"
        ui.waitForIdle()
        find(By.desc("Submit hours for multiple jobs"))
        check(!ui.hasObject(By.desc("Availability and leave")))
        capture("Search")
        tap("Submit hours for multiple jobs")
        find(By.descStartsWith("Play from 17 seconds")).click()
        check(ui.wait(Until.hasObject(By.desc(java.util.regex.Pattern.compile("(1[7-9]|[23][0-9]) of 43 seconds"))), 20000))
        tap("Pause video")
        capture("Chapter")
        tap("Play video")
        tap("Demo worker")
        tap("Jamie Lee")
        find(By.text("2 shifts"))
        check(!ui.hasObject(By.desc("Pause video")))
        tap("Videos & guides")
        tap("Offers, directions and check-in")
        tap("Play video")
        tap("Close")
        tap("Demo")
        tap("Offline")
        tap("How to use the app")
        tap("Availability and leave")
        find(By.text("Offline. Follow the written steps below."))
        check(!ui.hasObject(By.desc("Play video")))
        capture("Offline")
    }

    @Test fun scaledHelp() {
        open()
        check(ui.wait(Until.hasObject(By.desc("My profile")), 16000))
        tap("Videos & guides")
        find(By.clazz("android.widget.EditText"))
        capture("Text")
    }
}
